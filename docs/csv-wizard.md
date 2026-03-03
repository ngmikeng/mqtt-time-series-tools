# CSV Wizard Guide

The CSV Standardization Wizard imports CSV data files and configures them for MQTT playback. It transforms row-based CSV data into JSON payloads published at configurable intervals.

---

## Opening the Wizard

1. In the Broker App, add a topic with source type **CSV**
2. Select the topic in the topic list
3. In the right panel, click **Open Wizard**

---

## Step 1: Import & Preview

```
┌─────────────────────────────────────────────────────┐
│ Step 1 of 4: Import & Preview                        │
│                                                     │
│ File: [XOM_Driver...CSV.csv]  [Browse...]           │
│ Delimiter: Comma (,)                                │
│ ☑ Row 2 is a units/metadata row (skip in parsing)   │
│                                                     │
│ Preview (first 20 rows):                            │
│ ┌─────────┬──────────────┬────────────────┬─────┐   │
│ │ Time    │ Job Time     │ Treating Pres… │ ... │   │
│ │ (min)   │ (date time)  │ (psi)          │     │   │
│ │ 0.000   │ 12/08/2025…  │ 3042           │     │   │
│ └─────────┴──────────────┴────────────────┴─────┘   │
└─────────────────────────────────────────────────────┘
```

**What happens automatically:**
- **Delimiter detection** — scans the first 5 lines and selects the most frequent separator (comma, semicolon, or tab)
- **Units row detection** — checks if row 2 contains patterns like `(psi)`, `(min)`, `(bpm)`, etc.
- **Preview table** — shows the first 20 data rows with headers

**User actions:**
- Click **Browse** to select a CSV file
- Toggle the units row checkbox if auto-detection is incorrect
- Click **Next**

---

## Step 2: Column Mapping

```
┌─────────────────────────────────────────────────────┐
│ Step 2 of 4: Column Mapping                          │
│                                                     │
│ Assign roles to each column:                        │
│ ┌───┬──────────────────┬───────┬────────┬─────────┐ │
│ │ # │ Name             │ Unit  │ Sample │ Role    │ │
│ │ 0 │ Time             │ (min) │ 0.000  │ IGNORE ▾│ │
│ │ 1 │ Job Time         │ (d/t) │ 12/08… │ TIMESTAMP│ │
│ │ 2 │ Treating Pressure│ (psi) │ 3042   │ VALUE  ▾│ │
│ │ 3 │ Slurry Rate      │ (bpm) │ 50.2   │ VALUE  ▾│ │
│ │ 4 │ Name of OSR      │       │ Smith  │ IGNORE ▾│ │
│ └───┴──────────────────┴───────┴────────┴─────────┘ │
│                                                     │
│ Timestamp Format: [MM/dd/yyyy hh:mm:ss a]           │
└─────────────────────────────────────────────────────┘
```

**Column roles:**

| Role | Meaning |
|------|---------|
| **TIMESTAMP** | Parsed using the specified format and injected as `_timestamp` in the JSON payload |
| **VALUE** | Included as a numeric field in the JSON payload |
| **IGNORE** | Skipped — not included in the published message |

**Auto-assignment rules:**
- `Job Time` → **TIMESTAMP**
- `Time` (elapsed minutes) → **IGNORE**
- Columns with numeric sample values → **VALUE**
- Columns with string sample values → **IGNORE**
- Known identifier columns (`Name of OSR`, `Well Name`, `Pad`, etc.) → **IGNORE**

Each role can be changed via the dropdown in the Role column.

**Timestamp format** follows Java `DateTimeFormatter` patterns. The default `MM/dd/yyyy hh:mm:ss a` handles the common oilfield CSV format (e.g. `12/08/2025 03:57:09 AM`).

---

## Step 3: Playback Configuration

```
┌─────────────────────────────────────────────────────┐
│ Step 3 of 4: Playback Configuration                  │
│                                                     │
│ Playback Mode:                                      │
│ ○ Real-time (respect original timestamps)           │
│ ● Fixed Interval                                    │
│   Interval (ms): [1000]                             │
│ ○ Fast Forward                                      │
│   Multiplier: [10.0]                                │
│ ────────────────────────────────────                │
│ ☐ Loop (restart after reaching end of file)         │
│ Start from row: [0]                                 │
└─────────────────────────────────────────────────────┘
```

**Playback modes:**

| Mode | Behavior |
|------|----------|
| **Real-time** | Uses original timestamp intervals between rows |
| **Fixed Interval** | Publishes one row every N milliseconds (default: 1000 ms) |
| **Fast Forward** | Multiplies the original timestamp intervals by a factor |

**Additional options:**
- **Loop** — restart from the beginning when the file ends
- **Start from row** — skip an initial number of data rows (useful for jumping to interesting sections)

---

## Step 4: Payload Preview

```
┌─────────────────────────────────────────────────────┐
│ Step 4 of 4: Payload Preview                         │
│                                                     │
│ Sample JSON Payload:                                │
│ ┌─────────────────────────────────────────────────┐ │
│ │ {                                               │ │
│ │   "_timestamp": "2025-12-08T03:57:09Z",         │ │
│ │   "Treating Pressure": 3042.0,                  │ │
│ │   "Slurry Rate": 50.2,                          │ │
│ │   "Clean Rate": 48.1,                           │ │
│ │   "Turbine MW": 12.5                            │ │
│ │ }                                               │ │
│ └─────────────────────────────────────────────────┘ │
│ ☑ Pretty Print                                      │
└─────────────────────────────────────────────────────┘
```

This preview shows the JSON payload that will be generated from the **first data row**. Verify that:
- The `_timestamp` is correctly parsed
- Only the desired numeric fields are included
- Field names match expectations

Click **Finish** to apply the configuration.

---

## After the Wizard

The CSV configuration summary appears in the right panel:
- Selected file name
- Timestamp column and format
- Number of value columns
- Playback mode and interval

Click the ▶ play button on the topic in the topic list to start CSV replay. Each row is published as a JSON message to the configured topic at the specified interval.

---

## Supported CSV Formats

| Feature | Support |
|---------|---------|
| Delimiters | Comma (`,`), semicolon (`;`), tab (`\t`) — auto-detected |
| Encoding | UTF-8 |
| Units/metadata row | Detected and skippable (row 2) |
| Timestamp formats | Any valid Java `DateTimeFormatter` pattern |
| Numeric values | Integer and floating-point |
| String values | Assignable as VALUE (passed as strings) or IGNORE |
| Row count | Tested with 14,740+ row files |

### Example: XOM Oilfield CSV

The included sample file (`tasks/sample/XOM_Driver C E10C 103H_Stage 12_CSV.csv`) demonstrates:
- 29 columns with mixed numeric and string data
- Units row with `(min)`, `(psi)`, `(bpm)`, `(mw)`, `(lbs)`, etc.
- Timestamp format `MM/dd/yyyy hh:mm:ss a`
- ~14,740 rows at approximately 1-second intervals
- 11-hour recording window
