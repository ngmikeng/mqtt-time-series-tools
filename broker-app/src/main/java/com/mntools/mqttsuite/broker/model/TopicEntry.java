package com.mntools.mqttsuite.broker.model;

import com.mntools.mqttsuite.shared.model.CsvPlaybackConfig;
import com.mntools.mqttsuite.shared.model.SimulatorProfile;
import com.mntools.mqttsuite.shared.model.TopicConfig;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

/**
 * JavaFX-observable model wrapping a TopicConfig with additional UI state.
 */
public class TopicEntry {

    private final TopicConfig config;
    private final BooleanProperty publishing = new SimpleBooleanProperty(false);

    private SimulatorProfile simulatorProfile;
    private CsvPlaybackConfig csvPlaybackConfig;

    public TopicEntry(TopicConfig config) {
        this.config = config;
    }

    public TopicConfig getConfig() { return config; }

    public BooleanProperty publishingProperty() { return publishing; }
    public boolean isPublishing() { return publishing.get(); }
    public void setPublishing(boolean publishing) { this.publishing.set(publishing); }

    public SimulatorProfile getSimulatorProfile() { return simulatorProfile; }
    public void setSimulatorProfile(SimulatorProfile simulatorProfile) {
        this.simulatorProfile = simulatorProfile;
    }

    public CsvPlaybackConfig getCsvPlaybackConfig() { return csvPlaybackConfig; }
    public void setCsvPlaybackConfig(CsvPlaybackConfig csvPlaybackConfig) {
        this.csvPlaybackConfig = csvPlaybackConfig;
    }

    @Override
    public String toString() {
        return config.getTopicName();
    }
}
