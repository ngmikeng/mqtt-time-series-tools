package com.mntools.mqttsuite.client.service;

import javafx.application.Platform;
import javafx.beans.property.*;
import org.eclipse.paho.client.mqttv3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * Singleton MQTT client service wrapping Eclipse Paho.
 */
public class MqttClientService {

    private static final Logger LOG = LoggerFactory.getLogger(MqttClientService.class);
    private static final MqttClientService INSTANCE = new MqttClientService();

    private MqttClient client;

    private final StringProperty connectionStatus = new SimpleStringProperty("DISCONNECTED");
    private final BooleanProperty connected = new SimpleBooleanProperty(false);

    // topic filter → list of handlers
    private final Map<String, List<Consumer<MqttMessage>>> handlers = new ConcurrentHashMap<>();

    private MqttClientService() {}

    public static MqttClientService getInstance() {
        return INSTANCE;
    }

    public void connect(String host, int port, String clientId, String username, String password)
            throws MqttException {
        if (client != null && client.isConnected()) {
            disconnect();
        }

        Platform.runLater(() -> connectionStatus.set("CONNECTING"));

        String brokerUrl = "tcp://" + host + ":" + port;
        client = new MqttClient(brokerUrl, clientId, null); // null = MemoryPersistence not needed

        MqttConnectOptions options = new MqttConnectOptions();
        options.setCleanSession(true);
        options.setConnectionTimeout(10);
        options.setKeepAliveInterval(30);
        options.setAutomaticReconnect(true);

        if (username != null && !username.isBlank()) {
            options.setUserName(username);
            if (password != null && !password.isBlank()) {
                options.setPassword(password.toCharArray());
            }
        }

        client.setCallback(new MqttCallback() {
            @Override
            public void connectionLost(Throwable cause) {
                LOG.warn("Connection lost: {}", cause.getMessage());
                Platform.runLater(() -> {
                    connected.set(false);
                    connectionStatus.set("DISCONNECTED");
                });
            }

            @Override
            public void messageArrived(String topic, MqttMessage message) {
                // Dispatch to all matching handlers
                handlers.forEach((filter, consumers) -> {
                    if (topicMatchesFilter(topic, filter)) {
                        for (Consumer<MqttMessage> handler : consumers) {
                            try {
                                handler.accept(message);
                            } catch (Exception e) {
                                LOG.error("Handler error for topic '{}': {}", topic, e.getMessage());
                            }
                        }
                    }
                });
            }

            @Override
            public void deliveryComplete(IMqttDeliveryToken token) {
                // Not used for subscriber
            }
        });

        try {
            client.connect(options);
            Platform.runLater(() -> {
                connected.set(true);
                connectionStatus.set("CONNECTED");
            });
            LOG.info("Connected to broker at {}", brokerUrl);
        } catch (MqttException e) {
            Platform.runLater(() -> {
                connected.set(false);
                connectionStatus.set("ERROR: " + e.getMessage());
            });
            throw e;
        }
    }

    public void disconnect() {
        if (client != null && client.isConnected()) {
            try {
                client.disconnect();
                LOG.info("Disconnected from broker");
            } catch (MqttException e) {
                LOG.error("Error disconnecting: {}", e.getMessage());
            }
        }
        Platform.runLater(() -> {
            connected.set(false);
            connectionStatus.set("DISCONNECTED");
        });
    }

    public void subscribe(String topicFilter, Consumer<MqttMessage> handler) {
        handlers.computeIfAbsent(topicFilter, k -> Collections.synchronizedList(new ArrayList<>()))
                .add(handler);

        if (client != null && client.isConnected()) {
            try {
                client.subscribe(topicFilter);
                LOG.info("Subscribed to '{}'", topicFilter);
            } catch (MqttException e) {
                LOG.error("Failed to subscribe to '{}': {}", topicFilter, e.getMessage());
            }
        }
    }

    public void unsubscribe(String topicFilter) {
        handlers.remove(topicFilter);

        if (client != null && client.isConnected()) {
            try {
                client.unsubscribe(topicFilter);
                LOG.info("Unsubscribed from '{}'", topicFilter);
            } catch (MqttException e) {
                LOG.error("Failed to unsubscribe from '{}': {}", topicFilter, e.getMessage());
            }
        }
    }

    public boolean isConnected() {
        return client != null && client.isConnected();
    }

    public StringProperty connectionStatusProperty() { return connectionStatus; }
    public BooleanProperty connectedProperty() { return connected; }

    /**
     * Simple MQTT topic filter matching (supports + and # wildcards).
     */
    private boolean topicMatchesFilter(String topic, String filter) {
        if (filter.equals("#")) return true;
        if (filter.equals(topic)) return true;

        String[] topicParts = topic.split("/");
        String[] filterParts = filter.split("/");

        for (int i = 0; i < filterParts.length; i++) {
            if (filterParts[i].equals("#")) return true;
            if (i >= topicParts.length) return false;
            if (!filterParts[i].equals("+") && !filterParts[i].equals(topicParts[i])) return false;
        }

        return topicParts.length == filterParts.length;
    }
}
