package com.mntools.mqttsuite.broker.simulator;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Generates a linearly ramping value from start, incrementing by step,
 * optionally looping back to start when max is exceeded.
 */
public class LinearRampGenerator implements DataGenerator {

    private final double start;
    private final double step;
    private final double max;
    private final boolean loop;
    private final AtomicLong counter = new AtomicLong(0);

    public LinearRampGenerator(double start, double step, double max, boolean loop) {
        this.start = start;
        this.step = step;
        this.max = max;
        this.loop = loop;
    }

    @Override
    public Object generate(long tickIndex, Instant timestamp) {
        long count = counter.getAndIncrement();
        double value = start + (count * step);

        if (value > max) {
            if (loop) {
                counter.set(0);
                return start;
            } else {
                return max;
            }
        }

        return value;
    }
}
