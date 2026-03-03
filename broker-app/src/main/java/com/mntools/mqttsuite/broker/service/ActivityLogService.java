package com.mntools.mqttsuite.broker.service;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.LinkedBlockingDeque;

/**
 * Thread-safe bounded event log for broker activity. Singleton.
 */
public class ActivityLogService {

    private static final ActivityLogService INSTANCE = new ActivityLogService();
    private static final int MAX_ENTRIES = 2000;
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final LinkedBlockingDeque<String> buffer = new LinkedBlockingDeque<>(MAX_ENTRIES);
    private final ObservableList<String> observableLog = FXCollections.observableArrayList();

    private ActivityLogService() {}

    public static ActivityLogService getInstance() {
        return INSTANCE;
    }

    /**
     * Append a timestamped log message. Thread-safe.
     */
    public void log(String message) {
        String entry = "[" + LocalTime.now().format(TIME_FMT) + "] " + message;

        // Evict oldest if full
        while (!buffer.offerLast(entry)) {
            buffer.pollFirst();
        }

        Platform.runLater(() -> {
            observableLog.add(entry);
            while (observableLog.size() > MAX_ENTRIES) {
                observableLog.remove(0);
            }
        });
    }

    /**
     * Get the observable log list for binding to a ListView.
     */
    public ObservableList<String> getObservableLog() {
        return observableLog;
    }

    /**
     * Clear all log entries.
     */
    public void clear() {
        buffer.clear();
        Platform.runLater(observableLog::clear);
    }

    /**
     * Shutdown — no-op, but available for lifecycle management.
     */
    public void shutdown() {
        // Nothing to clean up
    }
}
