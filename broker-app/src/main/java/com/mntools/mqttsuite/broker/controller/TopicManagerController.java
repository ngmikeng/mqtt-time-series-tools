package com.mntools.mqttsuite.broker.controller;

import com.mntools.mqttsuite.broker.model.TopicEntry;
import com.mntools.mqttsuite.broker.service.ActivityLogService;
import com.mntools.mqttsuite.broker.service.PublisherEngine;
import com.mntools.mqttsuite.shared.model.TopicConfig;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;

import java.util.Optional;

/**
 * Controller for the topic list manager.
 */
public class TopicManagerController {

    @FXML private ListView<TopicEntry> topicListView;

    private final ObservableList<TopicEntry> topics = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        topicListView.setItems(topics);

        // Custom cell factory with play/stop button
        topicListView.setCellFactory(lv -> new ListCell<>() {
            private final Button playButton = new Button("▶");
            private final Region indicator = new Region();
            private final Label nameLabel = new Label();
            private final Label badgeLabel = new Label();

            {
                indicator.getStyleClass().addAll("status-indicator", "status-off");
                indicator.setMinSize(8, 8);
                indicator.setMaxSize(8, 8);
                badgeLabel.getStyleClass().add("badge");
                playButton.setOnAction(e -> {
                    TopicEntry entry = getItem();
                    if (entry != null) {
                        togglePublishing(entry);
                    }
                });
            }

            @Override
            protected void updateItem(TopicEntry item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    nameLabel.setText(item.getConfig().getTopicName());
                    String srcType = item.getConfig().getDataSourceType();
                    badgeLabel.setText(srcType);
                    badgeLabel.getStyleClass().removeAll("badge-sim", "badge-csv");
                    badgeLabel.getStyleClass().add("CSV".equals(srcType) ? "badge-csv" : "badge-sim");

                    indicator.getStyleClass().removeAll("status-on", "status-off");
                    indicator.getStyleClass().add(item.isPublishing() ? "status-on" : "status-off");
                    playButton.setText(item.isPublishing() ? "⏹" : "▶");

                    javafx.scene.layout.HBox box = new javafx.scene.layout.HBox(8,
                            indicator, nameLabel, badgeLabel,
                            new javafx.scene.layout.Pane() {{ javafx.scene.layout.HBox.setHgrow(this, javafx.scene.layout.Priority.ALWAYS); }},
                            playButton);
                    box.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                    setGraphic(box);
                }
            }
        });

        // Notify MainLayoutController of selection changes
        topicListView.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> MainLayoutController.selectedTopicProperty().set(newVal));
    }

    private void togglePublishing(TopicEntry entry) {
        if (entry.isPublishing()) {
            PublisherEngine.getInstance().stopPublishing(entry.getConfig().getTopicName());
            entry.setPublishing(false);
            ActivityLogService.getInstance().log("Stopped publishing: " + entry.getConfig().getTopicName());
        } else {
            try {
                if ("CSV".equals(entry.getConfig().getDataSourceType())) {
                    if (entry.getCsvPlaybackConfig() != null) {
                        PublisherEngine.getInstance().startCsvPlayback(entry.getConfig(), entry.getCsvPlaybackConfig());
                        entry.setPublishing(true);
                    } else {
                        ActivityLogService.getInstance().log("No CSV config for topic: " + entry.getConfig().getTopicName());
                    }
                } else {
                    if (entry.getSimulatorProfile() != null) {
                        PublisherEngine.getInstance().startSimulator(entry.getConfig(), entry.getSimulatorProfile());
                        entry.setPublishing(true);
                    } else {
                        ActivityLogService.getInstance().log("No simulator config for topic: " + entry.getConfig().getTopicName());
                    }
                }
            } catch (Exception e) {
                ActivityLogService.getInstance().log("ERROR starting publisher: " + e.getMessage());
            }
        }
        topicListView.refresh();
    }

    @FXML
    private void handleAddTopic() {
        Dialog<TopicConfig> dialog = new Dialog<>();
        dialog.setTitle("Add Topic");
        dialog.setHeaderText("Configure a new MQTT topic");

        ButtonType addButton = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButton, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        TextField topicField = new TextField("sensors/data");
        ChoiceBox<Integer> qosBox = new ChoiceBox<>(FXCollections.observableArrayList(0, 1, 2));
        qosBox.setValue(0);
        ChoiceBox<String> sourceBox = new ChoiceBox<>(FXCollections.observableArrayList("SIMULATOR", "CSV"));
        sourceBox.setValue("SIMULATOR");

        grid.add(new Label("Topic Name:"), 0, 0);
        grid.add(topicField, 1, 0);
        grid.add(new Label("QoS:"), 0, 1);
        grid.add(qosBox, 1, 1);
        grid.add(new Label("Data Source:"), 0, 2);
        grid.add(sourceBox, 1, 2);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == addButton) {
                return new TopicConfig(
                        topicField.getText().trim(),
                        qosBox.getValue(),
                        false,
                        sourceBox.getValue());
            }
            return null;
        });

        Optional<TopicConfig> result = dialog.showAndWait();
        result.ifPresent(config -> {
            TopicEntry entry = new TopicEntry(config);
            topics.add(entry);
            ActivityLogService.getInstance().log("Added topic: " + config.getTopicName());
        });
    }

    @FXML
    private void handleRemoveTopic() {
        TopicEntry selected = topicListView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            if (selected.isPublishing()) {
                PublisherEngine.getInstance().stopPublishing(selected.getConfig().getTopicName());
            }
            topics.remove(selected);
            ActivityLogService.getInstance().log("Removed topic: " + selected.getConfig().getTopicName());
        }
    }

    public ObservableList<TopicEntry> getTopics() {
        return topics;
    }
}
