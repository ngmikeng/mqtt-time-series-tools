# Getting Started

## Prerequisites

| Requirement | Minimum Version | Notes |
|-------------|----------------|-------|
| **Java JDK** | 17 | Temurin, Oracle, Corretto, or any OpenJDK distribution |
| **OS** | Windows 10+, macOS 11+, Linux | JavaFX 21 platform support |

No separate Gradle or JavaFX SDK installation is required — the Gradle wrapper and JavaFX plugin handle everything automatically.

### Verify Java

```bash
java -version
# Should output: openjdk version "17.x.x" or higher
```

---

## Building the Project

```bash
# Clone or open the workspace
cd mqtt-time-series-tools

# Full build (compile + test)
./gradlew build

# Windows
.\gradlew.bat build
```

Expected output:
```
BUILD SUCCESSFUL in Xs
12 actionable tasks: 12 executed
```

---

## Running the Applications

### Option 1: Gradle Tasks

```bash
# Start the Broker App (Terminal 1)
./gradlew runBroker

# Start the Client App (Terminal 2)
./gradlew runClient
```

### Option 2: VS Code Launch Configs

Press `F5` or use the **Run and Debug** panel. Two configurations are available:
- **Launch Broker App** — runs `BrokerLauncher`
- **Launch Client App** — runs `ClientLauncher`

---

## First Run Walkthrough

### 1. Start the Broker

1. Launch the Broker App
2. The broker control panel shows **Port: 1883** and a red status indicator
3. Click **Start Broker**
4. The indicator turns green; uptime counter begins

### 2. Create a Simulator Topic

1. In the **Topics** panel, click **Add Topic**
2. Enter a topic name: `sensors/temperature`
3. Select source type: **Simulator**
4. QoS: 0 (default)
5. Click **OK**

### 3. Configure the Simulator

1. Select the new topic in the list
2. In the **Simulator Config** panel on the right:
   - Click **Add Field**
   - Name: `temperature`, Strategy: **Sine Wave**
   - Amplitude: 10, Frequency: 0.1, Offset: 25
3. Set publish interval: **1000 ms**
4. Click the ▶ play button on the topic

The Activity Log should show messages being published every second.

### 4. Connect the Client

1. Launch the Client App
2. Connection panel shows: Host `localhost`, Port `1883`
3. Click **Connect** — status turns to **CONNECTED** (green dot)

### 5. Subscribe and Visualize

1. In the **Subscriptions** panel, enter `sensors/temperature`
2. Click **Subscribe**
3. A chart panel appears in the dashboard with a rolling line chart
4. The legend shows live values: `temperature = 25.00`
5. The **Raw Message Log** at the bottom shows each JSON payload

### 6. Using CSV Replay

1. Back in the Broker App, add a new topic with source type **CSV**
2. Click **Open Wizard** in the CSV Config panel
3. Follow the 4-step wizard (see [CSV Wizard Guide](csv-wizard.md))
4. Click play to start replaying CSV data over MQTT

---

## Project Tasks

| Task | Command | Description |
|------|---------|-------------|
| Build all | `./gradlew build` | Compile + test all modules |
| Run broker | `./gradlew runBroker` | Launch Broker App |
| Run client | `./gradlew runClient` | Launch Client App |
| Test all | `./gradlew test` | Run all unit tests |
| Test shared | `./gradlew :shared:test` | Shared module tests only |
| Test broker | `./gradlew :broker-app:test` | Broker app tests only |
| Test client | `./gradlew :client-app:test` | Client app tests only |
| Clean | `./gradlew clean` | Remove all build outputs |
| Dependencies | `./gradlew :broker-app:dependencies` | Show dependency tree |

---

## VS Code Setup

The workspace includes recommended extensions in `.vscode/extensions.json`:

- **Extension Pack for Java** (`vscjava.vscode-java-pack`)
- **Gradle for Java** (`vscjava.vscode-gradle`)
- **Language Support for Java** (`redhat.java`)

Install them for the best development experience (syntax highlighting, debugging, Gradle task panel).

---

## Troubleshooting

### Port Already in Use

If the broker fails to start with a port conflict:
- Change the port in the Broker Control panel (e.g. `1884`)
- Update the Client App connection panel to match

### JavaFX Module Errors

The project uses a launcher pattern (`BrokerLauncher` / `ClientLauncher`) that avoids module-path issues. If you see `JavaFX runtime components are missing`, ensure:
- You're running via Gradle tasks or the VS Code launch configs
- You're **not** running the `Application` subclass directly

### Gradle Daemon Issues

```bash
./gradlew --stop          # Stop all daemons
./gradlew build --no-daemon   # Build without daemon
```
