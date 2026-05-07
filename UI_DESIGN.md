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

## Attack Dialog (Progress + Detail Combined)

Single `JDialog` window, one per attack execution. Contains both real-time progress display and the results detail table.

```
┌─── Attack - Flow 1 ──────────────────────────────────────────────────────────┐
│                                                                             │
│  Flow: Flow 1     Stages: 3     Total: 1000     Threads: 5                 │
│                                                                             │
│  ████████████████░░░░░░░░░░░░░░░░░░░░  450/1000 (45%)                      │
│                                                                             │
│  ┌──────────┬──────────┬──────────┬──────────┐                             │
│  │ Success  │ Failed   │ Confirmed│Suspicious│                             │
│  │   320    │   80     │   15     │   35     │                             │
│  └──────────┴──────────┴──────────┴──────────┘                             │
│                                                                             │
│  Elapsed: 01:30    ETA: 02:15    Rate: 5 req/s                             │
│                                                                             │
│  Tab: [Results] [Detail]                                                    │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│  Results tab:                                                               │
│  ┌─# ┬─Stg┬── Variables ─────┬─ Stat ┬─ Length ┬─ Time ─┬─ Result ────────┐│
│  ├───┼────┼──────────────────┼───────┼─────────┼────────┼─────────────────┤│
│  │ 1 │ 1  │ user=admin, pwd= │ 200   │ 1234    │ 85ms   │ 🔴 Confirmed   ││
│  │ 2 │ 1  │ user=test, pwd=  │ 200   │ 1024    │ 92ms   │ 🟢 Safe        ││
│  │ 3 │ 2  │ token=abc123     │ 500   │ 567     │ 45ms   │ 🟡 Suspected   ││
│  │ 4 │ 2  │ token=xyz789     │ -     │ -       │ -      │ ⬜ Failed       ││
│  └───┴────┴──────────────────┴───────┴─────────┴────────┴─────────────────┘│
│                                                                             │
│  Detail tab (选中 #1 后):                                                   │
│  ┌──────┬─────────────┬──────┬──────┬──────┐                                │
│  │Stage │ Request     │Status│Length│Time  │                                │
│  ├──────┼─────────────┼──────┼──────┼──────┤                                │
│  │  S1  │ POST /login │ 200  │ 1234 │ 85ms │                                │
│  │  S2  │ GET /data   │ 200  │ 567  │ 45ms │                                │
│  └──────┴─────────────┴──────┴──────┴──────┘                                │
│                                                                             │
│  Sub-tab: [Request] [Response] [Diff]                                       │
│  ┌── Original ────────────┬── Modified ──────────────┐                      │
│  │ POST /login            │ POST /login              │                      │
│  │ user=<<USER>>          │ user=admin' or 1=1--     │                      │
│  │ pass=<<PASS>>          │ pass=123                 │                      │
│  ├────────────────────────┼──────────────────────────┤                      │
│  │ HTTP/1.1 200 OK        │ HTTP/1.1 500 Error       │                      │
│  │ {"status":"ok"}        │ {"error":"SQL syntax..."}│                      │
│  └────────────────────────┴──────────────────────────┘                      │
│                                                                             │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│              [Pause]      [Stop]                                            │
│                                                                             │
│              (equal-width buttons, centered)                                │
└─────────────────────────────────────────────────────────────────────────────┘
```

### Layout Structure

```
AttackDialog (JDialog, 950×700)
├── NORTH: Progress panel
│   ├── Flow info line (name / stages / total / threads)
│   ├── JProgressBar
│   ├── Stats panel (Success / Failed / Confirmed / Suspicious)
│   └── Timing line (Elapsed / ETA / Rate)
├── CENTER: JTabbedPane
│   ├── "Results" tab: JTable (color-coded rows)
│   └── "Detail" tab:
│       ├── Stage overview table
│       └── Sub-tab: [Request] [Response] [Diff]
│           ├── Request: monospaced read-only area
│           ├── Response: monospaced read-only area
│           └── Diff: original vs modified side-by-side
└── SOUTH: Control buttons
    └── [Pause] [Stop] (equal width, centered)
```

### Interaction

| Trigger | Action |
|---------|--------|
| Open | Created when attack starts, self-closes when user closes |
| Attack running | Progress updates in real-time, results rows appended live |
| Pause/Resume | Button text toggles, animation pauses |
| Stop | Attack stops, progress shows "Stopped" |
| Attack complete | Progress bar shows "Complete", buttons disabled |
| Select result row | "Detail" tab populates with stage chain + request/response |
| Switch to Detail tab | Shows the selected result's stage overview and diff |
| Font | Inherits BurpSuite L&F; monospaced areas use system size |

### Color Coding

| Result | Background | Foreground |
|--------|-----------|------------|
| 🔴 Confirmed Injection | `(255, 80, 80)` | White |
| 🟡 Suspected Injection | `(255, 200, 50)` | Black |
| ⬜ Request Failed | `(180, 180, 180)` | Black |
| 🟢 Safe | `(100, 220, 100)` | Black |
