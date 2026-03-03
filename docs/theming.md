# Theming Guide

Both applications share a consistent dark theme applied via CSS stylesheets. The theme uses a Catppuccin-inspired color palette.

---

## Color Palette

### Core Colors

| Token | Hex | Usage |
|-------|-----|-------|
| Root background | `#1e1e2e` | Main window, panels, backgrounds |
| Surface / cards | `#2a2a3e` | Cards, inputs, table backgrounds |
| Surface hover | `#3a3a5c` | Borders, button backgrounds, dividers |
| Surface active | `#4a4a6c` | Hovered buttons, active states |
| Toolbar | `#181825` | Top toolbar background |
| Alternate row | `#252538` | Even rows in tables and lists |

### Accent Colors

| Token | Hex | Usage |
|-------|-----|-------|
| Primary accent | `#7c86db` | Primary buttons, focus rings, selections |
| Primary hover | `#9ca4e8` | Hovered primary buttons |
| Success / On | `#50fa7b` | Status indicator on, success states |
| Error / Off | `#ff5555` | Status indicator off, danger buttons |
| Error hover | `#ff7777` | Hovered danger buttons |

### Text Colors

| Token | Hex | Usage |
|-------|-----|-------|
| Primary text | `#cdd6f4` | Labels, content text |
| Secondary text | `#a6adc8` | Hints, column headers, descriptions |
| Prompt text | `#6c7086` | Input placeholders |

---

## Chart Series Colors

Eight distinct colors are available for chart data series, cycling automatically:

| Index | Color | Hex | Suggested Use |
|-------|-------|-----|---------------|
| 0 | Indigo | `#7c86db` | Primary metric |
| 1 | Green | `#50fa7b` | Rate / flow |
| 2 | Orange | `#ffb86c` | Temperature |
| 3 | Pink | `#ff79c6` | Calculated values |
| 4 | Cyan | `#8be9fd` | Secondary metrics |
| 5 | Yellow | `#f1fa8c` | Concentration |
| 6 | Purple | `#bd93f9` | Derived signals |
| 7 | Red | `#ff5555` | Pressure / alerts |

These colors are applied to both the chart line strokes and the data point symbols via CSS:

```css
.default-color0.chart-series-line { -fx-stroke: #7c86db; }
.default-color0.chart-line-symbol { -fx-background-color: #7c86db; }
/* ... through default-color7 */
```

---

## CSS Style Classes

### Layout

| Class | Description |
|-------|-------------|
| `.section-card` | Rounded card with shadow (panels, grouped content) |
| `.section-heading` | Bold 15px heading label |
| `.tool-bar` | Dark toolbar container |
| `.chart-panel-card` | Chart container with enhanced shadow |

### Controls

| Class | Description |
|-------|-------------|
| `.button` | Standard button (dark surface) |
| `.button-primary` | Accent-colored prominent button |
| `.button-danger` | Red warning/destructive button |
| `.status-indicator` | 12px circle (combine with `.status-on` or `.status-off`) |
| `.text-secondary` | Muted text color |
| `.legend-value` | Monospace label for chart legend values |
| `.activity-log-cell` | Monospace text for log entries |

### Badges

| Class | Description |
|-------|-------------|
| `.badge` | Generic badge (small, rounded, muted) |
| `.badge-sim` | Simulator source badge (indigo tint) |
| `.badge-csv` | CSV source badge (green tint) |

---

## CSS File Locations

```
broker-app/src/main/resources/com/mntools/mqttsuite/broker/styles/dark-theme.css
client-app/src/main/resources/com/mntools/mqttsuite/client/styles/dark-theme.css
```

Both files share the same token values. The client app CSS includes additional chart-specific styles (`.chart-panel-card`, `.legend-value`).

---

## Customizing the Theme

### Changing the Accent Color

To change the primary accent from indigo to another color, update these values in both CSS files:

```css
.root {
    -fx-accent: #your-color;
    -fx-focus-color: #your-color;
}

.button-primary {
    -fx-background-color: #your-color;
}

.button-primary:hover {
    -fx-background-color: #your-color-lighter;
}

.radio-button:selected .dot {
    -fx-background-color: #your-color;
}

.check-box:selected .mark {
    -fx-background-color: #your-color;
}
```

### Changing Chart Colors

Modify the `.default-colorN.chart-series-line` and `.default-colorN.chart-line-symbol` rules. JavaFX supports up to 8 default color indices (0–7); series beyond 8 cycle back to color 0.

### Light Theme

To create a light theme variant, invert the background/text relationships:

```css
.root {
    -fx-base: #f5f5f5;
    -fx-background: #ffffff;
    -fx-control-inner-background: #f0f0f0;
    -fx-text-fill: #2a2a2e;
    /* ... */
}
```

Then switch the stylesheet in `BrokerApplication.java` or `ClientApplication.java`:

```java
scene.getStylesheets().add(
    getClass().getResource("styles/light-theme.css").toExternalForm());
```

---

## Font Stack

```css
-fx-font-family: "Segoe UI", "SF Pro Text", sans-serif;
```

- **Segoe UI** — Windows default
- **SF Pro Text** — macOS default
- **sans-serif** — Linux fallback

Monospace elements (log entries, legend values, payload preview):
```css
-fx-font-family: "Consolas", "Cascadia Code", monospace;
```
