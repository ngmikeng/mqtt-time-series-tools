package com.mntools.mqttsuite.broker.service;

import io.moquette.broker.Server;
import io.moquette.broker.config.MemoryConfig;
import javafx.application.Platform;
import javafx.beans.property.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Properties;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * Wraps Moquette MQTT broker lifecycle. Singleton.
 */
public class BrokerService {

    private static final Logger LOG = LoggerFactory.getLogger(BrokerService.class);
    private static final BrokerService INSTANCE = new BrokerService();

    private Server mqttBroker;
    private final BooleanProperty running = new SimpleBooleanProperty(false);
    private final IntegerProperty port = new SimpleIntegerProperty(1883);
    private final IntegerProperty connectedClients = new SimpleIntegerProperty(0);
    private final LongProperty uptimeSeconds = new SimpleLongProperty(0);

    private ScheduledExecutorService statusScheduler;
    private ScheduledFuture<?> statusTask;
    private long startTimeMs;

    private BrokerService() {}

    public static BrokerService getInstance() {
        return INSTANCE;
    }

    /**
     * Start the embedded MQTT broker on the given port.
     */
    public void start(int brokerPort) throws IOException {
        if (running.get()) {
            LOG.warn("Broker already running");
            return;
        }

        Properties props = new Properties();
        props.setProperty("host", "0.0.0.0");
        props.setProperty("port", String.valueOf(brokerPort));
        props.setProperty("allow_anonymous", "true");
        props.setProperty("allow_zero_byte_client_id", "true");

        MemoryConfig config = new MemoryConfig(props);

        mqttBroker = new Server();
        mqttBroker.startServer(config);

        startTimeMs = System.currentTimeMillis();

        Platform.runLater(() -> {
            port.set(brokerPort);
            running.set(true);
            uptimeSeconds.set(0);
            connectedClients.set(0);
        });

        // Start status refresh scheduler
        statusScheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "broker-status-scheduler");
            t.setDaemon(true);
            return t;
        });

        statusTask = statusScheduler.scheduleAtFixedRate(this::refreshStatus, 1, 2, TimeUnit.SECONDS);

        LOG.info("MQTT Broker started on port {}", brokerPort);
        ActivityLogService.getInstance().log("Broker started on port " + brokerPort);
    }

    /**
     * Stop the embedded MQTT broker.
     */
    public void stop() {
        if (!running.get() && mqttBroker == null) {
            return;
        }

        if (statusTask != null) {
            statusTask.cancel(false);
            statusTask = null;
        }
        if (statusScheduler != null) {
            statusScheduler.shutdown();
            statusScheduler = null;
        }

        if (mqttBroker != null) {
            mqttBroker.stopServer();
            mqttBroker = null;
        }

        Platform.runLater(() -> {
            running.set(false);
            connectedClients.set(0);
            uptimeSeconds.set(0);
        });

        LOG.info("MQTT Broker stopped");
        ActivityLogService.getInstance().log("Broker stopped");
    }

    private void refreshStatus() {
        try {
            long uptime = (System.currentTimeMillis() - startTimeMs) / 1000;
            int clients = getConnectedClientCount();
            Platform.runLater(() -> {
                uptimeSeconds.set(uptime);
                connectedClients.set(clients);
            });
        } catch (Exception e) {
            LOG.debug("Error refreshing broker status", e);
        }
    }

    private int getConnectedClientCount() {
        if (mqttBroker == null) return 0;
        try {
            return mqttBroker.listConnectedClients().size();
        } catch (Exception e) {
            return 0;
        }
    }

    // --- Properties ---

    public BooleanProperty runningProperty() { return running; }
    public boolean isRunning() { return running.get(); }

    public IntegerProperty portProperty() { return port; }

    public IntegerProperty connectedClientsProperty() { return connectedClients; }

    public LongProperty uptimeSecondsProperty() { return uptimeSeconds; }
}
