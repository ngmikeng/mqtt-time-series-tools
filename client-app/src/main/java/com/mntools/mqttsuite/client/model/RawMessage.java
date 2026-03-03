package com.mntools.mqttsuite.client.model;

/**
 * Represents a received MQTT message for the raw log view.
 */
public record RawMessage(
        String receivedAt,   // formatted "HH:mm:ss.SSS"
        String topic,
        String payload
) {}
