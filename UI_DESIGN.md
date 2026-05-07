# Chain Brute Force — UI Layout Specification

## Overall Page Structure

```
┌──────────────────────────────────────────────────────────────────────────────┐
│ [Flow 1 ×] [Flow 2] [+]                                                     │  ← Flow tabs (+ as last tab)
├──────────────────────────────────────────────────────────────────────────────┤
│            │                                   │                            │
│ Stage 1    │  [Requests] [Response]           │  ─── Extraction Rules ───  │
│ Stage 2    │  ┌──────────────────────────┐    │  Extract values from        │
│    +       │  │ POST /api/login HTTP/1.1 │    │  responses for variable pool│
│            │  │ Host: <<HOST>>           │    │  ┌── Variable ─┬─ Preview ─┬│
│            │  │ {"user":"<<USER>>",      │    │  │ tokens      │ [Preview] ││
│            │  │  "pass":"<<PASS>>"}      │    │  │ sessid      │ [Preview] ││
│            │  └──────────────────────────┘    │  └────────────┴────────────┘│
│            │                                   │  [Add] [Remove]  ← left btns │
│            │  (Response tab)                   │                            │
│            │  ┌──────────────────────────┐    │  ─── Payload ────────────── │
│            │  │ HTTP/1.1 200 OK          │    │  Configure payload           │
│            │  │ {"status":"ok"}           │    │  and detection              │
│            │  └──────────────────────────┘    │  Path: [__________] [Open]  │
│            │                                   │  Type: [FIXED ▼]            │
│            │  ← JTabbedPane.LEFT              │  Detection Rule: [SQL ▼]   │
│            │                                   │                            │
│            │                                   │  ─── Variables ──────────── │
│            │                                   │  Define and configure       │
│            │                                   │  <<VAR>> placeholders       │
│            │                                   │  ┌── Variable ─┬─ Payload ─┐│
│            │                                   │  │ <<HOST>>    │ FIXED     ││
│            │                                   │  │ <<USER>>    │ WORDLIST  ││
│            │                                   │  └────────────┴────────────┘│
│            │                                   │  [Edit]  ← left button      │
│            │                                   │                            │
│            │                                   │  ─── Encoder Chain ─────── │
│            │                                   │  Apply encoding chains      │
│            │                                   │  to payloads                │
│            │                                   │  ┌── Order ─┬─ Encoder ────┐│
│            │                                   │  │ 1        │ URL Encode   ││
│            │                                   │  │ 2        │ Base64 Encode││
│            │                                   │  └──────────┴──────────────┘│
│            │                                   │  [Add] [Remove] [Clear]  ←  │
│            │                                   │                            │
│            │                                   │  ─── Attack Settings ───── │
│            │                                   │  Threads, delays, and       │
│            │                                   │  retry behavior             │
│            │                                   │  Threads:         [5▲▼]    │
│            │                                   │  Delay (ms):      [0▲▼]    │
│            │                                   │  Sleep After N:   [0▲▼]    │
│            │                                   │  Sleep Dur (ms):  [0▲▼]    │
│            │                                   │  Max Retries:     [3▲▼]    │
│            │                                   │                            │
│            │                                   │              [Start Attack] │
├────────────┴───────────────────────────────────┴────────────────────────────┤
│                                      bottom-right corner                     │
└──────────────────────────────────────────────────────────────────────────────┘
```

---

## Right Panel: Top-to-Bottom Section Order

### 1. Extraction Rules

```
───  ← separator line
Extraction Rules  ← bold title
Extract values from responses for variable pool  ← normal description
┌── Variable ─┬─ Preview ─┬─ Stage ─┬─ Type ─┬─ Expression ─┐
│ tokens      │ [Preview] │ Stage 1 │ JSON   │ $.data.token  │
│ sessid      │ [Preview] │ Stage 1 │ HEADER │ Set-Cookie    │
└─────────────┴───────────┴─────────┴────────┴───────────────┘
[Add] [Remove]  ← left column, vertical, 110x26 buttons
```

- Column order: `Variable` | `Preview` | `Stage` | `Type` | `Expression`
- Table height: 200px
- `Preview` column: non-editable button, click to open preview dialog
- `Stage` column: dropdown to select source stage
- `Add` button: opens single dialog with fields in order:
  1. Variable Name
  2. Stage
  3. Type
  4. Expression
  5. Preview (read-only, 500ms debounce)
- `Add` → `Apply` / `Cancel` buttons

### 2. Payload

```
───  ← separator line
Payload  ← bold title
Configure payload and detection  ← normal description
Path: [_______________] [Open]
Type: [FIXED ▼]
Detection Rule: [SQL Injection ▼]
```

- Each row: Label left-aligned, fields on same line
- `Path`: text field + `Open` button (opens JFileChooser for .pld files/folders)
- `Type`: JComboBox — FIXED / WORDLIST / VARIABLE_POOL
- `Detection Rule`: JComboBox — SQL Injection / XSS Injection / Log Injection (single-select)

### 3. Variables

```
───  ← separator line
Variables  ← bold title
Define and configure <<VAR>> placeholders  ← normal description
┌── Variable ─┬─ Payload ─┬─ Source/Value ─┬─ Filled ─┐
│ <<HOST>>    │ FIXED     │ target.com      │ ✔         │
│ <<USER>>    │ WORDLIST  │ users.pld       │ ✔         │
│ <<DB>>      │ POOL      │ $db_name        │ ✘         │
└─────────────┴───────────┴─────────────────┴───────────┘
[Edit]  ← left button
```

- Column order: `Variable` | `Payload` | `Source/Value` | `Filled`
- Table height: 200px
- `Edit` button: opens edit dialog with Type dropdown + Value text field + Open button
- Apply / Cancel buttons in dialog

### 4. Encoder Chain

```
───  ← separator line
Encoder Chain  ← bold title
Apply encoding chains to payloads  ← normal description
┌── Order ─┬─ Encoder ──────┐
│ 1        │ URL Encode     │
│ 2        │ Base64 Encode  │
│ 3        │ GZIP Encode    │
└──────────┴────────────────┘
[Add] [Remove] [Clear]  ← left column, vertical, 110x26 buttons
```

- Column order: `Order` | `Encoder`
- Table height: 200px
- `Order` column: fixed width 50-60px
- Available encoders: URL Encode / Base64 Encode / GZIP Encode

### 5. Attack Settings

```
───  ← separator line
Attack Settings  ← bold title
Threads, delays, and retry behavior  ← normal description
Threads:         [5▲▼]
Delay (ms):      [0▲▼]
Sleep After N:   [0▲▼]
Sleep Dur (ms):  [0▲▼]
Max Retries:     [3▲▼]
```

- One config per line
- Label left-aligned, JSpinner right-aligned (90x24)
- JSpinner ranges and step sizes:
  | Field | Range | Step |
  |-------|-------|------|
  | Threads | 1–50 | 1 |
  | Delay (ms) | 0–10000 | 100 |
  | Sleep After N Req | 0–1000 | 1 |
  | Sleep Duration (ms) | 0–60000 | 500 |
  | Max Retries | 0–10 | 1 |

### 6. Start Attack Button

- Bottom-right corner of right panel
- Pushed down by `Box.createVerticalGlue()`
- Red (200,50,10) background, white text, 140x30

---

## Section Separator Spec

```
───  ← JSeparator (HORIZONTAL)
     ← 6px vertical strut
**Title**  ← bold, JLabel
     ← 6px vertical gap (BorderLayout vgap)
Description  ← normal font, JLabel
```

- Max height: 60px
- Title: `deriveFont(Font.BOLD)`, no explicit size
- Description: normal font, inherits system L&F

---

## Section Spacing

- Between sections: 12px top inset on the wrapper panel
- Between title and content within a section: 0px (both in same `wrapSection` container)
- Section wrapper: `BorderLayout.NORTH` = SectionSeparator, `CENTER` = content

---

## UI Style Rules

| Rule | Implementation |
|------|---------------|
| Font size | Inherit BurpSuite L&F, NEVER hardcode point sizes |
| Font bold | Only on section titles via `deriveFont(Font.BOLD)` |
| Labels | Left-aligned (`SwingConstants.LEFT`) |
| Buttons | Left column, vertical `BoxLayout(Y_AXIS)`, equal size 110x26 |
| Input fields | Equal width within group |
| Separators | JSeparator ABOVE each section title |
| Panel borders | Use SectionSeparator, NOT `setBorder(TitledBorder)` |
| Button text | First letter capitalized, spaces between words, no `+`/`-` prefixes |
| Start Attack | Red background `(200,50,10)`, white text |
| Grid layout | GridBagLayout for right panel alignment |

---

## Progress Dialog (Attack Running)

Independent `JDialog` window, one per attack execution.

```
┌─── Attack - Flow 1 ──────────────────────────────────────┐
│                                                           │
│  Flow: Flow 1     Stages: 3     Total: 1000     Threads: 5 │
│                                                           │
│  ████████████████░░░░░░░░░░░░░░░░  450/1000 (45%)        │
│                                                           │
│  ┌──────────┬──────────┬──────────┬──────────┐           │
│  │ Success  │ Failed   │ Confirmed│Suspicious│           │
│  │   320    │   80     │   15     │   35     │           │
│  └──────────┴──────────┴──────────┴──────────┘           │
│                                                           │
│  Elapsed: 01:30    ETA: 02:15    Rate: 5 req/s           │
│                                                           │
│  Current: Stage 2 / Request #45                           │
│                                                           │
│  ┌────────────────────────────────────────────────────┐   │
│  │ #45 [Stage 2] 200 Confirmed Injection               │   │
│  │ #44 [Stage 2] 200 Safe                              │   │
│  │ #43 [Stage 2] 500 Suspected Injection               │   │
│  │ ...                                                 │   │
│  └────────────────────────────────────────────────────┘   │
│                                                           │
├───────────────────────────────────────────────────────────┤
│                                                           │
│        [Pause]      [Stop]      [View Detail]             │
│                                                           │
│        (equal-width buttons, centered)                    │
└───────────────────────────────────────────────────────────┘
```

### Progress Dialog Rules

| Item | Spec |
|------|------|
| Window type | `JDialog`, non-modal |
| Title | `Attack - {Flow Name}` |
| Size | 500 × 350 |
| Progress bar | `JProgressBar`, string-painted, max=total requests |
| Stats line | `Completed: {n}/{total} \| Confirmed: {n} \| Suspected: {n} \| Failed: {n} \| Safe: {n}` |
| Timing | `Elapsed: MM:SS \| ETA: MM:SS \| Rate: X req/s` |
| Log area | `JTextArea`, monospaced, read-only, 8 rows |
| Buttons | `Pause` / `Stop` / `View Detail` — equal width, centered |
| Pause toggle | Button text switches between `Pause` and `Resume` |
| View Detail | Disabled during attack, enabled on complete |
| On complete | Progress bar shows "Complete", Pause/Stop disabled |
| On error | Progress bar shows "Error", log appended |
| Font | Inherit BurpSuite L&F, log area monospaced with system size |

---

## Detail Dialog (View Results)

Independent `JDialog` window, one per attack (1:1 with ProgressDialog). Reuses same window on multiple clicks.

```
┌─── Detail - Flow 1 ──────────────────────────────────────────────────────────┐
│ Filter: [All ▼] [🔴 Confirmed] [🟡 Suspected] [⬜ Failed] [🟢 Safe]          │
├──────────────────────────────────────────────────────────────────────────────┤
│ #  │Stg│ Variables            │Stat│ Length│ Time │ Result                   │
│────│───│──────────────────────│────│───────│──────│──────────────────────────│
│ 1  │ 1 │ user=admin, pwd=123 │200 │ 1234  │ 85ms │ 🔴 Confirmed Injection    │
│ 2  │ 1 │ user=test, pwd=test │200 │ 1024  │ 92ms │ 🟢 Safe                   │
│ 3  │ 2 │ token=abc123        │500 │ 567   │ 45ms │ 🟡 Suspected Injection    │
│ 4  │ 2 │ token=xyz789        │ -  │ -     │  -   │ ⬜ Request Failed          │
│────│───│──────────────────────│────│───────│──────│──────────────────────────│
├──────────────────────────────────────────────────────────────────────────────┤
│ Stage Chain (选中 #1)                                                        │
│ ┌──────┬────────────────┬──────┬──────┬──────┐                              │
│ │Stage │ Request        │Status│Length│Time  │                              │
│ ├──────┼────────────────┼──────┼──────┼──────┤                              │
│ │  1   │ POST /login    │ 200  │ 1234 │ 85ms │  ← 点击展开                   │
│ │  2   │ GET /api/data  │ 200  │ 567  │ 45ms │                              │
│ └──────┴────────────────┴──────┴──────┴──────┘                              │
│                                                                             │
│ (选中 Stage 1 后展示完整请求/响应)                                            │
│ ┌─ Request ──────────────────┬─ Response ─────────────────┐                 │
│ │ POST /login HTTP/1.1       │ HTTP/1.1 200 OK            │                 │
│ │ Host: target.com           │ Content-Type: json         │                 │
│ │ {"user":"admin' or 1=1--",│ {"token":"abc123"}         │                 │
│ │  "pass":"123"}             │                            │                 │
│ └────────────────────────────┴────────────────────────────┘                 │
│                                                                             │
├──────────────────────────────────────────────────────────────────────────────┤
│ Tab: [Request] [Response] [Diff]                                            │
│                                                                             │
│ Diff tab content:                                                           │
│ ┌── Original Request ───────┬── Modified Request ──────────┐                │
│ │ POST /login               │ POST /login                  │                │
│ │ user=<<USER>>             │ user=admin' or 1=1--         │                │
│ │ pass=<<PASS>>             │ pass=123                     │                │
│ ├───────────────────────────┼──────────────────────────────┤                │
│ │ HTTP/1.1 200 OK           │ HTTP/1.1 500 Internal Error  │                │
│ │ {"status":"ok"}           │ {"error":"SQL syntax..."}    │                │
│ └───────────────────────────┴──────────────────────────────┘                │
│                                                                             │
├──────────────────────────────────────────────────────────────────────────────┤
│ Variables: user=admin, pwd=123, token=abc123                                 │
└──────────────────────────────────────────────────────────────────────────────┘
```

### Detail Dialog Rules

| Item | Spec |
|------|------|
| Window type | `JDialog`, non-modal |
| Title | `Detail - {Flow Name}` |
| Size | 950 × 700 |
| Result table | Color-coded rows by detection result |
| Result columns | `#`, `Stage`, `Variables`, `Status`, `Length`, `Time`, `Result` |
| Row height | 24px |
| Sorting | Auto-sort enabled (`setAutoCreateRowSorter`) |
| Filter | Filter buttons for each result type (optional) |
| Stage overview | Left panel showing all stages in selected chain |
| Request/Response | Monospaced text area, read-only |
| Diff tab | Side-by-side JSplitPane: Original(left) vs Modified(right) |
| Baseline data | From `Stage.rawRequest` / `Stage.rawResponse` (proxy history) |
| Status bar | Shows resolved variables for selected row |

### Color Coding

| Result | Background | Foreground |
|--------|-----------|------------|
| 🔴 Confirmed Injection | `(255, 80, 80)` | White |
| 🟡 Suspected Injection | `(255, 200, 50)` | Black |
| ⬜ Request Failed | `(180, 180, 180)` | Black |
| 🟢 Safe | `(100, 220, 100)` | Black |

### Interaction Flow

```
Configuration Tab → [Start Attack]
  │
  ├─→ ProgressDialog opens (attack runs)
  │     ├─ [Pause] → executor.pause()
  │     ├─ [Resume] → executor.resume()
  │     ├─ [Stop] → executor.stop()
  │     └─ [View Detail] → DetailDialog opens (disabled until complete)
  │
  └─→ DetailDialog opens
        ├─ Select result row → shows stage chain + request/response
        ├─ Select stage in overview → shows full request/response
        └─ Diff tab → side-by-side original vs modified comparison
```
