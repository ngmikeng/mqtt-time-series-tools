package com.mntools.mqttsuite.broker.service;

import org.eclipse.paho.client.mqttv3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * Internal Paho MQTT client used to publish messages to the embedded broker.
 */
public class MqttPublisherClient {

    private static final Logger LOG = LoggerFactory.getLogger(MqttPublisherClient.class);

    private MqttClient client;

    public void connect(int port) throws MqttException {
        String clientId = "broker-internal-publisher-" + UUID.randomUUID().toString().substring(0, 8);
        String brokerUrl = "tcp://localhost:" + port;

        client = new MqttClient(brokerUrl, clientId);

        MqttConnectOptions options = new MqttConnectOptions();
        options.setCleanSession(true);
        options.setConnectionTimeout(10);
        options.setKeepAliveInterval(30);
        options.setAutomaticReconnect(true);

        client.connect(options);
        LOG.info("Internal publisher connected to broker at port {}", port);
    }

    public void publish(String topic, String jsonPayload, int qos, boolean retained) throws MqttException {
        if (client == null || !client.isConnected()) {
            throw new MqttException(MqttException.REASON_CODE_CLIENT_NOT_CONNECTED);
        }

        MqttMessage message = new MqttMessage(jsonPayload.getBytes(StandardCharsets.UTF_8));
        message.setQos(qos);
        message.setRetained(retained);

        client.publish(topic, message);
    }

    public void disconnect() {
        if (client != null) {
            try {
                if (client.isConnected()) {
                    client.disconnect();
                }
                client.close();
            } catch (MqttException e) {
                LOG.warn("Error disconnecting internal publisher", e);
            }
            client = null;
        }
    }

    public boolean isConnected() {
        return client != null && client.isConnected();
    }
}
