# Architecture

## Overview

MQTT Time Series Tools is a multi-module Gradle project composed of three modules that form a data production and visualization pipeline over the MQTT protocol.

```
┌─────────────────────────────────────────────────────────────────────┐
│                         Gradle Root Project                         │
│                     mqtt-time-series-tools                          │
├──────────────┬───────────────────────┬──────────────────────────────┤
│   shared     │     broker-app        │        client-app            │
│  (library)   │   (application)       │      (application)           │
│              │                       │                              │
│  Enums       │  Moquette Broker ─────┼──── MQTT ──── Paho Client   │
│  DTOs        │  Simulator Engine     │              ChartDashboard  │
│  Utilities   │  CSV Replay Engine    │              RawMessageLog   │
│              │  Publisher Engine     │              JsonPayloadParser│
└──────────────┴───────────────────────┴──────────────────────────────┘
```

---

## Module Dependency Graph

```
broker-app ──depends──▶ shared
client-app ──depends──▶ shared
```

Both application modules depend on `shared` but have **no dependency on each other**. They communicate exclusively over MQTT at runtime.

---

## Module Responsibilities

### `shared`

A pure Java library (no JavaFX dependency) containing types shared between both applications:

| Package | Contents |
|---------|----------|
| `shared.enums` | `GenerationStrategy`, `FieldType`, `PlaybackMode`, `ColumnRole` |
| `shared.model` | `PayloadMessage`, `TopicConfig`, `SimulatorFieldConfig`, `SimulatorProfile`, `CsvColumnMapping`, `CsvPlaybackConfig` |
| `shared.util` | `JsonPayloadBuilder` — Jackson-based JSON serialization with ISO-8601 timestamps |

### `broker-app`

JavaFX application that embeds a Moquette MQTT broker and produces time-series data.

| Package | Contents |
|---------|----------|
| `broker.service` | `BrokerService` (Moquette lifecycle), `PublisherEngine` (scheduling), `MqttPublisherClient` (Paho publisher), `ActivityLogService`, `ProfileService` |
| `broker.simulator` | `DataGenerator` interface + 4 implementations: `RandomGenerator`, `SineWaveGenerator`, `LinearRampGenerator`, `StaticValueGenerator` |
| `broker.csv` | `CsvParser` (OpenCSV), `CsvPlaybackEngine` (row sequencing), `CsvWizardDialog` (4-step wizard) |
| `broker.controller` | 6 FXML controllers for the broker UI |
| `broker.model` | `TopicEntry` — JavaFX model wrapping `TopicConfig` |

### `client-app`

JavaFX application that subscribes to MQTT topics and visualizes data.

| Package | Contents |
|---------|----------|
| `client.service` | `MqttClientService` (Paho subscriber), `JsonPayloadParser` (numeric field extraction) |
| `client.controller` | 6 FXML controllers: connection, subscriptions, chart dashboard, individual charts, raw message log |
| `client.model` | `RawMessage`, `SubscriptionEntry` (records) |

---

## Architectural Pattern

**MVC with JavaFX Bindings**

```
┌─────────────┐
│  View (FXML) │
└──────┬──────┘
       │ fx:controller
┌──────▼──────┐
│  Controller  │  ← Handles user actions, binds UI to model properties
└──────┬──────┘
       │ observe / call
┌──────▼──────┐
│   Service    │  ← Background threads, MQTT, scheduling
└──────┬──────┘
       │ produce
┌──────▼──────┐
│    Model     │  ← JavaFX Properties, ObservableLists, Records
└─────────────┘
```

**Key conventions:**
- Models expose `javafx.beans.property.*` fields for binding
- Services run background work on `ScheduledExecutorService` or `CompletableFuture`
- All UI updates go through `Platform.runLater()`
- No direct model → view references; wiring is via bindings or event callbacks
- Services use the singleton pattern with `getInstance()` for cross-controller access

---

## Data Flow

### Publishing Pipeline (Broker App)

```
User configures topic
        │
        ▼
┌───────────────────┐
│  PublisherEngine   │  ← Manages per-topic ScheduledFuture tasks
├───────────────────┤
│ Simulator Path:   │
│  GeneratorFactory  │──▶ DataGenerator.generate()──▶ fields map
│                   │                                    │
│ CSV Path:         │                                    │
│  CsvParser        │──▶ CsvPlaybackEngine.nextPayload() │
└───────┬───────────┘                                    │
        │                                                │
        ▼                                                ▼
┌───────────────────┐                      ┌─────────────────┐
│ JsonPayloadBuilder │◀─────────────────────│  fields + ts    │
└───────┬───────────┘                      └─────────────────┘
        │ JSON string
        ▼
┌───────────────────┐
│ MqttPublisherClient│──▶ Paho publish to localhost broker
└───────────────────┘
        │
        ▼
┌───────────────────┐
│  Moquette Broker   │──▶ Routes to all subscribers
└───────────────────┘
```

### Subscription Pipeline (Client App)

```
┌───────────────────┐
│  Moquette Broker   │  (or any MQTT broker)
└───────┬───────────┘
        │ MQTT message
        ▼
┌───────────────────┐
│  MqttClientService │  ← Paho callback thread
│  (messageArrived)  │
└───────┬───────────┘
        │ dispatches to handlers
        ├──────────────────────────────┐
        ▼                              ▼
┌───────────────────┐      ┌───────────────────┐
│ ChartPanelController│     │ RawMessageLog      │
│                   │      │ Controller         │
│ JsonPayloadParser │      │                   │
│   .parseNumeric() │      │ addMessage(raw)   │
│                   │      └───────────────────┘
│ Platform.runLater │
│   → add to Series │
│   → update legend │
│   → scroll X axis │
└───────────────────┘
```

---

## JSON Payload Format

All messages are published as JSON with the following structure:

```json
{
  "_timestamp": "2024-01-15T14:30:00Z",
  "_seq": 42,
  "pressure": 3042.5,
  "slurry_rate": 8.6,
  "clean_rate": 7.2
}
```

| Field | Type | Description |
|-------|------|-------------|
| `_timestamp` | ISO-8601 string | Message timestamp (optional, injected by producer) |
| `_seq` | integer | Sequence number (optional) |
| `<field>` | number / string | Data field — numeric fields are charted, strings are logged |

The client's `JsonPayloadParser` extracts only numeric (`Number`) fields for charting. Metadata fields prefixed with `_` are skipped by the chart but available in the raw log.

---

## Threading Model

| Thread | Responsibility |
|--------|---------------|
| **JavaFX Application Thread** | All UI rendering, property updates, chart mutations |
| **Moquette I/O threads** | MQTT protocol handling, message routing |
| **ScheduledExecutorService** (broker) | Periodic data generation + publishing per topic |
| **ScheduledExecutorService** (broker) | Broker status refresh (connected clients, uptime) every 2s |
| **Paho callback thread** (client) | `messageArrived()` — dispatches to handlers |
| **CompletableFuture** (client) | Async MQTT connection to avoid blocking FX thread |

**Thread safety rule:** Any code that touches JavaFX nodes or properties must be wrapped in `Platform.runLater()`.

---

## Build System

Gradle Kotlin DSL, multi-project layout:

- **Root** — version constants in `ext{}`, common `subprojects{}` config (Java 17 toolchain, UTF-8, JUnit 5)
- **shared** — `java-library` plugin, Jackson dependencies
- **broker-app** — `application` + `org.openjfx.javafxplugin`, Moquette (with log4j exclusions), Paho, OpenCSV
- **client-app** — `application` + `org.openjfx.javafxplugin`, Paho, Jackson

Aggregate tasks at root: `runBroker` (delegates to `:broker-app:run`), `runClient` (delegates to `:client-app:run`).

The JavaFX launcher pattern uses plain `*Launcher` classes as `mainClass` (not `Application` subclasses) to avoid module-path issues in non-modular projects.
