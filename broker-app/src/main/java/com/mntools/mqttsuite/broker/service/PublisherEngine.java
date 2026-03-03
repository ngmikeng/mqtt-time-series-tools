package com.mntools.mqttsuite.broker.service;

import com.mntools.mqttsuite.broker.csv.CsvParser;
import com.mntools.mqttsuite.broker.csv.CsvPlaybackEngine;
import com.mntools.mqttsuite.broker.simulator.DataGenerator;
import com.mntools.mqttsuite.broker.simulator.GeneratorFactory;
import com.mntools.mqttsuite.shared.model.*;
import com.mntools.mqttsuite.shared.util.JsonPayloadBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Manages per-topic scheduled publishing tasks. Singleton.
 */
public class PublisherEngine {

    private static final Logger LOG = LoggerFactory.getLogger(PublisherEngine.class);
    private static final PublisherEngine INSTANCE = new PublisherEngine();

    private final Map<String, ScheduledFuture<?>> activeTasks = new ConcurrentHashMap<>();
    private final Map<String, CsvPlaybackEngine> csvEngines = new ConcurrentHashMap<>();
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(4, r -> {
        Thread t = new Thread(r, "publisher-engine");
        t.setDaemon(true);
        return t;
    });

    private MqttPublisherClient publisherClient;

    private PublisherEngine() {}

    public static PublisherEngine getInstance() {
        return INSTANCE;
    }

    private void ensurePublisherConnected() throws Exception {
        if (publisherClient == null || !publisherClient.isConnected()) {
            publisherClient = new MqttPublisherClient();
            int port = BrokerService.getInstance().portProperty().get();
            publisherClient.connect(port);
        }
    }

    /**
     * Start simulator-based publishing for the given topic.
     */
    public void startSimulator(TopicConfig config, SimulatorProfile profile) throws Exception {
        String topic = config.getTopicName();
        stopPublishing(topic);
        ensurePublisherConnected();

        // Build generators for each field
        Map<String, DataGenerator> generators = new LinkedHashMap<>();
        for (SimulatorFieldConfig fieldConfig : profile.getFields()) {
            generators.put(fieldConfig.getFieldName(), GeneratorFactory.create(fieldConfig));
        }

        AtomicLong tickCounter = new AtomicLong(0);
        AtomicLong seqCounter = new AtomicLong(0);

        ScheduledFuture<?> task = scheduler.scheduleAtFixedRate(() -> {
            try {
                long tick = tickCounter.getAndIncrement();
                Instant now = Instant.now();

                Map<String, Object> fields = new LinkedHashMap<>();
                for (Map.Entry<String, DataGenerator> entry : generators.entrySet()) {
                    fields.put(entry.getKey(), entry.getValue().generate(tick, now));
                }

                String payload;
                if (profile.isInjectTimestamp()) {
                    payload = JsonPayloadBuilder.build(fields, now, seqCounter.getAndIncrement());
                } else {
                    payload = JsonPayloadBuilder.build(fields, null, seqCounter.getAndIncrement());
                }

                publisherClient.publish(topic, payload, config.getQos(), config.isRetained());

                if (tick % 10 == 0) { // Log every 10th message to avoid flooding
                    ActivityLogService.getInstance().log("Published to " + topic + " (seq " + (seqCounter.get() - 1) + ")");
                }
            } catch (Exception e) {
                LOG.error("Error publishing to {}", topic, e);
                ActivityLogService.getInstance().log("ERROR publishing to " + topic + ": " + e.getMessage());
            }
        }, 0, profile.getPublishIntervalMs(), TimeUnit.MILLISECONDS);

        activeTasks.put(topic, task);
        ActivityLogService.getInstance().log("Started simulator publishing to " + topic
                + " every " + profile.getPublishIntervalMs() + "ms");
    }

    /**
     * Start CSV playback-based publishing for the given topic.
     */
    public void startCsvPlayback(TopicConfig config, CsvPlaybackConfig csvConfig) throws Exception {
        String topic = config.getTopicName();
        stopPublishing(topic);
        ensurePublisherConnected();

        // Parse CSV
        CsvParser parser = new CsvParser(csvConfig.getCsvFile(), csvConfig.getDelimiter(), csvConfig.getDataStartRow());
        List<String[]> rows = parser.readAll();
        String[] headers = parser.getHeaders();

        CsvPlaybackEngine engine = new CsvPlaybackEngine(csvConfig, rows, csvConfig.getColumnMappings(),
                Arrays.asList(headers));
        csvEngines.put(topic, engine);

        long intervalMs = csvConfig.getFixedIntervalMs();
        AtomicLong seqCounter = new AtomicLong(0);

        ScheduledFuture<?> task = scheduler.scheduleAtFixedRate(() -> {
            try {
                String payload = engine.nextPayload();
                if (payload == null) {
                    // End of file, no loop
                    stopPublishing(topic);
                    ActivityLogService.getInstance().log("CSV playback completed for " + topic);
                    return;
                }

                publisherClient.publish(topic, payload, config.getQos(), config.isRetained());

                long seq = seqCounter.getAndIncrement();
                if (seq % 10 == 0) {
                    ActivityLogService.getInstance().log("CSV published to " + topic
                            + " (row " + engine.getCurrentRow() + "/" + engine.getTotalRows() + ")");
                }
            } catch (Exception e) {
                LOG.error("Error in CSV playback for {}", topic, e);
                ActivityLogService.getInstance().log("ERROR in CSV playback for " + topic + ": " + e.getMessage());
            }
        }, 0, intervalMs, TimeUnit.MILLISECONDS);

        activeTasks.put(topic, task);
        ActivityLogService.getInstance().log("Started CSV playback to " + topic
                + " (" + rows.size() + " rows, " + intervalMs + "ms interval)");
    }

    /**
     * Stop publishing on a specific topic.
     */
    public void stopPublishing(String topicName) {
        ScheduledFuture<?> task = activeTasks.remove(topicName);
        if (task != null) {
            task.cancel(false);
        }
        csvEngines.remove(topicName);
    }

    /**
     * Stop all active publishers and disconnect the client.
     */
    public void stopAll() {
        for (String topic : new ArrayList<>(activeTasks.keySet())) {
            stopPublishing(topic);
        }
        if (publisherClient != null) {
            publisherClient.disconnect();
            publisherClient = null;
        }
    }

    public boolean isPublishing(String topicName) {
        return activeTasks.containsKey(topicName);
    }
}
