package com.mntools.mqttsuite.client.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.layout.VBox;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URL;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.ResourceBundle;

/**
 * Manages chart panels — one per subscribed topic.
 */
public class ChartDashboardController implements Initializable {

    private static final Logger LOG = LoggerFactory.getLogger(ChartDashboardController.class);

    @FXML private VBox chartContainer;

    private final Map<String, ChartPanelController> chartPanels = new LinkedHashMap<>();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Empty initially
    }

    public void addChart(String topic) {
        if (chartPanels.containsKey(topic)) return;

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/mntools/mqttsuite/client/view/chart-panel.fxml"));
            Node chartNode = loader.load();
            ChartPanelController controller = loader.getController();
            controller.setTopic(topic);

            chartPanels.put(topic, controller);
            Platform.runLater(() -> chartContainer.getChildren().add(chartNode));
            LOG.info("Added chart panel for '{}'", topic);
        } catch (IOException e) {
            LOG.error("Failed to load chart-panel.fxml: {}", e.getMessage(), e);
        }
    }

    public void removeChart(String topic) {
        ChartPanelController controller = chartPanels.remove(topic);
        if (controller != null) {
            Platform.runLater(() -> {
                chartContainer.getChildren().removeIf(node ->
                        node.getUserData() != null && node.getUserData().equals(topic));
                // Also try removing by reference
                chartContainer.getChildren().removeIf(node -> {
                    if (node instanceof javafx.scene.Parent parent) {
                        return parent.getUserData() != null && parent.getUserData().equals(topic);
                    }
                    return false;
                });
            });
            LOG.info("Removed chart panel for '{}'", topic);
        }
    }

    /**
     * Route incoming message to the appropriate chart panel.
     */
    public void onMessage(String topic, String payload) {
        // Match against all chart panels (supports wildcard subscriptions)
        chartPanels.forEach((filter, controller) -> {
            if (filter.equals(topic) || topicMatchesFilter(topic, filter)) {
                controller.onMessage(payload);
            }
        });
    }

    private boolean topicMatchesFilter(String topic, String filter) {
        if (filter.equals("#")) return true;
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
