package com.mntools.mqttsuite.shared.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * Named, saveable simulator configuration profile.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class SimulatorProfile {

    private String profileName;
    private List<SimulatorFieldConfig> fields = new ArrayList<>();
    private long publishIntervalMs = 1000;
    private String payloadFormat = "JSON"; // "JSON", "CSV_ROW", "PLAIN_NUMERIC"
    private boolean injectTimestamp = true;

    public SimulatorProfile() {}

    public SimulatorProfile(String profileName) {
        this.profileName = profileName;
    }

    public String getProfileName() { return profileName; }
    public void setProfileName(String profileName) { this.profileName = profileName; }

    public List<SimulatorFieldConfig> getFields() { return fields; }
    public void setFields(List<SimulatorFieldConfig> fields) { this.fields = fields; }

    public long getPublishIntervalMs() { return publishIntervalMs; }
    public void setPublishIntervalMs(long publishIntervalMs) { this.publishIntervalMs = publishIntervalMs; }

    public String getPayloadFormat() { return payloadFormat; }
    public void setPayloadFormat(String payloadFormat) { this.payloadFormat = payloadFormat; }

    public boolean isInjectTimestamp() { return injectTimestamp; }
    public void setInjectTimestamp(boolean injectTimestamp) { this.injectTimestamp = injectTimestamp; }

    @Override
    public String toString() {
        return profileName + " (" + fields.size() + " fields, " + publishIntervalMs + "ms)";
    }
}
