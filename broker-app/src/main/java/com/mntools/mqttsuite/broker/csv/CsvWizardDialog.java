package com.mntools.mqttsuite.broker.csv;

import com.mntools.mqttsuite.shared.enums.ColumnRole;
import com.mntools.mqttsuite.shared.enums.PlaybackMode;
import com.mntools.mqttsuite.shared.model.CsvColumnMapping;
import com.mntools.mqttsuite.shared.model.CsvPlaybackConfig;
import com.mntools.mqttsuite.shared.util.JsonPayloadBuilder;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Four-step CSV Standardization Wizard dialog.
 * Produces a CsvPlaybackConfig on completion.
 */
public class CsvWizardDialog extends Dialog<CsvPlaybackConfig> {

    private static final Logger LOG = LoggerFactory.getLogger(CsvWizardDialog.class);

    private int currentStep = 0;
    private final StackPane contentPane = new StackPane();
    private final Label stepLabel = new Label("Step 1 of 4: Import & Preview");
    private final Button backButton = new Button("Back");
    private final Button nextButton = new Button("Next");
    private final Label errorLabel = new Label();

    // Step 1 state
    private File selectedFile;
    private char detectedDelimiter = ',';
    private boolean hasUnitsRow = false;
    private List<String[]> previewRows = new ArrayList<>();
    private String[] headers;
    private String[] unitsRow;
    private TableView<String[]> previewTable;
    private CheckBox unitsRowCheck;

    // Step 2 state
    private List<CsvColumnMapping> columnMappings = new ArrayList<>();
    private TableView<CsvColumnMapping> mappingTable;
    private TextField timestampFormatField;

    // Step 3 state
    private ToggleGroup modeGroup;
    private RadioButton realtimeRadio, fixedRadio, fastForwardRadio;
    private Spinner<Integer> intervalSpinner;
    private Spinner<Double> multiplierSpinner;
    private CheckBox loopCheck;
    private Spinner<Integer> rowOffsetSpinner;

    // Step 4 state
    private TextArea previewTextArea;

    public CsvWizardDialog() {
        setTitle("CSV Standardization Wizard");
        setResizable(true);
        getDialogPane().setPrefSize(700, 550);

        errorLabel.setStyle("-fx-text-fill: #ff5555;");
        errorLabel.setVisible(false);

        VBox topBar = new VBox(5, stepLabel, errorLabel);
        topBar.setPadding(new Insets(10));

        BorderPane mainPane = new BorderPane();
        mainPane.setTop(topBar);
        mainPane.setCenter(contentPane);

        HBox buttonBar = new HBox(10, backButton, nextButton);
        buttonBar.setAlignment(Pos.CENTER_RIGHT);
        buttonBar.setPadding(new Insets(10));
        mainPane.setBottom(buttonBar);

        getDialogPane().setContent(mainPane);
        getDialogPane().getButtonTypes().add(ButtonType.CANCEL);

        backButton.setOnAction(e -> navigateBack());
        nextButton.setOnAction(e -> navigateNext());
        backButton.setDisable(true);

        showStep(0);

        setResultConverter(btn -> null); // result set explicitly in finish
    }

    private void showStep(int step) {
        currentStep = step;
        contentPane.getChildren().clear();
        errorLabel.setVisible(false);
        backButton.setDisable(step == 0);

        switch (step) {
            case 0 -> {
                stepLabel.setText("Step 1 of 4: Import & Preview");
                nextButton.setText("Next");
                contentPane.getChildren().add(buildStep1());
            }
            case 1 -> {
                stepLabel.setText("Step 2 of 4: Column Mapping");
                nextButton.setText("Next");
                contentPane.getChildren().add(buildStep2());
            }
            case 2 -> {
                stepLabel.setText("Step 3 of 4: Playback Configuration");
                nextButton.setText("Next");
                contentPane.getChildren().add(buildStep3());
            }
            case 3 -> {
                stepLabel.setText("Step 4 of 4: Payload Preview");
                nextButton.setText("Finish");
                contentPane.getChildren().add(buildStep4());
            }
        }
    }

    private void navigateBack() {
        if (currentStep > 0) {
            showStep(currentStep - 1);
        }
    }

    private void navigateNext() {
        if (!validateCurrentStep()) return;

        if (currentStep < 3) {
            showStep(currentStep + 1);
        } else {
            // Finish — build result and close
            CsvPlaybackConfig result = buildResult();
            setResult(result);
            close();
        }
    }

    private boolean validateCurrentStep() {
        errorLabel.setVisible(false);
        switch (currentStep) {
            case 0 -> {
                if (selectedFile == null) {
                    showError("Please select a CSV file.");
                    return false;
                }
            }
            case 1 -> {
                long tsCount = columnMappings.stream().filter(m -> m.getRole() == ColumnRole.TIMESTAMP).count();
                long valCount = columnMappings.stream().filter(m -> m.getRole() == ColumnRole.VALUE).count();
                if (valCount == 0) {
                    showError("At least one VALUE column is required.");
                    return false;
                }
                // Update timestamp format from field
                if (timestampFormatField != null) {
                    columnMappings.stream()
                            .filter(m -> m.getRole() == ColumnRole.TIMESTAMP)
                            .forEach(m -> m.setTimestampFormat(timestampFormatField.getText().trim()));
                }
            }
        }
        return true;
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
    }

    // ==================== Step 1: Import & Preview ====================

    private Node buildStep1() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(10));

        HBox fileRow = new HBox(10);
        fileRow.setAlignment(Pos.CENTER_LEFT);
        Label fileLabel = new Label(selectedFile != null ? selectedFile.getName() : "No file selected");
        Button browseButton = new Button("Browse...");
        browseButton.setOnAction(e -> {
            FileChooser fc = new FileChooser();
            fc.setTitle("Select CSV File");
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
            File file = fc.showOpenDialog(getDialogPane().getScene().getWindow());
            if (file != null) {
                selectedFile = file;
                fileLabel.setText(file.getName());
                loadPreview();
            }
        });
        fileRow.getChildren().addAll(new Label("File:"), fileLabel, browseButton);

        Label delimiterLabel = new Label("Delimiter: " + delimiterDisplay(detectedDelimiter));

        unitsRowCheck = new CheckBox("Row 2 is a units/metadata row (skip in parsing)");
        unitsRowCheck.setSelected(hasUnitsRow);
        unitsRowCheck.selectedProperty().addListener((obs, o, n) -> hasUnitsRow = n);

        previewTable = new TableView<>();
        previewTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(previewTable, Priority.ALWAYS);

        if (selectedFile != null) {
            loadPreview();
        }

        box.getChildren().addAll(fileRow, delimiterLabel, unitsRowCheck, new Label("Preview (first 20 rows):"), previewTable);
        return box;
    }

    private void loadPreview() {
        try {
            detectedDelimiter = CsvParser.detectDelimiter(selectedFile);
            CsvParser parser = new CsvParser(selectedFile, detectedDelimiter, 2);
            previewRows = parser.readPreview(22); // header + units + 20 data rows

            if (previewRows.size() > 0) {
                headers = previewRows.get(0);
            }
            if (previewRows.size() > 1) {
                unitsRow = previewRows.get(1);
                hasUnitsRow = CsvParser.detectUnitsRow(unitsRow);
                if (unitsRowCheck != null) unitsRowCheck.setSelected(hasUnitsRow);
            }

            // Build preview table columns
            if (previewTable != null && headers != null) {
                previewTable.getColumns().clear();
                previewTable.getItems().clear();

                for (int i = 0; i < headers.length; i++) {
                    final int colIdx = i;
                    TableColumn<String[], String> col = new TableColumn<>(headers[i].trim());
                    col.setCellValueFactory(cd -> {
                        String[] row = cd.getValue();
                        String val = colIdx < row.length ? row[colIdx].trim() : "";
                        return new javafx.beans.property.SimpleStringProperty(val);
                    });
                    col.setPrefWidth(100);
                    previewTable.getColumns().add(col);
                }

                // Add data rows (skip header row, optionally skip units row)
                int start = 1;
                for (int i = start; i < previewRows.size() && i <= 21; i++) {
                    previewTable.getItems().add(previewRows.get(i));
                }
            }
        } catch (IOException e) {
            showError("Failed to read CSV: " + e.getMessage());
        }
    }

    private String delimiterDisplay(char d) {
        return switch (d) {
            case ',' -> "Comma (,)";
            case ';' -> "Semicolon (;)";
            case '\t' -> "Tab (\\t)";
            default -> String.valueOf(d);
        };
    }

    // ==================== Step 2: Column Mapping ====================

    private Node buildStep2() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(10));

        columnMappings.clear();
        if (headers != null) {
            for (int i = 0; i < headers.length; i++) {
                String name = headers[i].trim();
                String unit = (unitsRow != null && i < unitsRow.length) ? unitsRow[i].trim() : "";
                ColumnRole role = autoAssignRole(name, i);

                CsvColumnMapping mapping = new CsvColumnMapping(i, name, unit, role);
                if (role == ColumnRole.TIMESTAMP) {
                    mapping.setTimestampFormat("MM/dd/yyyy hh:mm:ss a");
                }
                columnMappings.add(mapping);
            }
        }

        mappingTable = new TableView<>(FXCollections.observableArrayList(columnMappings));

        TableColumn<CsvColumnMapping, String> idxCol = new TableColumn<>("#");
        idxCol.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(
                String.valueOf(cd.getValue().getColumnIndex())));
        idxCol.setPrefWidth(40);

        TableColumn<CsvColumnMapping, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(
                cd.getValue().getColumnName()));
        nameCol.setPrefWidth(150);

        TableColumn<CsvColumnMapping, String> unitCol = new TableColumn<>("Unit");
        unitCol.setCellValueFactory(cd -> new javafx.beans.property.SimpleStringProperty(
                cd.getValue().getUnitLabel()));
        unitCol.setPrefWidth(80);

        TableColumn<CsvColumnMapping, String> sampleCol = new TableColumn<>("Sample");
        sampleCol.setCellValueFactory(cd -> {
            int idx = cd.getValue().getColumnIndex();
            int dataRow = hasUnitsRow ? 2 : 1;
            if (previewRows.size() > dataRow && idx < previewRows.get(dataRow).length) {
                return new javafx.beans.property.SimpleStringProperty(previewRows.get(dataRow)[idx].trim());
            }
            return new javafx.beans.property.SimpleStringProperty("");
        });
        sampleCol.setPrefWidth(120);

        TableColumn<CsvColumnMapping, ColumnRole> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(cd ->
                new javafx.beans.property.SimpleObjectProperty<>(cd.getValue().getRole()));
        roleCol.setCellFactory(col -> new TableCell<>() {
            private final ChoiceBox<ColumnRole> choiceBox = new ChoiceBox<>(
                    FXCollections.observableArrayList(ColumnRole.values()));

            {
                choiceBox.setOnAction(e -> {
                    CsvColumnMapping item = getTableRow().getItem();
                    if (item != null) {
                        item.setRole(choiceBox.getValue());
                    }
                });
            }

            @Override
            protected void updateItem(ColumnRole item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    choiceBox.setValue(item);
                    setGraphic(choiceBox);
                }
            }
        });
        roleCol.setPrefWidth(120);

        mappingTable.getColumns().addAll(idxCol, nameCol, unitCol, sampleCol, roleCol);
        VBox.setVgrow(mappingTable, Priority.ALWAYS);

        timestampFormatField = new TextField("MM/dd/yyyy hh:mm:ss a");
        HBox tsRow = new HBox(10, new Label("Timestamp Format:"), timestampFormatField);
        tsRow.setAlignment(Pos.CENTER_LEFT);

        box.getChildren().addAll(new Label("Assign roles to each column:"), mappingTable, tsRow);
        return box;
    }

    private ColumnRole autoAssignRole(String columnName, int index) {
        String lower = columnName.toLowerCase().trim();

        // Job Time → TIMESTAMP
        if (lower.equals("job time")) {
            return ColumnRole.TIMESTAMP;
        }

        // Time (elapsed minutes) → IGNORE
        if (lower.equals("time")) {
            return ColumnRole.IGNORE;
        }

        // Known string/identifier columns → IGNORE
        if (lower.contains("name of") || lower.equals("pad") || lower.equals("well name")
                || lower.contains("stage on")) {
            return ColumnRole.IGNORE;
        }

        // Try to detect numeric by checking a sample value
        if (previewRows.size() > 2) {
            int dataRow = hasUnitsRow ? 2 : 1;
            if (index < previewRows.get(dataRow).length) {
                String sample = previewRows.get(dataRow)[index].trim();
                if (!sample.isEmpty()) {
                    try {
                        Double.parseDouble(sample);
                        return ColumnRole.VALUE;
                    } catch (NumberFormatException e) {
                        return ColumnRole.IGNORE;
                    }
                }
            }
        }

        return ColumnRole.IGNORE;
    }

    // ==================== Step 3: Playback Configuration ====================

    private Node buildStep3() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(10));

        modeGroup = new ToggleGroup();
        realtimeRadio = new RadioButton("Real-time (respect original timestamps)");
        realtimeRadio.setToggleGroup(modeGroup);
        fixedRadio = new RadioButton("Fixed Interval");
        fixedRadio.setToggleGroup(modeGroup);
        fixedRadio.setSelected(true);
        fastForwardRadio = new RadioButton("Fast Forward");
        fastForwardRadio.setToggleGroup(modeGroup);

        intervalSpinner = new Spinner<>(100, 60000, 1000, 100);
        intervalSpinner.setEditable(true);
        intervalSpinner.setPrefWidth(120);
        HBox intervalRow = new HBox(10, new Label("Interval (ms):"), intervalSpinner);
        intervalRow.setAlignment(Pos.CENTER_LEFT);

        multiplierSpinner = new Spinner<>(1.0, 100.0, 10.0, 1.0);
        multiplierSpinner.setEditable(true);
        multiplierSpinner.setPrefWidth(120);
        HBox multiplierRow = new HBox(10, new Label("Multiplier:"), multiplierSpinner);
        multiplierRow.setAlignment(Pos.CENTER_LEFT);
        multiplierRow.setVisible(false);
        multiplierRow.setManaged(false);

        modeGroup.selectedToggleProperty().addListener((obs, o, n) -> {
            intervalRow.setVisible(fixedRadio.isSelected());
            intervalRow.setManaged(fixedRadio.isSelected());
            multiplierRow.setVisible(fastForwardRadio.isSelected());
            multiplierRow.setManaged(fastForwardRadio.isSelected());
        });

        loopCheck = new CheckBox("Loop (restart after reaching end of file)");

        int maxRows = 0;
        try {
            if (selectedFile != null) {
                CsvParser tempParser = new CsvParser(selectedFile, detectedDelimiter, hasUnitsRow ? 2 : 1);
                maxRows = tempParser.getRowCount();
            }
        } catch (IOException e) {
            LOG.warn("Failed to count rows", e);
        }

        rowOffsetSpinner = new Spinner<>(0, Math.max(0, maxRows - 1), 0);
        rowOffsetSpinner.setEditable(true);
        rowOffsetSpinner.setPrefWidth(120);
        HBox offsetRow = new HBox(10, new Label("Start from row:"), rowOffsetSpinner);
        offsetRow.setAlignment(Pos.CENTER_LEFT);

        box.getChildren().addAll(
                new Label("Playback Mode:"),
                realtimeRadio, fixedRadio, intervalRow,
                fastForwardRadio, multiplierRow,
                new Separator(),
                loopCheck, offsetRow);
        return box;
    }

    // ==================== Step 4: Payload Preview ====================

    private Node buildStep4() {
        VBox box = new VBox(10);
        box.setPadding(new Insets(10));

        previewTextArea = new TextArea();
        previewTextArea.setEditable(false);
        previewTextArea.setStyle("-fx-font-family: 'Consolas', monospace;");
        VBox.setVgrow(previewTextArea, Priority.ALWAYS);

        // Generate preview payload
        try {
            CsvPlaybackConfig tempConfig = buildResult();
            CsvParser parser = new CsvParser(selectedFile, detectedDelimiter, hasUnitsRow ? 2 : 1);
            List<String[]> dataRows = parser.readAll();
            String[] hdrs = parser.getHeaders();

            if (!dataRows.isEmpty()) {
                CsvPlaybackEngine engine = new CsvPlaybackEngine(tempConfig, dataRows,
                        columnMappings, Arrays.asList(hdrs));
                String payload = engine.nextPayload();
                if (payload != null) {
                    previewTextArea.setText(JsonPayloadBuilder.prettyPrint(payload));
                } else {
                    previewTextArea.setText("No data available for preview.");
                }
            }
        } catch (Exception e) {
            previewTextArea.setText("Error generating preview: " + e.getMessage());
        }

        CheckBox prettyCheck = new CheckBox("Pretty Print");
        prettyCheck.setSelected(true);

        box.getChildren().addAll(new Label("Sample JSON Payload:"), previewTextArea, prettyCheck);
        return box;
    }

    // ==================== Build Result ====================

    private CsvPlaybackConfig buildResult() {
        CsvPlaybackConfig config = new CsvPlaybackConfig();
        config.setCsvFile(selectedFile);
        config.setDelimiter(detectedDelimiter);
        config.setHasUnitsRow(hasUnitsRow);
        config.setDataStartRow(hasUnitsRow ? 2 : 1);
        config.setColumnMappings(new ArrayList<>(columnMappings));

        if (modeGroup != null) {
            if (realtimeRadio.isSelected()) {
                config.setPlaybackMode(PlaybackMode.REALTIME);
            } else if (fastForwardRadio.isSelected()) {
                config.setPlaybackMode(PlaybackMode.FAST_FORWARD);
                config.setFastForwardMultiplier(multiplierSpinner.getValue());
            } else {
                config.setPlaybackMode(PlaybackMode.FIXED_INTERVAL);
            }
        }

        if (intervalSpinner != null) {
            config.setFixedIntervalMs(intervalSpinner.getValue());
        }
        if (loopCheck != null) {
            config.setLoop(loopCheck.isSelected());
        }
        if (rowOffsetSpinner != null) {
            config.setRowOffset(rowOffsetSpinner.getValue());
        }

        return config;
    }
}
