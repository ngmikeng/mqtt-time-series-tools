package com.mntools.mqttsuite.broker.simulator;

import java.time.Instant;

/**
 * Always returns the same static value.
 */
public class StaticValueGenerator implements DataGenerator {

    private final Object value;

    public StaticValueGenerator(Object value) {
        this.value = value;
    }

    @Override
    public Object generate(long tickIndex, Instant timestamp) {
        return value;
    }
}
