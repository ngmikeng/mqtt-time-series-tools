# MQTT Time Series Tools

A two-application JavaFX suite for producing and visualizing MQTT time-series data.

| App | Description |
|-----|-------------|
| **Broker App** | Embeds a [Moquette](https://github.com/moquette-io/moquette) MQTT broker with configurable data producers — synthetic simulators or CSV file replay |
| **Client App** | Connects to any MQTT broker, subscribes to topics, and renders live time-series data in rolling `LineChart` panels |

---

## Quick Start

### Prerequisites

- **Java 17+** (JDK — e.g. Eclipse Temurin, Oracle JDK, or Amazon Corretto)
- No separate Gradle installation required (Gradle wrapper included)

### Build

```bash
./gradlew build        # compile + test all modules
```

### Run

```bash
# Terminal 1 — start the Broker / Data Producer
./gradlew runBroker

# Terminal 2 — start the Client Visualizer
./gradlew runClient
```

Or use the VS Code launch configurations (`F5`) — see `.vscode/launch.json`.

### Typical Workflow

1. Start **Broker App** → click **Start Broker** (default port 1883)
2. Add a topic (e.g. `sensors/pressure`) with a **Simulator** or **CSV** data source
3. Click ▶ **Play** to begin publishing
4. Start **Client App** → connect to `localhost:1883`
5. Subscribe to `sensors/pressure` → a rolling chart panel appears with live data
6. Observe values in the **Raw Message Log** panel at the bottom

---

## Technology Stack

| Concern | Library | Version |
|---------|---------|---------|
| Language | Java | 17+ |
| UI Framework | JavaFX | 21.0.2 LTS |
| Build System | Gradle Kotlin DSL | 8.8 |
| MQTT Broker (embedded) | Moquette | 0.17 |
| MQTT Client | Eclipse Paho | 1.2.5 |
| CSV Parsing | OpenCSV | 5.9 |
| JSON Serialization | Jackson Databind + JSR-310 | 2.17.2 |
| Charting | JavaFX built-in `LineChart` | (bundled) |
| Logging | SLF4J + Logback | 2.0.13 / 1.5.6 |
| Testing | JUnit 5 | 5.10.3 |

---

## Project Structure

```
mqtt-time-series-tools/
├── build.gradle.kts          # Root build — version catalog, aggregate tasks
├── settings.gradle.kts       # Includes shared, broker-app, client-app
│
├── shared/                   # Shared library module
│   └── src/main/java/.../shared/
│       ├── enums/            # GenerationStrategy, FieldType, PlaybackMode, ColumnRole
│       ├── model/            # DTOs: PayloadMessage, TopicConfig, SimulatorProfile, …
│       └── util/             # JsonPayloadBuilder
│
├── broker-app/               # Broker / Data Producer application
│   └── src/main/java/.../broker/
│       ├── controller/       # FXML controllers (6 controllers)
│       ├── model/            # TopicEntry (JavaFX model)
│       ├── service/          # BrokerService, PublisherEngine, ProfileService, …
│       ├── simulator/        # DataGenerator implementations (Random, Sine, Ramp, Static)
│       └── csv/              # CsvParser, CsvPlaybackEngine, CsvWizardDialog
│
├── client-app/               # Client / Visualizer application
│   └── src/main/java/.../client/
│       ├── controller/       # FXML controllers (6 controllers)
│       ├── model/            # RawMessage, SubscriptionEntry
│       └── service/          # MqttClientService, JsonPayloadParser
│
├── docs/                     # Project documentation
├── tasks/plan/               # Original design documents
└── .vscode/                  # VS Code settings, launch configs, extensions
```

---

## Features

### Broker App — Data Producer

- **Embedded MQTT Broker** — zero-config Moquette server with status monitoring (connected clients, uptime)
- **Simulator Engine** — per-field generators: Random, Sine Wave, Linear Ramp, Static Value
- **CSV Replay** — 4-step wizard imports CSV files with auto-detected delimiters, units rows, column roles, and timestamp formats
- **Profile Management** — save/load simulator configurations as JSON profiles
- **Activity Log** — searchable, filterable log of all published messages

### Client App — Visualizer

- **MQTT Connection** — configurable host/port/auth with visual status indicator
- **Topic Subscriptions** — subscribe to any topic filter (supports `+` and `#` wildcards)
- **Live Rolling Charts** — auto-scaling `LineChart` per topic, configurable window size, pause/resume
- **Custom Legend** — live numeric readouts per data field
- **CSV Export** — export chart data to CSV from any chart panel
- **Raw Message Log** — full payload inspection with 500-message buffer

### Both Apps

- **Dark Theme** — Catppuccin-inspired dark UI with 8 distinct chart series colors
- **MVC Architecture** — clean separation via FXML + Controllers + Services + JavaFX Bindings

---

## Documentation

| Document | Description |
|----------|-------------|
| [Architecture](docs/architecture.md) | System architecture, module layout, data flow |
| [Getting Started](docs/getting-started.md) | Detailed setup and usage guide |
| [CSV Wizard](docs/csv-wizard.md) | CSV import wizard walkthrough |
| [Configuration](docs/configuration.md) | Simulators, profiles, playback modes |
| [Theming](docs/theming.md) | CSS theme tokens, chart colors, customization |

---

## Testing

```bash
./gradlew test                    # Run all tests
./gradlew :shared:test            # Shared module only
./gradlew :broker-app:test        # Broker app only
./gradlew :client-app:test        # Client app only
```

---

## License

This project is provided as-is for development and experimentation purposes.
