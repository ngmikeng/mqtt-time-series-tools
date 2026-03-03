package com.mntools.mqttsuite.shared.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.mntools.mqttsuite.shared.enums.ColumnRole;

/**
 * Maps a single CSV column to a role for playback.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class CsvColumnMapping {

    private int columnIndex;
    private String columnName;
    private String unitLabel = "";
    private ColumnRole role = ColumnRole.IGNORE;
    private String timestampFormat = "";  // only relevant when role == TIMESTAMP

    public CsvColumnMapping() {}

    public CsvColumnMapping(int columnIndex, String columnName, String unitLabel, ColumnRole role) {
        this.columnIndex = columnIndex;
        this.columnName = columnName;
        this.unitLabel = unitLabel;
        this.role = role;
    }

    public int getColumnIndex() { return columnIndex; }
    public void setColumnIndex(int columnIndex) { this.columnIndex = columnIndex; }

    public String getColumnName() { return columnName; }
    public void setColumnName(String columnName) { this.columnName = columnName; }

    public String getUnitLabel() { return unitLabel; }
    public void setUnitLabel(String unitLabel) { this.unitLabel = unitLabel; }

    public ColumnRole getRole() { return role; }
    public void setRole(ColumnRole role) { this.role = role; }

    public String getTimestampFormat() { return timestampFormat; }
    public void setTimestampFormat(String timestampFormat) { this.timestampFormat = timestampFormat; }

    @Override
    public String toString() {
        return columnName + " → " + role;
    }
}
