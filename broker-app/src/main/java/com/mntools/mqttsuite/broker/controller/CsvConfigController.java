package com.mntools.mqttsuite.broker.controller;

import com.mntools.mqttsuite.broker.csv.CsvWizardDialog;
import com.mntools.mqttsuite.broker.model.TopicEntry;
import com.mntools.mqttsuite.broker.service.ActivityLogService;
import com.mntools.mqttsuite.shared.enums.ColumnRole;
import com.mntools.mqttsuite.shared.model.CsvColumnMapping;
import com.mntools.mqttsuite.shared.model.CsvPlaybackConfig;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Controller for the CSV data source configuration panel.
 */
public class CsvConfigController {

    @FXML private Label csvFileLabel;
    @FXML private VBox configSummaryBox;
    @FXML private Label summaryFileLabel;
    @FXML private Label summaryTimestampLabel;
    @FXML private Label summaryColumnsLabel;
    @FXML private Label summaryModeLabel;

    @FXML
    public void initialize() {
        MainLayoutController.selectedTopicProperty().addListener((obs, oldVal, newVal) -> {
            updateSummary(newVal);
        });
    }

    @FXML
    private void handleOpenWizard() {
        CsvWizardDialog wizard = new CsvWizardDialog();
        Optional<CsvPlaybackConfig> result = wizard.showAndWait();
        result.ifPresent(config -> {
            TopicEntry entry = MainLayoutController.getSelectedTopic();
            if (entry != null) {
                entry.setCsvPlaybackConfig(config);
                updateSummary(entry);
                ActivityLogService.getInstance().log("CSV configured for topic: " + entry.getConfig().getTopicName());
            }
        });
    }

    private void updateSummary(TopicEntry entry) {
        if (entry == null || entry.getCsvPlaybackConfig() == null) {
            csvFileLabel.setText("No file configured");
            configSummaryBox.setVisible(false);
            configSummaryBox.setManaged(false);
            return;
        }

        CsvPlaybackConfig cfg = entry.getCsvPlaybackConfig();
        csvFileLabel.setText(cfg.getCsvFile().getName());

        // File info
        summaryFileLabel.setText("File: " + cfg.getCsvFile().getName());

        // Timestamp info
        cfg.getColumnMappings().stream()
                .filter(m -> m.getRole() == ColumnRole.TIMESTAMP)
                .findFirst()
                .ifPresentOrElse(
                        ts -> summaryTimestampLabel.setText("Timestamp: " + ts.getColumnName()
                                + " (" + ts.getTimestampFormat() + ")"),
                        () -> summaryTimestampLabel.setText("Timestamp: index-based"));

        // Value columns
        String valueColumns = cfg.getColumnMappings().stream()
                .filter(m -> m.getRole() == ColumnRole.VALUE)
                .map(CsvColumnMapping::getColumnName)
                .collect(Collectors.joining(", "));
        summaryColumnsLabel.setText("Values: " + valueColumns);

        // Mode
        summaryModeLabel.setText("Mode: " + cfg.getPlaybackMode()
                + " | Interval: " + cfg.getFixedIntervalMs() + "ms"
                + " | Loop: " + (cfg.isLoop() ? "Yes" : "No"));

        configSummaryBox.setVisible(true);
        configSummaryBox.setManaged(true);
    }
}
