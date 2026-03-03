package com.mntools.mqttsuite.client.controller;

import com.mntools.mqttsuite.client.service.MqttClientService;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.Region;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URL;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Controller for the MQTT connection panel.
 */
public class ConnectionPanelController implements Initializable {

    private static final Logger LOG = LoggerFactory.getLogger(ConnectionPanelController.class);

    @FXML private Region statusIndicator;
    @FXML private TextField hostField;
    @FXML private TextField portField;
    @FXML private TextField clientIdField;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button connectButton;
    @FXML private Label statusLabel;

    private final MqttClientService mqttService = MqttClientService.getInstance();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Default values
        hostField.setText("localhost");
        portField.setText("1883");
        clientIdField.setText("client-" + UUID.randomUUID().toString().substring(0, 8));

        // Bind status label
        statusLabel.textProperty().bind(mqttService.connectionStatusProperty());

        // Toggle button text and indicator
        mqttService.connectedProperty().addListener((obs, oldVal, newVal) -> {
            connectButton.setText(newVal ? "Disconnect" : "Connect");
            statusIndicator.getStyleClass().removeAll("status-on", "status-off");
            statusIndicator.getStyleClass().add(newVal ? "status-on" : "status-off");
        });

        // Initial indicator state
        statusIndicator.getStyleClass().add("status-indicator");
        statusIndicator.getStyleClass().add("status-off");
    }

    @FXML
    private void handleConnect() {
        if (mqttService.isConnected()) {
            mqttService.disconnect();
        } else {
            String host = hostField.getText().trim();
            int port;
            try {
                port = Integer.parseInt(portField.getText().trim());
            } catch (NumberFormatException e) {
                statusLabel.textProperty().unbind();
                statusLabel.setText("ERROR: Invalid port number");
                statusLabel.textProperty().bind(mqttService.connectionStatusProperty());
                return;
            }
            String clientId = clientIdField.getText().trim();
            String username = usernameField != null ? usernameField.getText().trim() : "";
            String password = passwordField != null ? passwordField.getText().trim() : "";

            connectButton.setDisable(true);

            CompletableFuture.runAsync(() -> {
                try {
                    mqttService.connect(host, port, clientId, username, password);
                } catch (Exception e) {
                    LOG.error("Connection failed: {}", e.getMessage());
                }
            }).whenComplete((v, ex) -> {
                Platform.runLater(() -> connectButton.setDisable(false));
            });
        }
    }
}
