# Isopulse — Product Requirements Document (PRD)

> **Version:** 1.0  
> **Status:** Approved for V1 Build  
> **Owner:** Product  

---

## 1. Product Vision

Isopulse is not a medical app, not a fitness dashboard, and not a data-heavy tracker.

It is a **quality-first, emotionally intelligent recovery companion** built for Android users who own smart bands or smartwatches and want to feel more in tune with their body — without the complexity, anxiety, or data overload of traditional health apps.

The primary surface is the persistent notification. The app screen is secondary.

---

## 2. Target Users

### Primary

| User Type | Description |
|---|---|
| Smart band owners | Users with boAt, Noise, Realme Band, Mi Band, Samsung Galaxy Watch |
| Students (18–24) | High stress, irregular sleep, aware of health but not obsessive |
| Working professionals (24–35) | Busy, need fast answers, appreciate emotional tone |
| Fitness-aware users | Track activity but not elite athletes |

### Secondary

| User Type | Description |
|---|---|
| Stress and fatigue sufferers | Want to understand why they feel tired |
| Irregular sleepers | Want patterns, not prescriptions |
| Health beginners | First health app; need simplicity above all |

---

## 3. User Problems

These are real, validated problems the product directly solves:

```
1. Too many health numbers — users feel overwhelmed, not informed
2. Confusing dashboards — most users cannot interpret their own data
3. Stressful health alerts — apps create anxiety instead of calm
4. No emotional support — all data, zero empathy
5. No simple explanation — users get numbers without context
6. No personal baseline — comparisons are against population averages, not the individual
7. Apps feel robotic — cold, clinical, disconnected from how users actually feel
```

---

## 4. V1 Feature Scope

### Must-Have Features (Launch Blockers)

| Feature | Description |
|---|---|
| Onboarding flow | 7-step first launch sequence |
| Health Connect permission | Read access to health data |
| Notification permission | Required for persistent notification |
| Battery optimisation guide | Critical for background reliability on Indian OEMs |
| Heart rate reading | Primary recovery signal |
| Steps reading | Activity load signal |
| SpO2 reading | Wellness signal (if device supports) |
| Sleep session reading | Sleep quality signal (if device supports) |
| Recovery score | Local calculation using weighted formula |
| Emotional insight message | Simple, friendly, personalised text |
| Persistent notification | The core product surface |
| Home screen | Recovery status + vitals display |
| Settings screen | Permissions, preferences, data deletion |
| Local Room database | All data stored locally |
| Medical disclaimer | Legal and ethical requirement |

---

### Should-Have Features (V1 Nice-to-Have)

| Feature | Description |
|---|---|
| Guardian Moments | Small wins / positive pattern recognition |
| Manual data refresh | Pull-to-refresh on Home screen |
| 7-day history | Simple history view, no charts |
| Notification tone mode | Calm / Friendly / Energetic / Minimal |
| Delete local data | Privacy — user can wipe all data |

---

### Not in V1

| Feature | Reason Deferred |
|---|---|
| AI chatbot | Requires backend, adds complexity |
| Backend / cloud sync | Intentionally offline-first for V1 |
| Login / signup | No backend = no need |
| Payment / subscriptions | Deferred to V2 |
| Doctor consultation | Out of product scope |
| Social feed | Not aligned with core philosophy |
| Leaderboards | Anti-philosophy (comparison = anxiety) |
| Native Wear OS app | Wear OS mirrors notification automatically |
| Bluetooth direct watch connection | Health Connect handles this layer |
| Advanced ML on-device | Overkill for V1; simple formula is sufficient |
| Complex charts | Anti-philosophy |

---

## 5. Core User Journeys

### 5.1 First-Time User Journey

```
Step 1  →  Install Isopulse from Play Store
Step 2  →  Splash screen
Step 3  →  Welcome screen — what Isopulse does
Step 4  →  Why it exists — the emotional value prop
Step 5  →  Medical disclaimer — accept to continue
Step 6  →  Health Connect explanation — what will be read and why
Step 7  →  Health Connect permission grant
Step 8  →  Notification permission grant
Step 9  →  Battery optimisation guidance (per OEM)
Step 10 →  "Start Isopulse" — background service begins
Step 11 →  Home screen — first recovery reading appears
Step 12 →  Persistent notification active
```

---

### 5.2 Returning User Journey

```
User opens app
  →  Home screen loads with today's recovery
  →  Recovery state shown (Strong / Stable / Slightly Low / Needs Rest)
  →  Short friendly insight shown
  →  Latest vitals displayed (HR, Sleep, Steps, SpO2)
  →  Guardian Moment shown if triggered
  →  User closes app and continues their day
```

---

### 5.3 Notification-Only Journey (Most Common)

```
User receives background notification update
  →  Glances at notification bar
  →  Reads two-line status in under 3 seconds
  →  Knows how their body is today
  →  Does not open the app
  →  Continues with their day
```

This is the most important journey. It must work perfectly.

---

## 6. Acceptance Criteria

| Criterion | Pass Condition |
|---|---|
| Health Connect permission | Granted without user confusion |
| Notification permission | Granted; notification appears within 60 seconds |
| Recovery score | Calculated and displayed on first valid data read |
| Persistent notification | Stays alive across phone restart |
| Battery-optimised OEMs | Background sync continues on Xiaomi/Realme/Vivo/Oppo |
| Medical disclaimer | Shown and accepted before any data access |
| No-data state | Handled gracefully; no crash or blank screen |
| Data deletion | All local data wiped successfully from settings |
| Offline function | Full app function without internet |

---

## 7. Non-Functional Requirements

| Requirement | Specification |
|---|---|
| Platform | Android 8.0+ (API 26+) |
| Health Connect min. | Health Connect 1.0+ |
| Target SDK | Android 14 (API 34) |
| Offline operation | 100% — no network required |
| Data storage | Local only — Room database |
| Background sync interval | Every 30–60 minutes (configurable) |
| Notification latency | < 60 seconds from data change to notification update |
| App size | Under 25 MB APK |
| Crash rate | < 0.1% session crash rate |
| Cold start time | < 1.5 seconds to Home screen |

---

## 8. Constraints

- No backend in V1 — all logic is on-device
- No login — no user accounts
- Health Connect is required — the app cannot function without it
- Wearable companion apps must be installed and syncing to Health Connect separately (e.g. Samsung Health, Zepp, NoiseFit)
- Isopulse does not connect directly to wearables via Bluetooth

---

## 9. Dependencies

| Dependency | Owner | Risk |
|---|---|---|
| Health Connect | Google (Android platform) | Medium — must handle "not installed" case |
| Wearable companion app | User's device | High — if not syncing, no data |
| OEM battery optimisation | Device manufacturer | High — must guide user in onboarding |
| WorkManager | Android Jetpack | Low — mature, stable library |

---

## 10. Open Questions (Pre-Build)

| Question | Owner | Priority |
|---|---|---|
| What is the minimum data threshold for a valid recovery score? | Engineering | High |
| Which OEMs need special battery guide steps? | QA | High |
| What is the default tone mode? | Design | Medium |
| Should Guardian Moments be opt-in or default-on? | Product | Medium |
| What is the data retention period for local readings? | Engineering | Low |
