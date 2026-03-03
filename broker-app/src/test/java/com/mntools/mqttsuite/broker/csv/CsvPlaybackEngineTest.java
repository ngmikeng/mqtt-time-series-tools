package com.mntools.mqttsuite.broker.csv;

import com.mntools.mqttsuite.shared.enums.ColumnRole;
import com.mntools.mqttsuite.shared.enums.PlaybackMode;
import com.mntools.mqttsuite.shared.model.CsvColumnMapping;
import com.mntools.mqttsuite.shared.model.CsvPlaybackConfig;
import org.junit.jupiter.api.*;

import java.io.File;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CsvPlaybackEngineTest {

    private CsvPlaybackConfig buildConfig(boolean loop, int rowOffset) {
        CsvPlaybackConfig config = new CsvPlaybackConfig();
        config.setCsvFile(new File("test.csv"));
        config.setPlaybackMode(PlaybackMode.FIXED_INTERVAL);
        config.setFixedIntervalMs(1000);
        config.setLoop(loop);
        config.setRowOffset(rowOffset);
        return config;
    }

    private List<CsvColumnMapping> buildMappings() {
        return List.of(
                new CsvColumnMapping(0, "Timestamp", "", ColumnRole.TIMESTAMP) {{
                    setTimestampFormat("MM/dd/yyyy hh:mm:ss a");
                }},
                new CsvColumnMapping(1, "Pressure", "(psi)", ColumnRole.VALUE),
                new CsvColumnMapping(2, "Rate", "(bpm)", ColumnRole.VALUE),
                new CsvColumnMapping(3, "Notes", "", ColumnRole.IGNORE)
        );
    }

    private List<String[]> buildRows() {
        return List.of(
                new String[]{"01/15/2024 02:30:00 PM", "3000.5", "50.2", "normal"},
                new String[]{"01/15/2024 02:31:00 PM", "3100.0", "52.1", "normal"},
                new String[]{"01/15/2024 02:32:00 PM", "3200.7", "53.5", "high"}
        );
    }

    @Test
    void testNextPayloadReturnsJson() {
        CsvPlaybackConfig config = buildConfig(false, 0);
        CsvPlaybackEngine engine = new CsvPlaybackEngine(config, buildRows(),
                buildMappings(), List.of("Timestamp", "Pressure", "Rate", "Notes"));

        String payload = engine.nextPayload();
        assertNotNull(payload);
        assertTrue(payload.contains("Pressure"));
        assertTrue(payload.contains("3000.5"));
        assertTrue(payload.contains("Rate"));
        assertTrue(payload.contains("50.2"));
        // Notes column should NOT be included (IGNORE role)
        assertFalse(payload.contains("Notes"));
    }

    @Test
    void testSequentialPayloads() {
        CsvPlaybackConfig config = buildConfig(false, 0);
        CsvPlaybackEngine engine = new CsvPlaybackEngine(config, buildRows(),
                buildMappings(), List.of("Timestamp", "Pressure", "Rate", "Notes"));

        String p1 = engine.nextPayload();
        String p2 = engine.nextPayload();
        String p3 = engine.nextPayload();
        String p4 = engine.nextPayload(); // past end

        assertNotNull(p1);
        assertNotNull(p2);
        assertNotNull(p3);
        assertNull(p4); // no loop
    }

    @Test
    void testLoopRestartsFromOffset() {
        CsvPlaybackConfig config = buildConfig(true, 0);
        CsvPlaybackEngine engine = new CsvPlaybackEngine(config, buildRows(),
                buildMappings(), List.of("Timestamp", "Pressure", "Rate", "Notes"));

        // Exhaust all 3 rows
        engine.nextPayload();
        engine.nextPayload();
        engine.nextPayload();

        // Should loop
        String looped = engine.nextPayload();
        assertNotNull(looped);
    }

    @Test
    void testRowOffset() {
        CsvPlaybackConfig config = buildConfig(false, 1);
        CsvPlaybackEngine engine = new CsvPlaybackEngine(config, buildRows(),
                buildMappings(), List.of("Timestamp", "Pressure", "Rate", "Notes"));

        // Should start from row index 1
        String payload = engine.nextPayload();
        assertNotNull(payload);
        assertTrue(payload.contains("3100.0")); // row index 1 pressure
    }

    @Test
    void testBuildPayloadForRow() {
        CsvPlaybackConfig config = buildConfig(false, 0);
        CsvPlaybackEngine engine = new CsvPlaybackEngine(config, buildRows(),
                buildMappings(), List.of("Timestamp", "Pressure", "Rate", "Notes"));

        String payload = engine.buildPayloadForRow(2);
        assertNotNull(payload);
        assertTrue(payload.contains("3200.7"));
    }

    @Test
    void testReset() {
        CsvPlaybackConfig config = buildConfig(false, 0);
        CsvPlaybackEngine engine = new CsvPlaybackEngine(config, buildRows(),
                buildMappings(), List.of("Timestamp", "Pressure", "Rate", "Notes"));

        engine.nextPayload();
        engine.nextPayload();
        assertEquals(2, engine.getCurrentRow());

        engine.reset();
        assertEquals(0, engine.getCurrentRow());
    }

    @Test
    void testEmptyRows() {
        CsvPlaybackConfig config = buildConfig(false, 0);
        CsvPlaybackEngine engine = new CsvPlaybackEngine(config, List.of(),
                buildMappings(), List.of("Timestamp", "Pressure", "Rate", "Notes"));

        assertNull(engine.nextPayload());
        assertEquals(0, engine.getTotalRows());
    }
}
