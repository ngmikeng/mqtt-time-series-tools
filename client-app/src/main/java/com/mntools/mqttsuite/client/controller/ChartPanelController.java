package com.mntools.mqttsuite.client.controller;

import com.mntools.mqttsuite.client.service.JsonPayloadParser;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.PrintWriter;
import java.net.URL;
import java.util.*;

/**
 * Controller for a single chart panel that visualizes time-series data from one MQTT topic.
 */
public class ChartPanelController implements Initializable {

    private static final Logger LOG = LoggerFactory.getLogger(ChartPanelController.class);

    @FXML private VBox rootPane;
    @FXML private Label topicLabel;
    @FXML private Button pauseButton;
    @FXML private Button exportButton;
    @FXML private Spinner<Integer> windowSpinner;
    @FXML private LineChart<Number, Number> chart;
    @FXML private NumberAxis xAxis;
    @FXML private NumberAxis yAxis;
    @FXML private FlowPane legendPane;

    private String topic;
    private final JsonPayloadParser parser = new JsonPayloadParser();

    private final Map<String, XYChart.Series<Number, Number>> seriesMap = new LinkedHashMap<>();
    private final Map<String, Label> legendValueLabels = new LinkedHashMap<>();
    private final Map<String, List<XYChart.Data<Number, Number>>> bufferMap = new LinkedHashMap<>();

    private int rollingWindowSize = 100;
    private long startTimeMs = -1;
    private volatile boolean paused = false;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Configure axes
        xAxis.setAutoRanging(false);
        xAxis.setLabel("Time (s)");
        xAxis.setLowerBound(0);
        xAxis.setUpperBound(100);
        xAxis.setTickUnit(10);

        yAxis.setAutoRanging(true);
        yAxis.setLabel("Value");
        yAxis.setForceZeroInRange(false);

        chart.setAnimated(false);
        chart.setCreateSymbols(false);
        chart.setLegendVisible(false); // We use our own custom legend

        // Window size spinner
        if (windowSpinner != null) {
            windowSpinner.setValueFactory(
                    new SpinnerValueFactory.IntegerSpinnerValueFactory(10, 10000, 100, 50));
            windowSpinner.valueProperty().addListener((obs, oldVal, newVal) -> {
                rollingWindowSize = newVal;
            });
        }
    }

    public void setTopic(String topic) {
        this.topic = topic;
        if (topicLabel != null) {
            topicLabel.setText("Topic: " + topic);
        }
        if (rootPane != null) {
            rootPane.setUserData(topic);
        }
    }

    /**
     * Called when a message arrives for this topic.
     */
    public void onMessage(String payload) {
        if (paused) return;

        Map<String, Double> fields = parser.parseNumericFields(payload);
        if (fields.isEmpty()) return;

        Platform.runLater(() -> {
            if (startTimeMs < 0) {
                startTimeMs = System.currentTimeMillis();
                initializeSeries(fields.keySet());
            }

            double xValue = (System.currentTimeMillis() - startTimeMs) / 1000.0;

            for (Map.Entry<String, Double> entry : fields.entrySet()) {
                String fieldName = entry.getKey();
                double value = entry.getValue();

                // Skip metadata fields
                if (fieldName.startsWith("_")) continue;

                XYChart.Series<Number, Number> series = seriesMap.get(fieldName);
                if (series == null) {
                    // Dynamically add new series if field appears later
                    series = new XYChart.Series<>();
                    series.setName(fieldName);
                    chart.getData().add(series);
                    seriesMap.put(fieldName, series);
                    bufferMap.put(fieldName, new ArrayList<>());
                    addLegendEntry(fieldName);
                }

                XYChart.Data<Number, Number> dataPoint = new XYChart.Data<>(xValue, value);
                series.getData().add(dataPoint);
                bufferMap.get(fieldName).add(dataPoint);

                // Rolling window
                if (series.getData().size() > rollingWindowSize) {
                    series.getData().remove(0);
                }

                // Update legend
                Label legendLabel = legendValueLabels.get(fieldName);
                if (legendLabel != null) {
                    legendLabel.setText(String.format("%.2f", value));
                }
            }

            // Update X axis bounds
            double windowSeconds = rollingWindowSize * 0.5; // Estimated
            if (xValue > windowSeconds) {
                xAxis.setLowerBound(xValue - windowSeconds);
            } else {
                xAxis.setLowerBound(0);
            }
            xAxis.setUpperBound(xValue + 1);
            xAxis.setTickUnit(Math.max(1, (xAxis.getUpperBound() - xAxis.getLowerBound()) / 10));
        });
    }

    private void initializeSeries(Set<String> fieldNames) {
        for (String name : fieldNames) {
            if (name.startsWith("_")) continue; // Skip metadata
            XYChart.Series<Number, Number> series = new XYChart.Series<>();
            series.setName(name);
            chart.getData().add(series);
            seriesMap.put(name, series);
            bufferMap.put(name, new ArrayList<>());
            addLegendEntry(name);
        }
    }

    private void addLegendEntry(String fieldName) {
        if (legendPane == null) return;

        Label nameLabel = new Label(fieldName + " = ");
        nameLabel.getStyleClass().add("text-secondary");

        Label valueLabel = new Label("--");
        valueLabel.getStyleClass().add("legend-value");
        legendValueLabels.put(fieldName, valueLabel);

        legendPane.getChildren().addAll(nameLabel, valueLabel);
    }

    @FXML
    private void handlePause() {
        paused = !paused;
        pauseButton.setText(paused ? "Resume" : "Pause");
    }

    @FXML
    private void handleExport() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Export Chart Data");
        fc.setInitialFileName(topic.replace("/", "_") + "_data.csv");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));

        File file = fc.showSaveDialog(chart.getScene().getWindow());
        if (file == null) return;

        try (PrintWriter pw = new PrintWriter(file)) {
            // Header
            List<String> fieldNames = new ArrayList<>(seriesMap.keySet());
            pw.print("timestamp_sec");
            for (String name : fieldNames) {
                pw.print("," + name);
            }
            pw.println();

            // Data rows — align by index
            int maxLen = seriesMap.values().stream()
                    .mapToInt(s -> s.getData().size())
                    .max()
                    .orElse(0);

            for (int i = 0; i < maxLen; i++) {
                StringBuilder sb = new StringBuilder();
                boolean first = true;
                for (String name : fieldNames) {
                    XYChart.Series<Number, Number> series = seriesMap.get(name);
                    if (first) {
                        // Timestamp from first series
                        if (i < series.getData().size()) {
                            sb.append(series.getData().get(i).getXValue());
                        }
                        first = false;
                    }
                    sb.append(",");
                    if (i < series.getData().size()) {
                        sb.append(series.getData().get(i).getYValue());
                    }
                }
                pw.println(sb);
            }

            LOG.info("Exported {} rows to '{}'", maxLen, file.getName());
        } catch (Exception e) {
            LOG.error("Failed to export: {}", e.getMessage());
        }
    }
}
