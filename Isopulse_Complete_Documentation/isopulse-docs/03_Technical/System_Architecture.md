# Isopulse — System Architecture

> Complete architecture reference: layers, components, data flows, and integration points.

---

## 1. Architecture Overview

Isopulse is a fully offline, single-device Android application. There is no backend, no cloud, no login, and no network dependency in V1. All intelligence runs locally on the user's phone.

```
┌──────────────────────────────────────────┐
│           Wearable Device                │
│   boAt / Noise / Samsung / Mi Band       │
│   (worn by user, collects biometrics)    │
└──────────────────┬───────────────────────┘
                   │  Bluetooth (automatic)
                   ↓
┌──────────────────────────────────────────┐
│         Wearable Companion App           │
│  Samsung Health / Zepp / NoiseFit /      │
│  Mi Fitness / boAt Crest                 │
│  (syncs from wearable to Android)        │
└──────────────────┬───────────────────────┘
                   │  Writes to Health Connect
                   ↓
┌──────────────────────────────────────────┐
│            Health Connect                │
│  (Android's unified health data store)   │
│  User-permissioned, on-device            │
└──────────────────┬───────────────────────┘
                   │  Read (permissioned)
                   ↓
┌──────────────────────────────────────────┐
│             ISOPULSE APP                 │
│                                          │
│  ┌─────────────────────────────────┐     │
│  │         Data Layer              │     │
│  │  HealthConnectManager           │     │
│  │  VitalsRepository               │     │
│  │  Room Database                  │     │
│  │  VitalSyncWorker (WorkManager)  │     │
│  │  GuardianForegroundService      │     │
│  └────────────┬────────────────────┘     │
│               ↓                          │
│  ┌─────────────────────────────────┐     │
│  │         Domain Layer            │     │
│  │  BaselineEngine                 │     │
│  │  RecoveryEngine                 │     │
│  │  InsightEngine                  │     │
│  │  GuardianMomentsEngine          │     │
│  │  NotificationPersonalityEngine  │     │
│  └────────────┬────────────────────┘     │
│               ↓                          │
│  ┌─────────────────────────────────┐     │
│  │       Presentation Layer        │     │
│  │  HomeViewModel                  │     │
│  │  SettingsViewModel              │     │
│  │  Compose UI Screens             │     │
│  └─────────────────────────────────┘     │
│                                          │
└──────────────────┬───────────────────────┘
                   │  Renders
                   ↓
┌──────────────────────────────────────────┐
│            User Surfaces                 │
│  Persistent Notification (primary)       │
│  Home Screen (secondary)                 │
│  Settings Screen                         │
│  Wear OS notification mirror (free)      │
└──────────────────────────────────────────┘
```

---

## 2. Data Flow — Background Sync

The most critical flow. Runs every 30–60 minutes continuously.

```
WorkManager (VitalSyncWorker)
  │
  ├── Check Health Connect availability
  │     └── Not available → log, skip cycle
  │
  ├── Request read: HeartRateRecord (last 24h)
  ├── Request read: StepsRecord (last 24h)
  ├── Request read: OxygenSaturationRecord (last 24h)
  ├── Request read: SleepSessionRecord (last 48h)
  ├── Request read: RestingHeartRateRecord (last 24h)
  │
  ├── VitalsRepository.saveReading(VitalReading)
  │     └── Room: insert into vital_readings
  │
  ├── BaselineEngine.updateBaseline()
  │     └── Room: read last 7 days → compute avg/min/max
  │     └── Room: upsert into baseline_metrics
  │
  ├── RecoveryEngine.calculate(vitals, baseline)
  │     └── Returns RecoveryResult(score, state, reasons)
  │     └── Room: insert into recovery_results
  │
  ├── InsightEngine.getInsight(state)
  │     └── Returns insight string
  │
  ├── GuardianMomentsEngine.check(recentResults)
  │     └── Returns GuardianMoment? (nullable)
  │     └── Room: insert into guardian_moments if triggered
  │
  ├── NotificationPersonalityEngine.compose(result, insight, moment, tone)
  │     └── Returns NotificationContent(title, body, emoji)
  │
  └── NotificationEngine.update(content)
        └── Updates persistent notification silently
        └── Posts Moments notification if new moment triggered
```

---

## 3. Data Flow — App Launch (Returning User)

```
User opens Isopulse
  │
  ├── HomeViewModel init
  │     └── VitalsRepository.getLatestReading() → StateFlow<VitalReading?>
  │     └── VitalsRepository.getLatestRecovery() → StateFlow<RecoveryResult?>
  │     └── GuardianMomentsEngine.getLatestUnshown() → StateFlow<GuardianMoment?>
  │
  ├── HomeScreen (Compose) observes StateFlows
  │     └── RecoveryStatusCard renders state
  │     └── VitalsRow renders latest metrics
  │     └── InsightMessage renders insight
  │     └── GuardianMomentCard renders if present
  │
  └── User closes app → ViewModel cleared → background service continues
```

---

## 4. Data Flow — First Launch

```
App installed and opened
  │
  ├── OnboardingViewModel checks: medicalDisclaimerAccepted?
  │     └── No → start onboarding sequence
  │     └── Yes → skip to HomeScreen
  │
  ├── Onboarding Step 1: Welcome
  ├── Onboarding Step 2: Value proposition
  ├── Onboarding Step 3: Medical disclaimer → user must accept
  │
  ├── Onboarding Step 4: Health Connect
  │     └── Check SDK status
  │     └── Not installed → show install prompt
  │     └── Installed → launch permission activity
  │     └── Permissions granted → continue
  │     └── Permissions denied → show "you can do this later in settings"
  │
  ├── Onboarding Step 5: Notification permission
  │     └── POST_NOTIFICATIONS request (Android 13+)
  │     └── Denied → show warning, continue (degraded mode)
  │
  ├── Onboarding Step 6: Battery optimisation
  │     └── Detect manufacturer
  │     └── Show OEM-specific instructions
  │     └── User dismisses → continue
  │
  ├── Onboarding Step 7: "Start Isopulse"
  │     └── Start GuardianForegroundService
  │     └── Enqueue VitalSyncWorker (periodic)
  │     └── Mark onboarding complete in user_settings
  │
  └── HomeScreen → first data read begins
```

---

## 5. Persistence Architecture

All data is stored locally in a Room database. No cloud, no sync, no backup by default.

```
Room Database: isopulse.db
  │
  ├── vital_readings       ← Raw health readings per sync cycle
  ├── recovery_results     ← Computed recovery scores + states
  ├── guardian_moments     ← Triggered moments + shown status
  ├── baseline_metrics     ← Rolling 7-day personal baseline values
  ├── notification_events  ← History of sent notifications (for fatigue check)
  └── user_settings        ← Single-row settings table
```

Retention policy (V1 default):
- `vital_readings`: keep last 30 days
- `recovery_results`: keep last 30 days
- `guardian_moments`: keep last 90 days
- `baseline_metrics`: keep last 7 days (rolling, always fresh)
- `notification_events`: keep last 7 days

---

## 6. Service Architecture

### GuardianForegroundService

```
onCreate()
  └── Create notification channel
  └── Build initial notification
  └── startForeground(NOTIFICATION_ID, notification)

onStartCommand()
  └── Register BroadcastReceiver for notification updates
  └── Return START_STICKY (restart if killed)

updateNotification(content: NotificationContent)
  └── Build new notification
  └── NotificationManager.notify(NOTIFICATION_ID, notification)

onDestroy()
  └── Unregister receiver
  └── (Service will be restarted by START_STICKY)
```

### BootReceiver

```
onReceive(context, intent)
  └── intent.action == BOOT_COMPLETED
  └── Start GuardianForegroundService
  └── Re-enqueue VitalSyncWorker if not already scheduled
```

---

## 7. Wear OS Mirror Behaviour

Isopulse does not build a native Wear OS app in V1.

Wear OS automatically mirrors persistent notifications from the paired Android phone to the watch notification panel. This means:

```
Isopulse notification on phone
  └── Automatically appears on paired Wear OS watch
  └── User can dismiss, expand, or view from watch
  └── No additional development required
```

For non-Wear OS smartwatches (boAt, Noise, Mi Band), notification mirroring is handled by the companion app (e.g. boAt Crest, NoiseFit) which forwards Android notifications to the band.

---

## 8. Error Handling Strategy

| Scenario | Handling |
|---|---|
| Health Connect not installed | Show install prompt; graceful no-data state |
| Health Connect permissions denied | Show settings deep link; no-data state |
| No data in Health Connect | Show "waiting for sync" state; no crash |
| WorkManager job fails | Retry with exponential backoff |
| Room database read fails | Return null; show no-data state |
| Foreground service killed by OEM | Boot receiver restarts; onboarding battery guide prevents |
| Partial data (only HR, no sleep) | Calculate score from available signals; note missing signals |

---

## 9. Security Architecture

| Area | Approach |
|---|---|
| Data storage | Room database on internal storage — inaccessible to other apps |
| Health data | Read-only access; never written back to Health Connect |
| Network | No network requests in V1 |
| Authentication | None — no login, no accounts |
| Data export | None in V1 |
| Data deletion | Full Room database wipe available in Settings |
| Permissions | Requested at runtime; never assumed |
