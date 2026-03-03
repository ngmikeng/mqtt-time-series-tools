package com.mntools.mqttsuite.client.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.*;

/**
 * Parses JSON payloads from MQTT messages.
 */
public class JsonPayloadParser {

    private static final Logger LOG = LoggerFactory.getLogger(JsonPayloadParser.class);
    private static final ObjectMapper mapper = new ObjectMapper();

    static {
        mapper.registerModule(new JavaTimeModule());
    }

    /**
     * Parse JSON string; return only entries where the value is numeric (Number).
     * Non-numeric fields (including _timestamp string and _seq) are excluded.
     * Returns empty map on parse error.
     */
    public Map<String, Double> parseNumericFields(String json) {
        Map<String, Double> result = new LinkedHashMap<>();
        try {
            Map<String, Object> all = mapper.readValue(json, new TypeReference<>() {});
            for (Map.Entry<String, Object> entry : all.entrySet()) {
                String key = entry.getKey();
                Object val = entry.getValue();
                if (val instanceof Number num) {
                    result.put(key, num.doubleValue());
                }
            }
        } catch (Exception e) {
            LOG.debug("Failed to parse JSON payload: {}", e.getMessage());
        }
        return result;
    }

    /**
     * Parse full payload; return all fields including string and metadata.
     */
    public Map<String, Object> parseAll(String json) {
        try {
            return mapper.readValue(json, new TypeReference<>() {});
        } catch (Exception e) {
            LOG.debug("Failed to parse JSON payload: {}", e.getMessage());
            return Collections.emptyMap();
        }
    }

    /**
     * Extract the _timestamp field as Instant if present, else return Instant.now().
     */
    public Instant parseTimestamp(String json) {
        try {
            Map<String, Object> all = mapper.readValue(json, new TypeReference<>() {});
            Object ts = all.get("_timestamp");
            if (ts instanceof String tsStr) {
                return Instant.parse(tsStr);
            }
        } catch (Exception e) {
            LOG.debug("Failed to parse timestamp: {}", e.getMessage());
        }
        return Instant.now();
    }
}
