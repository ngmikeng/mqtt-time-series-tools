package com.mntools.mqttsuite.client.controller;

import com.mntools.mqttsuite.client.model.RawMessage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller for the raw message log panel.
 */
public class RawMessageLogController implements Initializable {

    private static final int MAX_MESSAGES = 500;

    @FXML private TableView<RawMessage> messageTable;
    @FXML private TableColumn<RawMessage, String> timeColumn;
    @FXML private TableColumn<RawMessage, String> topicColumn;
    @FXML private TableColumn<RawMessage, String> payloadColumn;
    @FXML private TextArea payloadDetail;

    private final ObservableList<RawMessage> messages = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        messageTable.setItems(messages);

        timeColumn.setCellValueFactory(cd ->
                new javafx.beans.property.SimpleStringProperty(cd.getValue().receivedAt()));
        topicColumn.setCellValueFactory(cd ->
                new javafx.beans.property.SimpleStringProperty(cd.getValue().topic()));
        payloadColumn.setCellValueFactory(cd -> {
            String payload = cd.getValue().payload();
            String snippet = payload.length() > 120 ? payload.substring(0, 120) + "..." : payload;
            return new javafx.beans.property.SimpleStringProperty(snippet);
        });

        // Show full payload on selection
        messageTable.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null) {
                payloadDetail.setText(selected.payload());
            } else {
                payloadDetail.clear();
            }
        });
    }

    /**
     * Add a new message to the log.
     */
    public void addMessage(RawMessage message) {
        if (messages.size() >= MAX_MESSAGES) {
            messages.remove(0);
        }
        messages.add(message);
    }

    @FXML
    private void handleClear() {
        messages.clear();
        payloadDetail.clear();
    }
}
