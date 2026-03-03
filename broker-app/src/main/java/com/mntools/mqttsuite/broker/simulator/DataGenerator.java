package com.mntools.mqttsuite.broker.simulator;

import java.time.Instant;

/**
 * Interface for data generation strategies used by the simulator.
 */
public interface DataGenerator {

    /**
     * Generate a value for the current tick.
     *
     * @param tickIndex  monotonically increasing counter since publishing started
     * @param timestamp  current wall time
     * @return generated value (Double, Integer, Boolean, or String)
     */
    Object generate(long tickIndex, Instant timestamp);
}
