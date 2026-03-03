package com.mntools.mqttsuite.broker.controller;

import com.mntools.mqttsuite.broker.service.ActivityLogService;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;

/**
 * Controller for the activity log panel.
 */
public class ActivityLogController {

    @FXML private ListView<String> logListView;
    @FXML private TextField filterField;
    @FXML private ToggleButton pauseScrollButton;

    private FilteredList<String> filteredLog;

    @FXML
    public void initialize() {
        ActivityLogService logService = ActivityLogService.getInstance();

        filteredLog = new FilteredList<>(logService.getObservableLog(), s -> true);
        logListView.setItems(filteredLog);

        // Filter binding
        filterField.textProperty().addListener((obs, oldVal, newVal) -> {
            filteredLog.setPredicate(entry -> {
                if (newVal == null || newVal.isEmpty()) return true;
                return entry.toLowerCase().contains(newVal.toLowerCase());
            });
        });

        // Auto-scroll on new entries
        logService.getObservableLog().addListener(
                (javafx.collections.ListChangeListener.Change<? extends String> c) -> {
                    if (!pauseScrollButton.isSelected() && !filteredLog.isEmpty()) {
                        logListView.scrollTo(filteredLog.size() - 1);
                    }
                });
    }

    @FXML
    private void handleClear() {
        ActivityLogService.getInstance().clear();
    }
}
