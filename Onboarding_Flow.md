# Isopulse — Onboarding Flow

> Complete step-by-step specification for the first launch sequence.

---

## Overview

The onboarding flow is a 7-step sequence that:
1. Explains what Isopulse is and why it exists
2. Obtains informed consent (medical disclaimer)
3. Requests all required permissions
4. Sets up battery optimisation
5. Starts the background service

**Rules:**
- Shown exactly once (first install only)
- Cannot skip the medical disclaimer step
- Permissions can be denied — app handles gracefully
- Battery guide can be dismissed ("I'll do this later")
- Total expected time: 90–120 seconds

---

## Step 1 — Welcome

**Screen name:** `OnboardingWelcomeScreen`

**Content:**
```
[Isopulse logo — large, centered]

Welcome to Isopulse

Feel more in tune with your body —
without stress, charts, or overthinking.

[Button: Get started →]
```

**Actions:**
- "Get started" → Step 2

**Notes:**
- First impression — brand warm and calm
- No permissions requested here
- No data asked here

---

## Step 2 — Why Isopulse Exists

**Screen name:** `OnboardingWhyScreen`

**Content:**
```
[Illustration: phone with simple recovery card]

Your wearable collects health data every day.

Isopulse reads that data and gives you
one simple, honest answer:

"How is your body doing today?"

No charts. No medical complexity.
Just clear, human guidance.

[Button: Sounds good →]
```

**Actions:**
- "Sounds good" → Step 3

---

## Step 3 — Medical Disclaimer

**Screen name:** `OnboardingDisclaimerScreen`

**Content:**
```
Before we continue

Isopulse is not a medical device.

It does not diagnose, treat, cure, or prevent
any disease or medical condition.

The information Isopulse provides is for general
wellness awareness only.

For any health concerns, please consult a
qualified healthcare professional.

[Checkbox: I understand and agree]

[Button: Continue →]  ← Disabled until checkbox ticked
```

**Actions:**
- Checkbox tick + "Continue" → `userSettings.medicalDisclaimerAccepted = true` → Step 4
- "Continue" without checkbox: button remains disabled (no error — just unresponsive)

**Notes:**
- This step cannot be skipped under any circumstances
- Disclaimer acceptance is persisted to `user_settings` table
- App will not function without this acceptance

---

## Step 4 — Health Connect

**Screen name:** `OnboardingHealthConnectScreen`

**Sub-state A — Health Connect installed:**

```
[Health Connect logo]

Connect your health data

Isopulse reads from Health Connect —
Android's secure health data hub.

It will request access to:
  • Heart rate
  • Sleep
  • Steps
  • Blood oxygen (if supported by your device)

Your data never leaves your phone.

[Button: Connect Health Connect →]
```

**Sub-state B — Health Connect not installed:**

```
[Health Connect logo]

Health Connect needed

Isopulse requires Health Connect — a free
Android app from Google.

[Button: Install Health Connect →]  ← Opens Play Store
[Text link: I'll do this later]
```

**Actions (State A):**
- "Connect Health Connect" → Launch `HealthConnectClient.createRequestPermissionsIntent(permissions)`
- On permissions granted → Step 5
- On permissions denied → show gentle message → "You can connect this later in Settings" → Step 5 (degraded)

**Actions (State B):**
- "Install Health Connect" → `Intent` to Play Store Health Connect page
- "I'll do this later" → Step 5 (degraded)

**Notes:**
- Degraded mode: app installs but shows no-data state until permissions granted later
- User can grant permissions anytime from Settings

---

## Step 5 — Notification Permission

**Screen name:** `OnboardingNotificationScreen`

**Content:**
```
[Notification illustration]

Stay informed, effortlessly

Isopulse will show a simple, friendly
notification with your recovery status.

It updates quietly in the background —
no spam, no alarms.

[Button: Enable notifications →]
```

**Actions:**
- "Enable notifications" → `ActivityCompat.requestPermissions(POST_NOTIFICATIONS)` (Android 13+)
- On granted → Step 6
- On denied → show message: "You can enable this later in Settings" → Step 6 (degraded)

**Note:** On Android 12 and below, `POST_NOTIFICATIONS` permission does not exist — skip this step on older versions.

---

## Step 6 — Battery Optimisation Guide

**Screen name:** `OnboardingBatteryScreen`

**Content:**
```
One more thing

For Isopulse to work reliably in the background,
you may need to adjust one battery setting.

[Dynamic content based on detected manufacturer:]
```

**Xiaomi / Redmi:**
```
Go to:
  Security app → Manage apps → Isopulse
  → Set to "No restrictions"

  Also: Settings → Apps → Isopulse
  → Autostart → Enable
```

**Samsung:**
```
Go to:
  Settings → Apps → Isopulse
  → Battery → Unrestricted
```

**Realme / OPPO:**
```
Go to:
  Phone Manager → App Management → Isopulse
  → Allow background activity
```

**Vivo:**
```
Go to:
  Settings → Battery → Background Power Management
  → Isopulse → No restriction
```

**All others (default):**
```
Go to:
  Settings → Apps → Isopulse
  → Battery → Unrestricted
```

**Buttons:**
```
[Button: Done, I've set this up →]
[Text link: I'll do this later →]
```

**Actions:**
- Both → Step 7

**OEM Detection:**
```kotlin
val manufacturer = Build.MANUFACTURER.lowercase()
when {
    manufacturer.contains("xiaomi") || manufacturer.contains("redmi") -> showXiaomiGuide()
    manufacturer.contains("samsung") -> showSamsungGuide()
    manufacturer.contains("realme") || manufacturer.contains("oppo") -> showRealmeGuide()
    manufacturer.contains("vivo") -> showVivoGuide()
    else -> showDefaultGuide()
}
```

---

## Step 7 — Launch

**Screen name:** `OnboardingLaunchScreen`

**Content:**
```
[Animated pulse / heartbeat illustration]

You're all set.

Isopulse is now running quietly in
the background.

Check back anytime — or just glance
at your notifications.

[Button: Open Isopulse →]
```

**Actions:**
- "Open Isopulse" → 
  1. `GuardianForegroundService.start()`
  2. `VitalSyncWorker.enqueue()`
  3. `userSettings.onboardingCompleted = true`
  4. Navigate to `HomeScreen`

---

## Onboarding Completion State Machine

```
medicalDisclaimerAccepted = false → MUST show onboarding
medicalDisclaimerAccepted = true
  AND onboardingCompleted = true  → Skip to Home
  AND onboardingCompleted = false → Edge case — resume onboarding from disclaimer
```

---

## Re-Showing Onboarding (Never)

The onboarding flow is shown exactly once. It is never re-triggered.

If the user denies permissions during onboarding:
- App functions in degraded mode
- Settings screen provides access to re-request permissions
- Home screen shows appropriate call-to-action card

If app is uninstalled and reinstalled:
- Onboarding shown again from the beginning
- All data has been wiped by uninstall
