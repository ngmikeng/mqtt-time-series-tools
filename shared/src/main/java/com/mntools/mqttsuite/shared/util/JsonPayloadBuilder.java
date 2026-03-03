package com.mntools.mqttsuite.shared.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Utility for building JSON payload strings from field maps.
 */
public class JsonPayloadBuilder {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    private JsonPayloadBuilder() {}

    /**
     * Build a JSON payload string with timestamp and sequence number.
     *
     * @param fields      field name → value pairs
     * @param timestamp   ISO-8601 timestamp; injected as "_timestamp" if non-null
     * @param sequenceNum injected as "_seq"
     * @return JSON string
     */
    public static String build(Map<String, Object> fields, Instant timestamp, long sequenceNum) {
        Map<String, Object> payload = new LinkedHashMap<>();
        if (timestamp != null) {
            payload.put("_timestamp", timestamp.toString());
        }
        payload.put("_seq", sequenceNum);
        payload.putAll(fields);
        try {
            return MAPPER.writeValueAsString(payload);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize payload", e);
        }
    }

    /**
     * Build a JSON payload string with timestamp only (no sequence number).
     */
    public static String build(Map<String, Object> fields, Instant timestamp) {
        Map<String, Object> payload = new LinkedHashMap<>();
        if (timestamp != null) {
            payload.put("_timestamp", timestamp.toString());
        }
        payload.putAll(fields);
        try {
            return MAPPER.writeValueAsString(payload);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize payload", e);
        }
    }

    /**
     * Pretty-print a JSON string.
     */
    public static String prettyPrint(String json) {
        try {
            Object obj = MAPPER.readValue(json, Object.class);
            return MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            return json;
        }
    }

    /**
     * Get the shared ObjectMapper instance.
     */
    public static ObjectMapper getMapper() {
        return MAPPER;
    }
}
