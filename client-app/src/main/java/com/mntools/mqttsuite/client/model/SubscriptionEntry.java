package com.mntools.mqttsuite.client.model;

import java.time.Instant;

/**
 * Represents an active MQTT subscription entry.
 */
public record SubscriptionEntry(
        String topicFilter,
        Instant subscribedAt
) {}
