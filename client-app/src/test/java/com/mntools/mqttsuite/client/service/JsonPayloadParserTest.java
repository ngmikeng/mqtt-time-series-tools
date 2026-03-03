package com.mntools.mqttsuite.client.service;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JsonPayloadParserTest {

    private final JsonPayloadParser parser = new JsonPayloadParser();

    @Test
    void testNumericFieldsOnly() {
        String json = """
                {
                    "_timestamp": "2024-01-15T14:30:00Z",
                    "pressure": 3042.5,
                    "rate": 8.6,
                    "stage": "pumping",
                    "_seq": 42
                }
                """;

        Map<String, Double> result = parser.parseNumericFields(json);

        assertTrue(result.containsKey("pressure"));
        assertEquals(3042.5, result.get("pressure"), 0.01);
        assertTrue(result.containsKey("rate"));
        assertEquals(8.6, result.get("rate"), 0.01);
        assertTrue(result.containsKey("_seq"));
        // _timestamp is a string, should not be included
        assertFalse(result.containsKey("_timestamp"));
        // stage is a string, should not be included
        assertFalse(result.containsKey("stage"));
    }

    @Test
    void testTimestampExtracted() {
        String json = """
                {
                    "_timestamp": "2024-01-15T14:30:00Z",
                    "pressure": 3042.5
                }
                """;

        Instant ts = parser.parseTimestamp(json);
        assertEquals(Instant.parse("2024-01-15T14:30:00Z"), ts);
    }

    @Test
    void testMalformedJsonReturnsEmpty() {
        Map<String, Double> result = parser.parseNumericFields("{bad json!!");
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testNestedJsonIgnored() {
        String json = """
                {
                    "pressure": 3000.0,
                    "metadata": {"unit": "psi", "source": "sensor1"}
                }
                """;

        Map<String, Double> result = parser.parseNumericFields(json);
        assertTrue(result.containsKey("pressure"));
        assertFalse(result.containsKey("metadata")); // Nested object is not a Number
    }

    @Test
    void testAllFieldTypes() {
        String json = """
                {
                    "intValue": 42,
                    "doubleValue": 3.14,
                    "boolValue": true,
                    "stringValue": "hello"
                }
                """;

        Map<String, Double> result = parser.parseNumericFields(json);
        assertTrue(result.containsKey("intValue"));
        assertEquals(42.0, result.get("intValue"), 0.01);
        assertTrue(result.containsKey("doubleValue"));
        assertEquals(3.14, result.get("doubleValue"), 0.01);
        // Boolean and string are not numeric
        assertFalse(result.containsKey("boolValue"));
        assertFalse(result.containsKey("stringValue"));
    }

    @Test
    void testParseAll() {
        String json = """
                {
                    "pressure": 3042.5,
                    "stage": "pumping"
                }
                """;

        Map<String, Object> result = parser.parseAll(json);
        assertEquals(2, result.size());
        assertEquals(3042.5, result.get("pressure"));
        assertEquals("pumping", result.get("stage"));
    }

    @Test
    void testTimestampMissingReturnsNow() {
        String json = """
                {
                    "pressure": 100
                }
                """;

        Instant ts = parser.parseTimestamp(json);
        assertNotNull(ts);
        // Should be close to now
        assertTrue(Instant.now().toEpochMilli() - ts.toEpochMilli() < 1000);
    }
}
