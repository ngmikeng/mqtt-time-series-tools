package com.mntools.mqttsuite.broker.controller;

import com.mntools.mqttsuite.broker.service.ActivityLogService;
import com.mntools.mqttsuite.broker.service.BrokerService;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.Region;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Controller for the broker start/stop control panel.
 */
public class BrokerControlController {

    private static final Logger LOG = LoggerFactory.getLogger(BrokerControlController.class);

    @FXML private Region statusIndicator;
    @FXML private Label statusLabel;
    @FXML private Button startStopButton;
    @FXML private TextField portField;
    @FXML private Label clientsLabel;
    @FXML private Label uptimeLabel;

    private final BrokerService brokerService = BrokerService.getInstance();

    @FXML
    public void initialize() {
        // Bind status indicator
        brokerService.runningProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                statusIndicator.getStyleClass().remove("status-off");
                if (!statusIndicator.getStyleClass().contains("status-on")) {
                    statusIndicator.getStyleClass().add("status-on");
                }
                statusLabel.setText("RUNNING");
                startStopButton.setText("Stop Broker");
                portField.setDisable(true);
            } else {
                statusIndicator.getStyleClass().remove("status-on");
                if (!statusIndicator.getStyleClass().contains("status-off")) {
                    statusIndicator.getStyleClass().add("status-off");
                }
                statusLabel.setText("STOPPED");
                startStopButton.setText("Start Broker");
                portField.setDisable(false);
            }
        });

        // Bind clients count
        brokerService.connectedClientsProperty().addListener((obs, oldVal, newVal) -> {
            clientsLabel.setText("Clients: " + newVal.intValue());
        });

        // Bind uptime
        brokerService.uptimeSecondsProperty().addListener((obs, oldVal, newVal) -> {
            long secs = newVal.longValue();
            long h = secs / 3600;
            long m = (secs % 3600) / 60;
            long s = secs % 60;
            uptimeLabel.setText(String.format("Uptime: %02d:%02d:%02d", h, m, s));
        });
    }

    @FXML
    private void handleStartStop() {
        if (brokerService.isRunning()) {
            brokerService.stop();
        } else {
            try {
                int port = Integer.parseInt(portField.getText().trim());
                brokerService.start(port);
            } catch (NumberFormatException e) {
                ActivityLogService.getInstance().log("Invalid port number: " + portField.getText());
            } catch (Exception e) {
                LOG.error("Failed to start broker", e);
                ActivityLogService.getInstance().log("ERROR: Failed to start broker — " + e.getMessage());
            }
        }
    }
}
