package com.mntools.mqttsuite.shared.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Configuration for an MQTT topic — name, QoS, data source type.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class TopicConfig {

    private String topicName;
    private int qos = 0;
    private boolean retained = false;
    private String dataSourceType = "SIMULATOR"; // "SIMULATOR" or "CSV"

    public TopicConfig() {}

    public TopicConfig(String topicName, int qos, boolean retained, String dataSourceType) {
        this.topicName = topicName;
        this.qos = qos;
        this.retained = retained;
        this.dataSourceType = dataSourceType;
    }

    public String getTopicName() { return topicName; }
    public void setTopicName(String topicName) { this.topicName = topicName; }

    public int getQos() { return qos; }
    public void setQos(int qos) { this.qos = qos; }

    public boolean isRetained() { return retained; }
    public void setRetained(boolean retained) { this.retained = retained; }

    public String getDataSourceType() { return dataSourceType; }
    public void setDataSourceType(String dataSourceType) { this.dataSourceType = dataSourceType; }

    @Override
    public String toString() {
        return topicName + " (QoS " + qos + ", " + dataSourceType + ")";
    }
}
