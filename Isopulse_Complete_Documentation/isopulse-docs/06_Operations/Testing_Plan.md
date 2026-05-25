# Isopulse — Testing Plan

> Complete testing specification for V1. Every scenario, every device, every edge case.

---

## Testing Philosophy

Test on real devices. The Android emulator cannot simulate:
- OEM battery optimisation behaviour
- Health Connect real data sync from wearables
- Foreground service behaviour under OEM-specific memory management
- Notification behaviour differences across Android skins

Every test must be run on a physical device. Emulator is acceptable only for unit tests.

---

## Test Categories

```
1. Unit Tests         — Pure logic, no Android APIs
2. Integration Tests  — Module interaction, Room database
3. Functional Tests   — End-to-end user flows on device
4. OEM Device Tests   — OEM-specific behaviour validation
5. Edge Case Tests    — Boundary conditions and error states
6. Regression Tests   — Run before every APK build
```

---

## 1. Unit Tests

All unit tests are pure Kotlin — no Android context required.

### RecoveryEngine Tests

| Test ID | Scenario | Expected Result |
|---|---|---|
| RE-01 | All 5 signals available, all strong | Score 80–100, state STRONG |
| RE-02 | All 5 signals available, all poor | Score 0–39, state NEEDS_REST |
| RE-03 | SpO2 unavailable — weight redistributed | Score calculated from 4 signals, no penalty |
| RE-04 | Only HR and steps available | Score calculated, state returned |
| RE-05 | Fewer than 2 signals available | State = NO_DATA, no crash |
| RE-06 | Sleep = 8h, HR within baseline, steps balanced | Score >= 75 |
| RE-07 | Sleep < 5h, HR elevated, steps high | Score < 45 |
| RE-08 | Baseline not ready — uses default ranges | Completes without crash, returns valid state |
| RE-09 | Baseline ready — uses personal values | Deviation calculated against personal baseline |
| RE-10 | All inputs null | Returns NO_DATA state, no exception |

### BaselineEngine Tests

| Test ID | Scenario | Expected Result |
|---|---|---|
| BE-01 | < 5 readings for a metric | Metric not included in baseline |
| BE-02 | Exactly 5 readings for a metric | Baseline calculated and stored |
| BE-03 | 30+ readings — only last 7 days used | Old readings excluded from calculation |
| BE-04 | All metrics have 5+ readings | `isBaselineReady()` returns true |
| BE-05 | Average calculation correctness | Verified against known dataset |

### InsightEngine Tests

| Test ID | Scenario | Expected Result |
|---|---|---|
| IE-01 | State STRONG, tone FRIENDLY | Returns message from strong pool |
| IE-02 | State NEEDS_REST, tone CALM | Returns calm-appropriate message |
| IE-03 | Last state LOW, current state STABLE | Returns comeback message |
| IE-04 | State NO_DATA | Returns waiting message |
| IE-05 | All tone modes for all states | No crash, non-empty string returned |

### NotificationPersonalityEngine Tests

| Test ID | Scenario | Expected Result |
|---|---|---|
| NP-01 | Same title as last notification | Different title selected |
| NP-02 | 2 non-silent notifications in 4h window | Third notification suppressed |
| NP-03 | Calm Mode ON, time = 11 PM | Only silent update sent |
| NP-04 | Calm Mode ON, time = 8 AM | Normal notification sent |
| NP-05 | Guardian Moment present | Moment content used for moment notification |

---

## 2. Integration Tests

Run with Android test runner. Use in-memory Room database.

### Database Tests

| Test ID | Scenario | Expected Result |
|---|---|---|
| DB-01 | Insert VitalReading → read latest | Correct reading returned |
| DB-02 | Insert multiple readings → getSince() | Only readings after cutoff returned |
| DB-03 | Delete readings older than 30 days | Old records removed, recent retained |
| DB-04 | Insert RecoveryResult → read latest | Correct result returned |
| DB-05 | Insert GuardianMoment → mark shown | `shownInApp` updated correctly |
| DB-06 | Upsert BaselineMetric | Duplicate metric_name updates, not duplicates |
| DB-07 | UserSettings single-row constraint | Only one settings row exists |
| DB-08 | Room migration (v1 → v2, future test) | No data loss on schema upgrade |

### VitalsRepository Tests

| Test ID | Scenario | Expected Result |
|---|---|---|
| VR-01 | Health Connect returns data | Data saved to Room |
| VR-02 | Health Connect returns empty | No crash, no-data state returned |
| VR-03 | Health Connect throws exception | Error handled, retry triggered |
| VR-04 | `getLatestReading()` Flow | Updates correctly when new data written |

---

## 3. Functional Tests (On-Device)

### 3.1 Installation and Onboarding

| Test ID | Scenario | Expected Result |
|---|---|---|
| FN-01 | Fresh install, open app | Splash → Onboarding Welcome |
| FN-02 | Reinstall after uninstall | Onboarding shown again from start |
| FN-03 | Complete all 7 onboarding steps | Home screen reached, service running |
| FN-04 | Try to skip disclaimer | Continue button disabled; cannot proceed |
| FN-05 | Accept disclaimer | Persisted; not shown again on restart |
| FN-06 | Health Connect installed — grant permissions | Permissions granted, step 5 reached |
| FN-07 | Health Connect installed — deny permissions | Degraded mode; settings link shown |
| FN-08 | Health Connect NOT installed | Install prompt shown |
| FN-09 | Deny notification permission | Warning shown; app continues in degraded mode |
| FN-10 | Battery guide shown — dismiss "later" | Onboarding continues; guide not re-shown automatically |
| FN-11 | Complete onboarding, restart app | Home screen shown directly; no onboarding |

---

### 3.2 Home Screen

| Test ID | Scenario | Expected Result |
|---|---|---|
| FN-20 | Open app with Health Connect data available | Recovery status shown within 5 seconds |
| FN-21 | Open app with no Health Connect data | No-data state shown, no crash |
| FN-22 | Manual refresh | Data refresh triggered, "last updated" timestamp changes |
| FN-23 | Guardian Moment present | Moment card visible on home screen |
| FN-24 | Tap Guardian Moment card | Card dismisses; marked as shown |
| FN-25 | No SpO2 data | SpO2 card hidden entirely |
| FN-26 | No sleep data | Sleep card hidden entirely |
| FN-27 | Recovery state = STRONG | Correct label, colour, and insight message shown |
| FN-28 | Recovery state = NEEDS_REST | Correct label, colour, and insight message shown |
| FN-29 | Navigate to Settings | Settings screen opens |
| FN-30 | Return from Settings | Home screen state preserved |

---

### 3.3 Persistent Notification

| Test ID | Scenario | Expected Result |
|---|---|---|
| FN-40 | Onboarding completed | Notification appears in notification bar |
| FN-41 | Phone restarted | Notification returns within 60 seconds |
| FN-42 | App force-stopped | Notification returns within 60 seconds |
| FN-43 | Notification content — STABLE state | "Steady day" variant shown |
| FN-44 | Notification content — NEEDS_REST state | "Rest day" variant shown |
| FN-45 | Tap notification | Isopulse Home screen opens |
| FN-46 | Swipe to dismiss notification | Cannot be dismissed (ongoing = true) |
| FN-47 | Calm Mode enabled, time = 11 PM | No new non-silent notifications |
| FN-48 | Guardian Moment triggered | Separate moment notification appears |
| FN-49 | Notification present in Wear OS watch | Mirrored notification visible on paired watch |
| FN-50 | Tone = MINIMAL | No emoji in notification |
| FN-51 | Tone = ENERGETIC | Emphasis in notification copy |

---

### 3.4 Settings

| Test ID | Scenario | Expected Result |
|---|---|---|
| FN-60 | Toggle notifications OFF | Notification removed from bar |
| FN-61 | Toggle notifications ON | Notification returns |
| FN-62 | Change tone to CALM | Next notification uses calm copy |
| FN-63 | Change tone to MINIMAL | Next notification has no emoji |
| FN-64 | Enable Calm Mode | Notifications suppressed after 10 PM |
| FN-65 | Change sync interval | WorkManager re-enqueued with new interval |
| FN-66 | Tap "Health Connect permissions" | Health Connect settings opens |
| FN-67 | Tap "Delete all local data" | Confirmation dialog appears |
| FN-68 | Confirm delete | All Room data wiped; home screen shows no-data |
| FN-69 | Cancel delete | No data wiped; settings returns to normal |

---

## 4. OEM Device Tests

Run the full functional test suite on each OEM family. Flag any OEM-specific failures.

### Required Device Families

| Manufacturer | Android Skin | Test Priority |
|---|---|---|
| Samsung Galaxy (mid-range) | One UI | P0 — must pass |
| Xiaomi Redmi (any model) | MIUI | P0 — must pass |
| Realme (any model) | Realme UI / ColorOS | P0 — must pass |
| Vivo (any model) | Funtouch OS | P1 — must pass |
| OnePlus (if available) | OxygenOS | P2 — nice to have |

### OEM-Specific Critical Tests

| Test ID | OEM | Scenario | Expected Result |
|---|---|---|---|
| OEM-01 | Xiaomi | WorkManager job — no Autostart set | May fail — documented; onboarding guide shown |
| OEM-02 | Xiaomi | WorkManager job — Autostart enabled | Job runs every hour reliably |
| OEM-03 | Xiaomi | Phone restart | Foreground service restarts within 2 minutes |
| OEM-04 | Samsung | Battery optimisation — unrestricted | Background sync runs reliably |
| OEM-05 | Samsung | Battery optimisation — restricted | Sync may fail — document behaviour |
| OEM-06 | Realme | Background activity permission — allowed | Sync runs reliably |
| OEM-07 | Vivo | Background Power Management — no restriction | Sync runs reliably |
| OEM-08 | All | Health Connect data sync from companion app | Data appears in Health Connect within 10 min of wearable sync |

---

## 5. Edge Case Tests

| Test ID | Scenario | Expected Result |
|---|---|---|
| EC-01 | Wearable companion app not installed | Health Connect returns no data; no-data state shown |
| EC-02 | Wearable not worn for 24h | No HR / SpO2 data; steps may be present; graceful |
| EC-03 | Health Connect permissions revoked mid-use | App detects missing permissions; prompts re-grant from Settings |
| EC-04 | Device storage full | Room insert fails gracefully; no crash |
| EC-05 | First launch with no wearable connected | No-data state; onboarding completes successfully |
| EC-06 | App used for 30+ days | Retention policy deletes old records; no performance degradation |
| EC-07 | Multiple quick re-opens of app | No duplicate WorkManager jobs enqueued |
| EC-08 | Settings changed rapidly | No race condition; final state is what was last selected |
| EC-09 | Language — non-English device locale | UI renders correctly; no string truncation |
| EC-10 | Large font size (Android accessibility) | UI layout does not break |
| EC-11 | Baseline not ready — score calculated | Graceful fallback to default ranges; no crash |
| EC-12 | SpO2 value = 91% (below 92) | Low score component; no alarm language in notification |
| EC-13 | Notification channel deleted by user | Channel recreated on next service start |

---

## 6. Regression Test Suite

Run before every release build. Minimum set that must pass:

```
FN-01  Fresh install onboarding completes
FN-03  Full onboarding → Home reached
FN-40  Notification appears after onboarding
FN-41  Notification returns after restart
FN-20  Home screen shows data
FN-68  Delete data wipes correctly
EC-01  No crash with no wearable data
OEM-02 Sync works on Xiaomi with Autostart
OEM-04 Sync works on Samsung unrestricted
```

---

## Severity Classification

| Severity | Definition | Must fix before release? |
|---|---|---|
| P0 — Blocker | App crashes or data is lost | Yes — always |
| P1 — Critical | Core feature broken; major OEM fails | Yes — always |
| P2 — High | Feature degraded; workaround exists | Yes for V1 launch |
| P3 — Medium | Minor visual issue; edge case | Nice to have |
| P4 — Low | Cosmetic; copy tweak | Future sprint |

---

## Bug Report Template

```
ID:           BUG-XXX
Severity:     P0 / P1 / P2 / P3 / P4
Device:       [Manufacturer, Model, Android version, OEM skin version]
Steps:        1. ...  2. ...  3. ...
Expected:     [What should happen]
Actual:       [What happens instead]
Reproducible: Always / Sometimes / Once
Screenshot:   [Attach]
Logcat:       [Attach if crash]
```
