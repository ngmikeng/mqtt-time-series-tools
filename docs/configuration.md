# Configuration Guide

## Simulator Data Sources

The Broker App can generate synthetic time-series data using configurable per-field generators. Each topic can have multiple fields, each with its own generation strategy.

---

### Generation Strategies

#### Random

Produces uniformly distributed random values within a range.

| Parameter | Type | Default | Description |
|-----------|------|---------|-------------|
| `min` | double | 0.0 | Lower bound (inclusive) |
| `max` | double | 100.0 | Upper bound (exclusive) |

**Use case:** Simulating noisy sensor readings, jitter testing.

#### Sine Wave

Produces a smooth sinusoidal signal.

| Parameter | Type | Default | Description |
|-----------|------|---------|-------------|
| `amplitude` | double | 10.0 | Peak deviation from offset |
| `frequency` | double | 0.1 | Cycles per 100 ticks |
| `offset` | double | 0.0 | Vertical center of the wave |
| `phase` | double | 0.0 | Phase shift in radians |

Formula: `value = amplitude × sin(2π × frequency × tick/100 + phase) + offset`

**Use case:** Simulating periodic phenomena (temperature cycles, pressure oscillations).

#### Linear Ramp

Produces a linearly increasing value with optional looping.

| Parameter | Type | Default | Description |
|-----------|------|---------|-------------|
| `start` | double | 0.0 | Initial value |
| `step` | double | 1.0 | Increment per tick |
| `max` | double | 100.0 | Upper limit (when looping) |
| `loop` | boolean | false | Reset to `start` when `max` is reached |

**Use case:** Simulating gradually increasing pressure, countdown timers, ramp-up sequences.

#### Static Value

Returns a constant value on every tick.

| Parameter | Type | Default | Description |
|-----------|------|---------|-------------|
| `value` | double | 0.0 | The constant value |

**Use case:** Baseline references, control signals, flag values.

---

### Configuring a Simulator Topic

1. Add a topic with source type **Simulator**
2. Select the topic in the topic list
3. In the **Simulator Config** panel:
   - Click **Add Field** to define a data field
   - Set the field name, strategy, and parameters
   - Repeat for additional fields
4. Set the **Publish Interval** (milliseconds between messages)
5. Choose **Payload Format** (JSON)
6. Click ▶ play on the topic to start publishing

Each publish cycle generates one JSON message with all configured fields:

```json
{
  "_timestamp": "2024-01-15T14:30:00.000Z",
  "_seq": 1,
  "temperature": 25.7,
  "pressure": 3042.5,
  "status": 1.0
}
```

---

## Simulator Profiles

Profiles save and restore simulator configurations as JSON files stored in `~/.mqttsuite/profiles/`.

### Saving a Profile

1. Configure all fields for a topic
2. Click **Save Profile**
3. Enter a profile name
4. The profile is saved to `~/.mqttsuite/profiles/<name>.json`

### Loading a Profile

1. Select a simulator topic
2. Click **Load Profile**
3. Choose from available profiles
4. All fields and settings are restored

### Profile File Format

```json
{
  "profileName": "oilfield-pumping",
  "publishIntervalMs": 1000,
  "payloadFormat": "JSON",
  "injectTimestamp": true,
  "fields": [
    {
      "fieldName": "pressure",
      "fieldType": "DOUBLE",
      "generationStrategy": "SINE_WAVE",
      "sineAmplitude": 500.0,
      "sineFrequency": 0.05,
      "sineOffset": 3000.0,
      "sinePhase": 0.0
    },
    {
      "fieldName": "rate",
      "fieldType": "DOUBLE",
      "generationStrategy": "RANDOM",
      "randomMin": 45.0,
      "randomMax": 55.0
    }
  ]
}
```

---

## CSV Playback

For CSV data source configuration, see the [CSV Wizard Guide](csv-wizard.md).

### Playback Modes

| Mode | Description | Interval Source |
|------|-------------|-----------------|
| **Fixed Interval** | Constant delay between rows | User-specified (default: 1000 ms) |
| **Real-time** | Respects original timestamp gaps | Parsed from timestamp column |
| **Fast Forward** | Compressed timestamp gaps | Original gap ÷ multiplier |

### Playback Options

| Option | Description |
|--------|-------------|
| **Loop** | Restart from the beginning when the file ends |
| **Row Offset** | Skip N initial data rows |

---

## MQTT Settings

### Broker App

| Setting | Default | Description |
|---------|---------|-------------|
| Port | 1883 | MQTT broker listening port |
| Authentication | Allow all | No username/password required (development mode) |
| Host binding | 0.0.0.0 | Accepts connections on all interfaces |

### Client App

| Setting | Default | Description |
|---------|---------|-------------|
| Host | localhost | Broker hostname or IP |
| Port | 1883 | Broker port |
| Client ID | auto-generated | `client-<uuid>` format |
| Username | (empty) | Optional authentication |
| Password | (empty) | Optional authentication |
| Clean Session | true | Start fresh on each connection |
| Keep Alive | 30 seconds | MQTT ping interval |
| Connection Timeout | 10 seconds | Max wait for connection |
| Auto Reconnect | true | Automatically reconnect on disconnect |

### Topic QoS Levels

| QoS | Name | Guarantee |
|-----|------|-----------|
| 0 | At most once | Fire and forget — fastest, no delivery guarantee |
| 1 | At least once | Delivered at least once, may duplicate |
| 2 | Exactly once | Delivered exactly once — slowest, highest overhead |

For time-series visualization, **QoS 0** is typically sufficient and provides the best throughput.

---

## Chart Configuration

### Rolling Window

Each chart panel displays the last N data points. The window size is configurable per chart via the spinner control.

| Setting | Min | Max | Default |
|---------|-----|-----|---------|
| Window (points) | 10 | 10,000 | 100 |

### Pause / Resume

Click **Pause** to freeze the chart display. Messages continue to arrive but are not rendered. Click **Resume** to resume live updates.

### Export

Click **Export** to save the current chart data to a CSV file with columns:
```
timestamp_sec,field1,field2,...
0.0,3042.5,50.2,...
1.0,3100.0,52.1,...
```
