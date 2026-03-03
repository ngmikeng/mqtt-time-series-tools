package com.mntools.mqttsuite.broker.controller;

import com.mntools.mqttsuite.broker.model.TopicEntry;
import com.mntools.mqttsuite.broker.service.ActivityLogService;
import com.mntools.mqttsuite.broker.service.ProfileService;
import com.mntools.mqttsuite.shared.enums.FieldType;
import com.mntools.mqttsuite.shared.enums.GenerationStrategy;
import com.mntools.mqttsuite.shared.model.SimulatorFieldConfig;
import com.mntools.mqttsuite.shared.model.SimulatorProfile;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * Controller for the simulator data source configuration panel.
 */
public class SimulatorConfigController {

    @FXML private TableView<SimulatorFieldConfig> fieldsTable;
    @FXML private TableColumn<SimulatorFieldConfig, String> nameColumn;
    @FXML private TableColumn<SimulatorFieldConfig, String> typeColumn;
    @FXML private TableColumn<SimulatorFieldConfig, String> strategyColumn;
    @FXML private TableColumn<SimulatorFieldConfig, String> paramsColumn;
    @FXML private Spinner<Integer> intervalSpinner;
    @FXML private ChoiceBox<String> formatChoiceBox;
    @FXML private CheckBox injectTimestampCheck;

    private final ObservableList<SimulatorFieldConfig> fields = FXCollections.observableArrayList();
    private final ProfileService profileService = new ProfileService();

    @FXML
    public void initialize() {
        fieldsTable.setItems(fields);

        nameColumn.setCellValueFactory(cd ->
                new SimpleStringProperty(cd.getValue().getFieldName()));
        typeColumn.setCellValueFactory(cd ->
                new SimpleStringProperty(cd.getValue().getFieldType().name()));
        strategyColumn.setCellValueFactory(cd ->
                new SimpleStringProperty(cd.getValue().getStrategy().name()));
        paramsColumn.setCellValueFactory(cd -> {
            SimulatorFieldConfig f = cd.getValue();
            String params = switch (f.getStrategy()) {
                case RANDOM -> String.format("min=%.1f, max=%.1f", f.getRandomMin(), f.getRandomMax());
                case SINE_WAVE -> String.format("amp=%.1f, freq=%.2f, off=%.1f", f.getSineAmplitude(), f.getSineFrequency(), f.getSineOffset());
                case LINEAR_RAMP -> String.format("start=%.1f, step=%.1f, max=%.1f", f.getRampStart(), f.getRampStep(), f.getRampMax());
                case STATIC -> "value=" + f.getStaticValue();
            };
            return new SimpleStringProperty(params);
        });

        // Interval spinner
        intervalSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(
                100, 60000, 1000, 100));

        // Format choice box
        formatChoiceBox.setItems(FXCollections.observableArrayList("JSON", "CSV_ROW", "PLAIN_NUMERIC"));
        formatChoiceBox.setValue("JSON");

        // Load current topic's profile when topic changes
        MainLayoutController.selectedTopicProperty().addListener((obs, oldVal, newVal) -> {
            loadFromTopic(newVal);
        });
    }

    private void loadFromTopic(TopicEntry entry) {
        fields.clear();
        if (entry != null && entry.getSimulatorProfile() != null) {
            SimulatorProfile profile = entry.getSimulatorProfile();
            fields.addAll(profile.getFields());
            intervalSpinner.getValueFactory().setValue((int) profile.getPublishIntervalMs());
            formatChoiceBox.setValue(profile.getPayloadFormat());
            injectTimestampCheck.setSelected(profile.isInjectTimestamp());
        }
    }

    private void saveToTopic() {
        TopicEntry entry = MainLayoutController.getSelectedTopic();
        if (entry == null) return;

        SimulatorProfile profile = entry.getSimulatorProfile();
        if (profile == null) {
            profile = new SimulatorProfile(entry.getConfig().getTopicName());
            entry.setSimulatorProfile(profile);
        }
        profile.setFields(new java.util.ArrayList<>(fields));
        profile.setPublishIntervalMs(intervalSpinner.getValue());
        profile.setPayloadFormat(formatChoiceBox.getValue());
        profile.setInjectTimestamp(injectTimestampCheck.isSelected());
    }

    @FXML
    private void handleAddField() {
        Optional<SimulatorFieldConfig> result = showFieldEditorDialog(null);
        result.ifPresent(field -> {
            fields.add(field);
            saveToTopic();
        });
    }

    @FXML
    private void handleEditField() {
        SimulatorFieldConfig selected = fieldsTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        Optional<SimulatorFieldConfig> result = showFieldEditorDialog(selected);
        result.ifPresent(updated -> {
            int idx = fields.indexOf(selected);
            fields.set(idx, updated);
            saveToTopic();
        });
    }

    @FXML
    private void handleRemoveField() {
        SimulatorFieldConfig selected = fieldsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            fields.remove(selected);
            saveToTopic();
        }
    }

    @FXML
    private void handleSaveProfile() {
        saveToTopic();
        TopicEntry entry = MainLayoutController.getSelectedTopic();
        if (entry == null || entry.getSimulatorProfile() == null) return;

        TextInputDialog dialog = new TextInputDialog(entry.getSimulatorProfile().getProfileName());
        dialog.setTitle("Save Profile");
        dialog.setHeaderText("Enter profile name");
        dialog.showAndWait().ifPresent(name -> {
            try {
                entry.getSimulatorProfile().setProfileName(name);
                profileService.save(entry.getSimulatorProfile());
                ActivityLogService.getInstance().log("Profile saved: " + name);
            } catch (IOException e) {
                ActivityLogService.getInstance().log("ERROR saving profile: " + e.getMessage());
            }
        });
    }

    @FXML
    private void handleLoadProfile() {
        List<String> profiles = profileService.listProfiles();
        if (profiles.isEmpty()) {
            new Alert(Alert.AlertType.INFORMATION, "No saved profiles found.").showAndWait();
            return;
        }

        ChoiceDialog<String> dialog = new ChoiceDialog<>(profiles.get(0), profiles);
        dialog.setTitle("Load Profile");
        dialog.setHeaderText("Select a profile to load");
        dialog.showAndWait().ifPresent(name -> {
            try {
                SimulatorProfile profile = profileService.load(name);
                TopicEntry entry = MainLayoutController.getSelectedTopic();
                if (entry != null) {
                    entry.setSimulatorProfile(profile);
                    loadFromTopic(entry);
                    ActivityLogService.getInstance().log("Profile loaded: " + name);
                }
            } catch (IOException e) {
                ActivityLogService.getInstance().log("ERROR loading profile: " + e.getMessage());
            }
        });
    }

    private Optional<SimulatorFieldConfig> showFieldEditorDialog(SimulatorFieldConfig existing) {
        Dialog<SimulatorFieldConfig> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Add Field" : "Edit Field");

        ButtonType okButton = new ButtonType("OK", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(okButton, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        TextField nameField = new TextField(existing != null ? existing.getFieldName() : "field1");
        ChoiceBox<FieldType> typeBox = new ChoiceBox<>(FXCollections.observableArrayList(FieldType.values()));
        typeBox.setValue(existing != null ? existing.getFieldType() : FieldType.DOUBLE);
        ChoiceBox<GenerationStrategy> strategyBox = new ChoiceBox<>(
                FXCollections.observableArrayList(GenerationStrategy.values()));
        strategyBox.setValue(existing != null ? existing.getStrategy() : GenerationStrategy.RANDOM);

        // RANDOM params
        TextField minField = new TextField(existing != null ? String.valueOf(existing.getRandomMin()) : "0");
        TextField maxField = new TextField(existing != null ? String.valueOf(existing.getRandomMax()) : "100");

        // SINE_WAVE params
        TextField ampField = new TextField(existing != null ? String.valueOf(existing.getSineAmplitude()) : "1.0");
        TextField freqField = new TextField(existing != null ? String.valueOf(existing.getSineFrequency()) : "1.0");
        TextField offsetField = new TextField(existing != null ? String.valueOf(existing.getSineOffset()) : "0.0");
        TextField phaseField = new TextField(existing != null ? String.valueOf(existing.getSinePhase()) : "0.0");

        // LINEAR_RAMP params
        TextField rampStartField = new TextField(existing != null ? String.valueOf(existing.getRampStart()) : "0");
        TextField rampStepField = new TextField(existing != null ? String.valueOf(existing.getRampStep()) : "1.0");
        TextField rampMaxField = new TextField(existing != null ? String.valueOf(existing.getRampMax()) : "100");
        CheckBox rampLoopCheck = new CheckBox("Loop");
        rampLoopCheck.setSelected(existing == null || existing.isRampLoop());

        // STATIC
        TextField staticField = new TextField(existing != null ? existing.getStaticValue() : "0");

        VBox paramsBox = new VBox(5);

        Runnable updateParams = () -> {
            paramsBox.getChildren().clear();
            switch (strategyBox.getValue()) {
                case RANDOM -> {
                    paramsBox.getChildren().addAll(
                            new Label("Min:"), minField, new Label("Max:"), maxField);
                }
                case SINE_WAVE -> {
                    paramsBox.getChildren().addAll(
                            new Label("Amplitude:"), ampField,
                            new Label("Frequency (Hz):"), freqField,
                            new Label("Offset:"), offsetField,
                            new Label("Phase (rad):"), phaseField);
                }
                case LINEAR_RAMP -> {
                    paramsBox.getChildren().addAll(
                            new Label("Start:"), rampStartField,
                            new Label("Step:"), rampStepField,
                            new Label("Max:"), rampMaxField, rampLoopCheck);
                }
                case STATIC -> {
                    paramsBox.getChildren().addAll(new Label("Value:"), staticField);
                }
            }
        };

        strategyBox.setOnAction(e -> updateParams.run());
        updateParams.run();

        grid.add(new Label("Field Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Type:"), 0, 1);
        grid.add(typeBox, 1, 1);
        grid.add(new Label("Strategy:"), 0, 2);
        grid.add(strategyBox, 1, 2);
        grid.add(new Label("Parameters:"), 0, 3);
        grid.add(paramsBox, 1, 3);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == okButton) {
                SimulatorFieldConfig config = new SimulatorFieldConfig(
                        nameField.getText().trim(),
                        typeBox.getValue(),
                        strategyBox.getValue());

                config.setRandomMin(parseDouble(minField.getText(), 0));
                config.setRandomMax(parseDouble(maxField.getText(), 100));
                config.setSineAmplitude(parseDouble(ampField.getText(), 1));
                config.setSineFrequency(parseDouble(freqField.getText(), 1));
                config.setSineOffset(parseDouble(offsetField.getText(), 0));
                config.setSinePhase(parseDouble(phaseField.getText(), 0));
                config.setRampStart(parseDouble(rampStartField.getText(), 0));
                config.setRampStep(parseDouble(rampStepField.getText(), 1));
                config.setRampMax(parseDouble(rampMaxField.getText(), 100));
                config.setRampLoop(rampLoopCheck.isSelected());
                config.setStaticValue(staticField.getText().trim());

                return config;
            }
            return null;
        });

        return dialog.showAndWait();
    }

    private double parseDouble(String text, double defaultVal) {
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            return defaultVal;
        }
    }
}
