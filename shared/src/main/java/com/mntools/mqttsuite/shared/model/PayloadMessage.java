package com.mntools.mqttsuite.shared.model;

import java.time.Instant;
import java.util.Map;

/**
 * Immutable record representing a single published MQTT message payload.
 */
public record PayloadMessage(
    String topic,
    Instant timestamp,
    long sequenceNumber,
    Map<String, Object> fields
) {}
