package com.mntools.mqttsuite.shared.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.mntools.mqttsuite.shared.enums.FieldType;
import com.mntools.mqttsuite.shared.enums.GenerationStrategy;

import java.util.ArrayList;
import java.util.List;

/**
 * Configuration for a single simulated field within a topic.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class SimulatorFieldConfig {

    private String fieldName;
    private FieldType fieldType = FieldType.DOUBLE;
    private GenerationStrategy strategy = GenerationStrategy.RANDOM;

    // RANDOM params
    private double randomMin = 0.0;
    private double randomMax = 100.0;

    // SINE_WAVE params
    private double sineAmplitude = 1.0;
    private double sineFrequency = 1.0;  // Hz
    private double sineOffset = 0.0;     // vertical shift
    private double sinePhase = 0.0;      // radians

    // LINEAR_RAMP params
    private double rampStart = 0.0;
    private double rampStep = 1.0;
    private double rampMax = 100.0;
    private boolean rampLoop = true;

    // STATIC param
    private String staticValue = "0";

    // STRING_ENUM values
    private List<String> enumValues = new ArrayList<>();

    public SimulatorFieldConfig() {}

    public SimulatorFieldConfig(String fieldName, FieldType fieldType, GenerationStrategy strategy) {
        this.fieldName = fieldName;
        this.fieldType = fieldType;
        this.strategy = strategy;
    }

    // --- Getters and Setters ---

    public String getFieldName() { return fieldName; }
    public void setFieldName(String fieldName) { this.fieldName = fieldName; }

    public FieldType getFieldType() { return fieldType; }
    public void setFieldType(FieldType fieldType) { this.fieldType = fieldType; }

    public GenerationStrategy getStrategy() { return strategy; }
    public void setStrategy(GenerationStrategy strategy) { this.strategy = strategy; }

    public double getRandomMin() { return randomMin; }
    public void setRandomMin(double randomMin) { this.randomMin = randomMin; }

    public double getRandomMax() { return randomMax; }
    public void setRandomMax(double randomMax) { this.randomMax = randomMax; }

    public double getSineAmplitude() { return sineAmplitude; }
    public void setSineAmplitude(double sineAmplitude) { this.sineAmplitude = sineAmplitude; }

    public double getSineFrequency() { return sineFrequency; }
    public void setSineFrequency(double sineFrequency) { this.sineFrequency = sineFrequency; }

    public double getSineOffset() { return sineOffset; }
    public void setSineOffset(double sineOffset) { this.sineOffset = sineOffset; }

    public double getSinePhase() { return sinePhase; }
    public void setSinePhase(double sinePhase) { this.sinePhase = sinePhase; }

    public double getRampStart() { return rampStart; }
    public void setRampStart(double rampStart) { this.rampStart = rampStart; }

    public double getRampStep() { return rampStep; }
    public void setRampStep(double rampStep) { this.rampStep = rampStep; }

    public double getRampMax() { return rampMax; }
    public void setRampMax(double rampMax) { this.rampMax = rampMax; }

    public boolean isRampLoop() { return rampLoop; }
    public void setRampLoop(boolean rampLoop) { this.rampLoop = rampLoop; }

    public String getStaticValue() { return staticValue; }
    public void setStaticValue(String staticValue) { this.staticValue = staticValue; }

    public List<String> getEnumValues() { return enumValues; }
    public void setEnumValues(List<String> enumValues) { this.enumValues = enumValues; }

    @Override
    public String toString() {
        return fieldName + " (" + fieldType + ", " + strategy + ")";
    }
}
