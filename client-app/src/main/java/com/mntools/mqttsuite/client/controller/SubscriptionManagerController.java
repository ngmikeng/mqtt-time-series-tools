package com.mntools.mqttsuite.client.controller;

import com.mntools.mqttsuite.client.model.RawMessage;
import com.mntools.mqttsuite.client.service.MqttClientService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;

/**
 * Manages MQTT topic subscriptions and routes messages to chart dashboard and raw log.
 */
public class SubscriptionManagerController implements Initializable {

    private static final Logger LOG = LoggerFactory.getLogger(SubscriptionManagerController.class);
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    @FXML private ListView<String> subscriptionList;
    @FXML private TextField topicField;
    @FXML private Button subscribeButton;
    @FXML private Button unsubscribeButton;

    private final ObservableList<String> subscriptions = FXCollections.observableArrayList();
    private final MqttClientService mqttService = MqttClientService.getInstance();

    private ChartDashboardController chartDashboard;
    private RawMessageLogController rawMessageLog;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        subscriptionList.setItems(subscriptions);

        // Disable subscribe when not connected
        subscribeButton.disableProperty().bind(mqttService.connectedProperty().not());
        unsubscribeButton.disableProperty().bind(
                subscriptionList.getSelectionModel().selectedItemProperty().isNull());
    }

    public void setChartDashboard(ChartDashboardController chartDashboard) {
        this.chartDashboard = chartDashboard;
    }

    public void setRawMessageLog(RawMessageLogController rawMessageLog) {
        this.rawMessageLog = rawMessageLog;
    }

    @FXML
    private void handleSubscribe() {
        String topic = topicField.getText().trim();
        if (topic.isEmpty() || subscriptions.contains(topic)) return;

        subscriptions.add(topic);

        // Add chart panel for this topic
        if (chartDashboard != null) {
            chartDashboard.addChart(topic);
        }

        // Subscribe with handler that routes to chart and raw log
        mqttService.subscribe(topic, (MqttMessage msg) -> {
            String payload = new String(msg.getPayload(), StandardCharsets.UTF_8);

            // Route to chart dashboard
            if (chartDashboard != null) {
                chartDashboard.onMessage(topic, payload);
            }

            // Route to raw message log
            if (rawMessageLog != null) {
                RawMessage raw = new RawMessage(
                        LocalTime.now().format(TIME_FMT),
                        topic,
                        payload
                );
                Platform.runLater(() -> rawMessageLog.addMessage(raw));
            }
        });

        topicField.clear();
        LOG.info("Subscribed to '{}'", topic);
    }

    @FXML
    private void handleUnsubscribe() {
        String selected = subscriptionList.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        mqttService.unsubscribe(selected);
        subscriptions.remove(selected);

        if (chartDashboard != null) {
            chartDashboard.removeChart(selected);
        }

        LOG.info("Unsubscribed from '{}'", selected);
    }
}
