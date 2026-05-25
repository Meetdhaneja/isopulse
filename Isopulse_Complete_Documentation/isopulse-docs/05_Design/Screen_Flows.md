# Isopulse — Screen Flows

> All screens, navigation paths, and UI states for V1.

---

## Screen Inventory

| Screen | Route | When Shown |
|---|---|---|
| Splash | `splash` | App open — always |
| Onboarding Welcome | `onboarding/welcome` | First launch only |
| Onboarding Why | `onboarding/why` | First launch only |
| Onboarding Disclaimer | `onboarding/disclaimer` | First launch only |
| Onboarding Health Connect | `onboarding/health` | First launch only |
| Onboarding Notifications | `onboarding/notifications` | First launch only |
| Onboarding Battery | `onboarding/battery` | First launch only |
| Onboarding Launch | `onboarding/launch` | First launch only |
| Home | `home` | Main screen |
| Settings | `settings` | From Home |
| Health Permissions Detail | `settings/health` | From Settings |
| Privacy Policy | `settings/privacy` | From Settings |
| Delete Data Confirmation | `settings/delete` | From Settings |

---

## Navigation Map

```
Splash
  ├── [onboarding not done] → Onboarding Welcome
  └── [onboarding done]     → Home

Onboarding Welcome → Onboarding Why
Onboarding Why → Onboarding Disclaimer
Onboarding Disclaimer
  ├── [accepted] → Onboarding Health Connect
  └── [not accepted] → Cannot proceed (button disabled)

Onboarding Health Connect
  ├── [permissions granted] → Onboarding Notifications
  ├── [permissions denied]  → Onboarding Notifications (degraded)
  └── [Health Connect not installed] → Install prompt → return here

Onboarding Notifications
  ├── [granted] → Onboarding Battery
  └── [denied]  → Onboarding Battery (degraded — notification shown in settings)

Onboarding Battery
  └── [dismissed / completed] → Onboarding Launch

Onboarding Launch → Home (onboarding marked complete)

Home
  └── Settings icon → Settings

Settings
  ├── Health Connect permissions → Health Permissions Detail
  ├── Privacy policy → Privacy Policy
  └── Delete data → Delete Data Confirmation

Delete Data Confirmation
  ├── [confirmed] → Settings (data wiped)
  └── [cancelled] → Settings
```

---

## Screen Specifications

---

### Splash Screen

**Purpose:** Brief branded moment while app initialises.

**Duration:** 800ms minimum (wait for ViewModel init)

**Logic:**
```
Check: medicalDisclaimerAccepted && onboardingCompleted
  → false: navigate to Onboarding Welcome
  → true:  navigate to Home
```

**Content:**
- Isopulse logo / wordmark, centered
- No loading spinner (too short)
- Background: brand colour

---

### Home Screen

**Purpose:** The main dashboard. Shows recovery status and latest vitals.

**Layout (top to bottom):**

```
┌─────────────────────────────────┐
│  [Header: "Isopulse" wordmark]  │  ← Top bar, settings icon right
├─────────────────────────────────┤
│                                 │
│   [Recovery Status Card]        │  ← State label + colour indicator
│   STABLE                        │
│   "Recovery's looking steady."  │  ← Insight message
│                                 │
├─────────────────────────────────┤
│   [Vitals Row]                  │
│   ❤️ 72 bpm  💤 7h Good  👟 8,420 │
│   🫁 98% SpO2 (if available)    │
├─────────────────────────────────┤
│   [Guardian Moment Card]        │  ← Only shown if triggered
│   "Nice consistency 👏"         │
│   "Recovery steady all week."   │
├─────────────────────────────────┤
│   Last updated: 10 minutes ago  │  ← Timestamp + refresh icon
└─────────────────────────────────┘
```

**States:**

| State | Display |
|---|---|
| Loading | Skeleton shimmer on all cards |
| Has data | Full recovery card + vitals |
| No data yet | "Waiting for your wearable to sync" message |
| Permissions denied | "Connect Health Connect" call to action |
| Guardian Moment | Moment card appears below vitals |

**Actions:**
- Tap settings icon → Settings
- Tap refresh icon → trigger manual sync
- Tap Guardian Moment card → mark as shown (card dismisses)
- Tap vitals row items → no action in V1 (future: detail view)

---

### Settings Screen

**Layout:**

```
┌─────────────────────────────────┐
│  [Back arrow]  Settings         │
├─────────────────────────────────┤
│  HEALTH                         │
│  Health Connect permissions  →  │
│  Connected data types        →  │
├─────────────────────────────────┤
│  NOTIFICATIONS                  │
│  Notifications enabled    [ON]  │
│  Notification tone          →   │  (Calm / Friendly / Energetic / Minimal)
│  Sync interval              →   │  (30 min / 1h / 2h)
├─────────────────────────────────┤
│  PREFERENCES                    │
│  Calm Mode                [OFF] │
├─────────────────────────────────┤
│  PRIVACY & DATA                 │
│  Delete all local data      →   │
│  Privacy policy             →   │
│  Medical disclaimer         →   │
├─────────────────────────────────┤
│  ABOUT                          │
│  Version 1.0.0                  │
│  Open-source licences       →   │
└─────────────────────────────────┘
```

---

### Notification Tone Picker (Bottom Sheet)

```
Choose notification tone

○ Calm           Quiet and minimal
● Friendly        Warm and human (default)
○ Energetic       Upbeat and positive
○ Minimal         Plain text, no emoji

[Save]
```

---

### Delete Data Confirmation (Dialog)

```
Delete all data?

This will permanently remove all health readings,
recovery history, and Guardian Moments stored
on this device.

Isopulse will start fresh. This cannot be undone.

[Cancel]    [Delete Everything]
```

---

## UI States — Recovery Status Card

| Recovery State | Background Tint | Label | Indicator |
|---|---|---|---|
| STRONG | Warm amber tint | "Strong" | Solid filled ring |
| STABLE | Calm teal tint | "Stable" | Solid filled ring |
| SLIGHTLY_LOW | Soft blue tint | "A bit low" | Partially filled ring |
| NEEDS_REST | Muted purple tint | "Rest day" | Low fill ring |
| NO_DATA | Neutral grey | "No reading yet" | Empty ring |

**Rules:**
- Ring fill percentage NOT shown numerically
- Colour tint is subtle — not alarming
- Label is large (primary text hierarchy)
- Insight message below label (secondary text hierarchy)

---

## Vitals Row

### Display Rules
- Heart rate: always shown if available — "{bpm} bpm"
- Sleep: shown as "Good / Fair / Poor" — not raw minutes
- Steps: shown as "{count}" with thousands separator — "8,420"
- SpO2: shown as "{value}%" only if device provides it — hidden otherwise
- Respiratory rate: not shown on home screen in V1

### No-Data Handling
- If a metric is unavailable: the slot is hidden entirely
- If all metrics are unavailable: the entire vitals row is hidden
- Minimum: show at least 1 vital or hide the row and show no-data message

---

## Accessibility Requirements

| Element | Requirement |
|---|---|
| Recovery status ring | Content description: "Recovery status: [state]" |
| Vitals icons | Content description per icon (e.g. "Heart rate") |
| Refresh button | Content description: "Refresh health data" |
| Settings icon | Content description: "Open settings" |
| Guardian Moment dismiss | Content description: "Dismiss Guardian Moment" |
| All touch targets | Minimum 48dp × 48dp |
