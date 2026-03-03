package com.mntools.mqttsuite.shared.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.mntools.mqttsuite.shared.enums.PlaybackMode;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Full CSV playback configuration produced by the CSV Wizard.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class CsvPlaybackConfig {

    private File csvFile;
    private char delimiter = ',';
    private boolean hasUnitsRow = false;
    private int dataStartRow = 1; // 0-indexed row where data begins (after header and optional units row)
    private List<CsvColumnMapping> columnMappings = new ArrayList<>();
    private PlaybackMode playbackMode = PlaybackMode.FIXED_INTERVAL;
    private long fixedIntervalMs = 1000;
    private double fastForwardMultiplier = 10.0;
    private boolean loop = false;
    private int rowOffset = 0;

    public CsvPlaybackConfig() {}

    public File getCsvFile() { return csvFile; }
    public void setCsvFile(File csvFile) { this.csvFile = csvFile; }

    public char getDelimiter() { return delimiter; }
    public void setDelimiter(char delimiter) { this.delimiter = delimiter; }

    public boolean isHasUnitsRow() { return hasUnitsRow; }
    public void setHasUnitsRow(boolean hasUnitsRow) { this.hasUnitsRow = hasUnitsRow; }

    public int getDataStartRow() { return dataStartRow; }
    public void setDataStartRow(int dataStartRow) { this.dataStartRow = dataStartRow; }

    public List<CsvColumnMapping> getColumnMappings() { return columnMappings; }
    public void setColumnMappings(List<CsvColumnMapping> columnMappings) { this.columnMappings = columnMappings; }

    public PlaybackMode getPlaybackMode() { return playbackMode; }
    public void setPlaybackMode(PlaybackMode playbackMode) { this.playbackMode = playbackMode; }

    public long getFixedIntervalMs() { return fixedIntervalMs; }
    public void setFixedIntervalMs(long fixedIntervalMs) { this.fixedIntervalMs = fixedIntervalMs; }

    public double getFastForwardMultiplier() { return fastForwardMultiplier; }
    public void setFastForwardMultiplier(double fastForwardMultiplier) { this.fastForwardMultiplier = fastForwardMultiplier; }

    public boolean isLoop() { return loop; }
    public void setLoop(boolean loop) { this.loop = loop; }

    public int getRowOffset() { return rowOffset; }
    public void setRowOffset(int rowOffset) { this.rowOffset = rowOffset; }
}
