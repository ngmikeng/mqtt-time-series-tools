package com.mntools.mqttsuite.broker.simulator;

import java.time.Instant;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Generates random values between min and max (inclusive).
 */
public class RandomGenerator implements DataGenerator {

    private final double min;
    private final double max;

    public RandomGenerator(double min, double max) {
        this.min = min;
        this.max = max;
    }

    @Override
    public Object generate(long tickIndex, Instant timestamp) {
        return ThreadLocalRandom.current().nextDouble(min, max);
    }
}
