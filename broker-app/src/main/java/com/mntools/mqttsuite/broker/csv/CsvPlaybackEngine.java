package com.mntools.mqttsuite.broker.csv;

import com.mntools.mqttsuite.shared.enums.ColumnRole;
import com.mntools.mqttsuite.shared.model.CsvColumnMapping;
import com.mntools.mqttsuite.shared.model.CsvPlaybackConfig;
import com.mntools.mqttsuite.shared.util.JsonPayloadBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Engine that sequences through parsed CSV data rows and produces JSON payloads.
 */
public class CsvPlaybackEngine {

    private static final Logger LOG = LoggerFactory.getLogger(CsvPlaybackEngine.class);

    private final CsvPlaybackConfig config;
    private final List<String[]> rows;
    private final List<CsvColumnMapping> mappings;
    private final List<String> headers;
    private final AtomicInteger rowCursor;

    private int timestampColumnIndex = -1;
    private DateTimeFormatter timestampFormatter;
    private final List<Integer> valueColumnIndices = new ArrayList<>();
    private final List<String> valueColumnNames = new ArrayList<>();

    public CsvPlaybackEngine(CsvPlaybackConfig config, List<String[]> rows,
                             List<CsvColumnMapping> mappings, List<String> headers) {
        this.config = config;
        this.rows = rows;
        this.mappings = mappings;
        this.headers = headers;
        this.rowCursor = new AtomicInteger(config.getRowOffset());

        // Pre-compute column indices
        for (CsvColumnMapping mapping : mappings) {
            if (mapping.getRole() == ColumnRole.TIMESTAMP) {
                timestampColumnIndex = mapping.getColumnIndex();
                if (mapping.getTimestampFormat() != null && !mapping.getTimestampFormat().isEmpty()) {
                    timestampFormatter = DateTimeFormatter.ofPattern(mapping.getTimestampFormat(), Locale.US);
                }
            } else if (mapping.getRole() == ColumnRole.VALUE) {
                valueColumnIndices.add(mapping.getColumnIndex());
                valueColumnNames.add(mapping.getColumnName());
            }
        }
    }

    /**
     * Returns JSON payload for the next row, or null if end-of-file with loop=false.
     */
    public String nextPayload() {
        int currentRow = rowCursor.getAndIncrement();

        if (currentRow >= rows.size()) {
            if (config.isLoop()) {
                rowCursor.set(config.getRowOffset() + 1);
                currentRow = config.getRowOffset();
            } else {
                return null;
            }
        }

        String[] row = rows.get(currentRow);
        return buildPayload(row);
    }

    private String buildPayload(String[] row) {
        Map<String, Object> fields = new LinkedHashMap<>();

        // Extract value columns
        for (int i = 0; i < valueColumnIndices.size(); i++) {
            int colIdx = valueColumnIndices.get(i);
            String name = valueColumnNames.get(i);

            if (colIdx < row.length) {
                String cell = row[colIdx].trim();
                if (!cell.isEmpty()) {
                    try {
                        double val = Double.parseDouble(cell);
                        fields.put(name, val);
                    } catch (NumberFormatException e) {
                        fields.put(name, cell);
                    }
                }
            }
        }

        // Extract timestamp
        Instant timestamp = Instant.now();
        if (timestampColumnIndex >= 0 && timestampColumnIndex < row.length) {
            String tsStr = row[timestampColumnIndex].trim();
            if (!tsStr.isEmpty() && timestampFormatter != null) {
                try {
                    LocalDateTime ldt = LocalDateTime.parse(tsStr, timestampFormatter);
                    timestamp = ldt.toInstant(ZoneOffset.UTC);
                } catch (Exception e) {
                    LOG.debug("Failed to parse timestamp '{}': {}", tsStr, e.getMessage());
                }
            }
        }

        return JsonPayloadBuilder.build(fields, timestamp);
    }

    /**
     * Build a payload for a specific row index (for preview).
     */
    public String buildPayloadForRow(int rowIndex) {
        if (rowIndex < 0 || rowIndex >= rows.size()) return null;
        return buildPayload(rows.get(rowIndex));
    }

    public void reset() {
        rowCursor.set(config.getRowOffset());
    }

    public int getCurrentRow() {
        return rowCursor.get();
    }

    public int getTotalRows() {
        return rows.size();
    }
}
