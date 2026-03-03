package com.mntools.mqttsuite.broker.controller;

import com.mntools.mqttsuite.broker.model.TopicEntry;
import com.mntools.mqttsuite.broker.service.PublisherEngine;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TabPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;

import java.io.IOException;

/**
 * Controller for the main broker application layout.
 */
public class MainLayoutController {

    @FXML private StackPane dataSourcePane;
    @FXML private TabPane contentTabPane;
    @FXML private Label versionLabel;

    // Shared selected topic property — child controllers observe this
    private static final ObjectProperty<TopicEntry> selectedTopic = new SimpleObjectProperty<>();

    private Node simulatorConfigView;
    private Node csvConfigView;

    @FXML
    public void initialize() {
        // Listen for topic selection changes to swap data source config panel
        selectedTopic.addListener((obs, oldVal, newVal) -> {
            updateDataSourcePanel(newVal);
        });
    }

    private void updateDataSourcePanel(TopicEntry topic) {
        if (topic == null) {
            dataSourcePane.getChildren().clear();
            dataSourcePane.getChildren().add(new Label("Select a topic to configure its data source"));
            return;
        }

        try {
            dataSourcePane.getChildren().clear();
            if ("CSV".equals(topic.getConfig().getDataSourceType())) {
                if (csvConfigView == null) {
                    csvConfigView = FXMLLoader.load(getClass().getResource(
                            "/com/mntools/mqttsuite/broker/view/csv-config.fxml"));
                }
                dataSourcePane.getChildren().add(csvConfigView);
            } else {
                if (simulatorConfigView == null) {
                    simulatorConfigView = FXMLLoader.load(getClass().getResource(
                            "/com/mntools/mqttsuite/broker/view/simulator-config.fxml"));
                }
                dataSourcePane.getChildren().add(simulatorConfigView);
            }
            // Switch to Data Source tab
            contentTabPane.getSelectionModel().select(0);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static ObjectProperty<TopicEntry> selectedTopicProperty() {
        return selectedTopic;
    }

    public static TopicEntry getSelectedTopic() {
        return selectedTopic.get();
    }
}
