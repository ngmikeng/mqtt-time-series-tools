package com.mntools.mqttsuite.broker.csv;

import com.opencsv.CSVParserBuilder;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Parses CSV files using OpenCSV, supporting configurable delimiter
 * and data start row (to skip header/units rows).
 */
public class CsvParser {

    private static final Logger LOG = LoggerFactory.getLogger(CsvParser.class);

    private final File file;
    private final char delimiter;
    private final int dataStartRow; // 0-indexed row where data begins

    private String[] headers;
    private String[] unitsRow;

    public CsvParser(File file, char delimiter, int dataStartRow) {
        this.file = file;
        this.delimiter = delimiter;
        this.dataStartRow = dataStartRow;
    }

    /**
     * Read all data rows (after header + optional units row).
     */
    public List<String[]> readAll() throws IOException {
        List<String[]> dataRows = new ArrayList<>();

        try (CSVReader reader = createReader()) {
            List<String[]> allRows = reader.readAll();

            // Row 0 = headers
            if (!allRows.isEmpty()) {
                headers = allRows.get(0);
            }

            // Row 1 = units row if dataStartRow >= 2
            if (allRows.size() > 1 && dataStartRow >= 2) {
                unitsRow = allRows.get(1);
            }

            // Data rows
            for (int i = dataStartRow; i < allRows.size(); i++) {
                dataRows.add(allRows.get(i));
            }
        } catch (Exception e) {
            throw new IOException("Failed to parse CSV file: " + file.getName(), e);
        }

        LOG.info("Parsed CSV: {} headers, {} data rows from '{}'",
                headers != null ? headers.length : 0, dataRows.size(), file.getName());
        return dataRows;
    }

    /**
     * Read and return the first N rows (including header and units) for preview.
     */
    public List<String[]> readPreview(int maxRows) throws IOException {
        List<String[]> preview = new ArrayList<>();

        try (CSVReader reader = createReader()) {
            String[] row;
            int count = 0;
            while ((row = reader.readNext()) != null && count < maxRows) {
                preview.add(row);
                count++;
            }
        } catch (Exception e) {
            throw new IOException("Failed to read CSV preview", e);
        }

        if (!preview.isEmpty()) {
            headers = preview.get(0);
        }
        if (preview.size() > 1 && dataStartRow >= 2) {
            unitsRow = preview.get(1);
        }

        return preview;
    }

    /**
     * Get the headers (row 0). Must call readAll() or readPreview() first.
     */
    public String[] getHeaders() {
        return headers;
    }

    /**
     * Get the units row (row 1) if present. Returns null if no units row.
     */
    public String[] getUnitsRow() {
        return unitsRow;
    }

    /**
     * Count total data rows (excluding header and units row).
     */
    public int getRowCount() throws IOException {
        int count = 0;
        try (CSVReader reader = createReader()) {
            List<String[]> all = reader.readAll();
            count = Math.max(0, all.size() - dataStartRow);
        } catch (Exception e) {
            throw new IOException("Failed to count CSV rows", e);
        }
        return count;
    }

    private CSVReader createReader() throws IOException {
        return new CSVReaderBuilder(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))
                .withCSVParser(new CSVParserBuilder()
                        .withSeparator(delimiter)
                        .build())
                .build();
    }

    /**
     * Auto-detect the most likely delimiter by scanning the first few lines.
     */
    public static char detectDelimiter(File file) throws IOException {
        char[] candidates = {',', ';', '\t'};
        int[] scores = new int[candidates.length];

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            for (int lineNum = 0; lineNum < 5; lineNum++) {
                String line = br.readLine();
                if (line == null) break;
                for (int i = 0; i < candidates.length; i++) {
                    for (char c : line.toCharArray()) {
                        if (c == candidates[i]) scores[i]++;
                    }
                }
            }
        }

        int maxIdx = 0;
        for (int i = 1; i < scores.length; i++) {
            if (scores[i] > scores[maxIdx]) maxIdx = i;
        }

        return candidates[maxIdx];
    }

    /**
     * Detect whether row 2 (index 1) looks like a units row.
     * Heuristic: if most cells contain parentheses or known unit patterns, it's a units row.
     */
    public static boolean detectUnitsRow(String[] row) {
        if (row == null || row.length == 0) return false;

        int unitLikeCount = 0;
        int emptyCount = 0;
        for (String cell : row) {
            String trimmed = cell.trim();
            if (trimmed.isEmpty()) {
                emptyCount++;
            } else if (trimmed.startsWith("(") && trimmed.endsWith(")")) {
                unitLikeCount++;
            } else if (trimmed.matches("(?i)^\\(?(min|sec|hr|psi|bpm|mw|lbs|ppg|gal|ft|date\\s*time)\\)?$")) {
                unitLikeCount++;
            }
        }

        // If at least 3 cells look like units (or most are empty + some units), consider it a units row
        return unitLikeCount >= 3 || (unitLikeCount >= 1 && emptyCount > row.length / 2);
    }
}
