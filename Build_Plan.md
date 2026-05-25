# Isopulse — 4-Week Build Plan

> Sprint-by-sprint delivery plan from zero to demo-ready APK.

---

## Build Philosophy

Build in layers. Each week delivers a working, testable product — not a half-built skeleton.

```
Week 1: Product looks real (fake data)
Week 2: Product works with real health data
Week 3: Product is intelligent (recovery engine + notifications)
Week 4: Product is shippable (polish, onboarding, testing)
```

---

## Week 1 — Product Shell

**Goal:** A working Android app that looks and feels like the real Isopulse, powered entirely by fake/hardcoded data.

**Why:** Building UI first means stakeholders and testers can give feedback on feel and tone before the backend complexity begins. It also forces all design decisions to be made early.

### Deliverables

| Task | Description |
|---|---|
| Project setup | New Android project, Kotlin, Compose, Hilt, Room wired up |
| Navigation | Jetpack Compose Navigation — all routes defined |
| Splash screen | Brand splash with routing logic |
| Home screen | Full layout with hardcoded STABLE recovery state |
| Recovery status card | Coloured indicator, state label, insight message |
| Vitals row | Hardcoded HR / Sleep / Steps cards |
| Persistent notification | Foreground service posting fake data notification |
| Guardian Moments card | Hardcoded example moment visible on Home |
| Settings screen | Full layout, all toggles — non-functional but visibly correct |
| Notification channels | Both channels created, notification posts correctly |
| Theme | Brand colours, typography, spacing system defined |

### Definition of Done
```
✓ App launches on real Android device
✓ Home screen shows fake recovery status
✓ Persistent notification visible in notification bar
✓ Notification survives phone restart
✓ Settings screen navigates and displays
✓ All UI states visible (Strong / Stable / Low / Needs Rest / No Data)
```

---

## Week 2 — Health Connect Integration

**Goal:** Replace all fake data with real health data from Health Connect.

### Deliverables

| Task | Description |
|---|---|
| Health Connect SDK | Dependency added, `HealthConnectManager` built |
| Availability check | Handle: installed / not installed / needs update |
| Health Connect permission flow | `HealthConnectManager.hasPermissions()` + request |
| Read heart rate | `HeartRateRecord` — last 24h |
| Read steps | `StepsRecord` — last 24h |
| Read SpO2 | `OxygenSaturationRecord` — last 24h (optional) |
| Read sleep | `SleepSessionRecord` — last 48h (optional) |
| Read resting HR | `RestingHeartRateRecord` — last 24h (optional) |
| VitalsRepository | Reads from Health Connect, saves to Room |
| Room database | All 6 tables created with proper migrations |
| VitalSyncWorker | Periodic WorkManager job — reads and saves data |
| HomeViewModel | Observes Room, exposes real data to Home screen |
| No-data handling | All empty/null states handled gracefully in UI |
| Permission denied handling | Settings deep link, no-data state |

### Definition of Done
```
✓ App reads real heart rate from Health Connect
✓ App reads real sleep data (if device supports)
✓ App reads real steps
✓ Data persists in Room across app restarts
✓ No crash when any single data type is unavailable
✓ Notification updates with real HR and sleep data
✓ WorkManager job continues after phone restart
```

---

## Week 3 — Intelligence Layer

**Goal:** Build all domain logic — recovery engine, baseline, insights, Guardian Moments, notification personality.

### Deliverables

| Task | Description |
|---|---|
| BaselineEngine | Rolling 7-day personal baseline per metric |
| RecoveryEngine | Weighted 5-signal recovery score calculation |
| Score-to-state mapping | STRONG / STABLE / SLIGHTLY_LOW / NEEDS_REST |
| NO_DATA handling | Graceful degradation when < 2 signals available |
| InsightEngine | Message bank per state + tone + comeback detection |
| GuardianMomentsEngine | All 5 pattern detectors implemented |
| NotificationPersonalityEngine | Tone, emoji, anti-repetition, fatigue check |
| Full sync pipeline | WorkManager → engines → Room → notification |
| Calm Mode | Post-10PM notification suppression |
| Tone settings | Settings connected to NotificationPersonalityEngine |
| SettingsViewModel | All settings persist and take effect |
| Unit tests | RecoveryEngine and BaselineEngine fully tested |

### Definition of Done
```
✓ Recovery score changes meaningfully with different health data
✓ Notification phrases change based on recovery state
✓ Personal baseline activates after 7+ days of data
✓ Guardian Moments trigger on real patterns
✓ Tone settings change notification copy in real time
✓ Calm Mode suppresses non-status notifications after 10 PM
✓ RecoveryEngine has >90% unit test coverage
```

---

## Week 4 — Polish, Onboarding, Testing

**Goal:** Production-quality onboarding, visual polish, bug fixes, and a shippable APK.

### Deliverables

| Task | Description |
|---|---|
| Onboarding flow | All 7 steps implemented and connected |
| OEM battery guide | Manufacturer detection + per-OEM instructions |
| Boot receiver | App restarts correctly after phone reboot |
| Medical disclaimer | Gate enforced; stored in Room |
| Settings — delete data | Full wipe with confirmation dialog |
| Visual polish | Final colours, typography, spacing, animations |
| Loading/skeleton states | Shimmer on all loading states |
| Empty states | All no-data states designed and implemented |
| Accessibility pass | Content descriptions, touch targets, contrast |
| OEM device testing | Samsung, Xiaomi, Realme, Vivo |
| Edge case testing | See Testing Plan |
| Bug fixes | All P1/P2 bugs resolved |
| APK build | Release-signed APK generated |
| Demo video | Screen recording showing full user journey |
| Internal beta | Distributed to testers via direct APK or Firebase App Distribution |

### Definition of Done
```
✓ Onboarding completes without crash on all 4 OEM families
✓ App functions correctly after phone restart on all devices
✓ Health Connect permission flow works on all 4 OEM families
✓ No P1 crashes in 2-hour test session
✓ Demo video recorded showing install → notification → home screen
✓ Signed APK build succeeds
```

---

## Risk Register

| Risk | Probability | Impact | Mitigation |
|---|---|---|---|
| Health Connect not syncing on specific OEM | High | High | Test early in Week 2; OEM-specific guide in onboarding |
| WorkManager killed by OEM battery saver | High | High | Battery optimisation guide; test on each OEM in Week 4 |
| Foreground service stopped on Xiaomi MIUI | High | High | Autostart requirement documented; tested Week 4 |
| Sleep data not available on device | Medium | Medium | Optional signal; score calculated without it |
| SpO2 not available on device | Medium | Low | Optional signal; graceful hide |
| Room migration error after schema change | Low | High | Export schema from Day 1; test migrations |
| Notification not appearing on some devices | Medium | High | Channel setup tested on all 4 OEM families |

---

## Daily Rhythm (Recommended)

```
Morning   →  Build features (2–3 hours focused work)
Afternoon →  Test on real device (30–60 min)
Evening   →  Review against spec + plan next session
```

Never skip the device test. The simulator does not catch OEM issues.

---

## Milestone Summary

| Milestone | Date | Deliverable |
|---|---|---|
| M1 | End of Week 1 | Working product shell with fake data |
| M2 | End of Week 2 | Real Health Connect data flowing |
| M3 | End of Week 3 | Full intelligence and notification engine |
| M4 | End of Week 4 | Production APK + demo video |
