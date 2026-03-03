package com.mntools.mqttsuite.broker.simulator;

import java.time.Instant;

/**
 * Generates a sine wave signal.
 * value = amplitude * sin(2π * frequency * (tickIndex * intervalSec) + phase) + offset
 */
public class SineWaveGenerator implements DataGenerator {

    private final double amplitude;
    private final double frequency;  // Hz
    private final double offset;     // vertical shift
    private final double phase;      // radians

    public SineWaveGenerator(double amplitude, double frequency, double offset, double phase) {
        this.amplitude = amplitude;
        this.frequency = frequency;
        this.offset = offset;
        this.phase = phase;
    }

    @Override
    public Object generate(long tickIndex, Instant timestamp) {
        // Use tickIndex directly; caller controls tick rate
        double t = tickIndex;
        return amplitude * Math.sin(2 * Math.PI * frequency * t / 100.0 + phase) + offset;
    }
}
