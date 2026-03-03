package com.mntools.mqttsuite.broker.simulator;

import com.mntools.mqttsuite.shared.model.SimulatorFieldConfig;

/**
 * Factory to create DataGenerator instances from SimulatorFieldConfig.
 */
public class GeneratorFactory {

    private GeneratorFactory() {}

    public static DataGenerator create(SimulatorFieldConfig config) {
        return switch (config.getStrategy()) {
            case RANDOM -> new RandomGenerator(config.getRandomMin(), config.getRandomMax());
            case SINE_WAVE -> new SineWaveGenerator(
                    config.getSineAmplitude(),
                    config.getSineFrequency(),
                    config.getSineOffset(),
                    config.getSinePhase());
            case LINEAR_RAMP -> new LinearRampGenerator(
                    config.getRampStart(),
                    config.getRampStep(),
                    config.getRampMax(),
                    config.isRampLoop());
            case STATIC -> {
                String val = config.getStaticValue();
                Object value;
                try {
                    value = Double.parseDouble(val);
                } catch (NumberFormatException e) {
                    if ("true".equalsIgnoreCase(val) || "false".equalsIgnoreCase(val)) {
                        value = Boolean.parseBoolean(val);
                    } else {
                        value = val;
                    }
                }
                yield new StaticValueGenerator(value);
            }
        };
    }
}
