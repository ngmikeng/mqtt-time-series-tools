package com.mntools.mqttsuite.shared;

import com.mntools.mqttsuite.shared.util.JsonPayloadBuilder;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JsonPayloadBuilderTest {

    @Test
    void testBasicFields() {
        Map<String, Object> fields = new LinkedHashMap<>();
        fields.put("temperature", 22.5);
        fields.put("pressure", 1013);

        String json = JsonPayloadBuilder.build(fields, null);
        assertTrue(json.contains("\"temperature\":22.5"));
        assertTrue(json.contains("\"pressure\":1013"));
    }

    @Test
    void testTimestampInjected() {
        Map<String, Object> fields = Map.of("value", 42);
        Instant ts = Instant.parse("2026-01-15T10:30:00Z");

        String json = JsonPayloadBuilder.build(fields, ts, 1);
        assertTrue(json.contains("\"_timestamp\":\"2026-01-15T10:30:00Z\""));
    }

    @Test
    void testNullTimestampOmitted() {
        Map<String, Object> fields = Map.of("value", 42);
        String json = JsonPayloadBuilder.build(fields, null, 1);
        assertFalse(json.contains("_timestamp"));
    }

    @Test
    void testSequenceNumberInjected() {
        Map<String, Object> fields = Map.of("value", 1.0);
        String json = JsonPayloadBuilder.build(fields, null, 99);
        assertTrue(json.contains("\"_seq\":99"));
    }

    @Test
    void testBuildWithoutSequence() {
        Map<String, Object> fields = Map.of("value", 5.5);
        Instant ts = Instant.now();
        String json = JsonPayloadBuilder.build(fields, ts);
        assertTrue(json.contains("\"_timestamp\""));
        assertTrue(json.contains("\"value\":5.5"));
        assertFalse(json.contains("\"_seq\""));
    }

    @Test
    void testPrettyPrint() {
        String json = "{\"a\":1,\"b\":2}";
        String pretty = JsonPayloadBuilder.prettyPrint(json);
        assertTrue(pretty.contains("\n"));
        assertTrue(pretty.contains("\"a\" : 1"));
    }
}
