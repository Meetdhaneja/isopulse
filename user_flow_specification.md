# Isopulse V1 Clickable User Flow & UX Behavior Specification

This document outlines the interactive screen-by-screen user journeys, transition states, and navigation trees implemented within the **Isopulse V1** prototype. It covers standard onboarding progression, setting routes, granular data management, and intentional edge-case degraded flows.

---

## 1. Master Routing & Backstack Map

Isopulse controls screen routing safely using state-driven navigation (`AppScreen` states stacked inside the master Composable). System hardware back gestures are intercepted by Jetpack's `BackHandler` on all sub-screens to ensure natural navigation without accidental app exits.

```
[ Splash Screen ] ──(Auto-advance after 2000ms)──> [ Onboarding Welcome ]
                                                           │
 [ Home Screen ] <── [ Setup Complete ] <── [ Battery Guide ] <── [ Notification Perm. ] <── [ Health Connect Perm. ] <── [ Medical Disclaimer ] <── [ Why Isopulse ]
       │
      ├──> [ Settings Screen ] ──> [ Privacy & Data Screen ] ──> [ Delete Local Data Confirmation ]
      │
      └──> [ Health Permission Details ]
```

---

## 2. Onboarding User Flow (Screen-by-Screen UX)

### Screen 1: Splash (`AppScreen.SPLASH`)
*   **Visual Elements**: Dynamic glowing breathing core fades in at the center of the dark slate background.
*   **UX Action**: None (Autonomous).
*   **Next step**: After `2000ms` of breathing, the screen fades out, and the onboarding welcome screen glides up.

### Screen 2: Onboarding Welcome (`AppScreen.ONBOARD_WELCOME`)
*   **Visual Elements**: Warm greetings "Hello, clear mornings 👋" with a slow-breathing emerald circle aura.
*   **Primary Action**: User taps **"Step inside"**.
*   **Navigation**: Advances to **Why Isopulse Exists**.
*   **System Back Button**: Disabled (prevents dropping out to a black screen).

### Screen 3: Why Isopulse Exists (`AppScreen.ONBOARD_WHY`)
*   **Visual Elements**: Animated timeline transition from chaotic peaks to a smooth sinus wave.
*   **Primary Action**: User taps **"Let's do this"** (goes forward to Disclaimer).
*   **Secondary Action**: User taps **"Go back"** (returns to Welcome screen).
*   **System Back Button**: Returns user to **Welcome**.

### Screen 4: Medical Disclaimer (`AppScreen.ONBOARD_DISCLAIMER`)
*   **Visual Elements**: Glow-bordered safety shield icon. A non-negotiable acceptance checkbox next to: *"I understand that Isopulse does not provide clinical diagnoses or medical advice."*
*   **Unskippable Guard**: The **"I understand and agree"** button starts in an inactive, grayed-out state. It lights up in bright emerald ONLY once the checkbox is explicitly checked.
*   **Primary Action**: User checks box and clicks the active primary button.
*   **Navigation**: Advances to **Health Connect Explanation**.
*   **System Back Button**: Returns user to **Why Isopulse**.

### Screen 5: Health Connect Explanation (`AppScreen.ONBOARD_HEALTH`)
*   **Visual Elements**: Intersecting twin orbital rings symbolizing the safe Google data exchange pipe.
*   **Standard Path**:
    *   *Action*: User taps **"Link your wearable"**.
    *   *Simulation*: Shows a native Android modal overlay requesting permissions.
    *   *Choice A*: Grant permissions.
        *   **State Update**: Sets `healthConnectGranted = true`.
        *   **Navigation**: Moves to **Notification Permission**.
    *   *Choice B (Degraded State)*: Deny permissions.
        *   **UX Behavior**: Opens the **Permission Denied State** overlay immediately, showing: *"Connection needs a nod 👍 | Skip for now or let us enable it later in settings so we can show your daily battery curves."*
        *   **Primary Button**: Re-attempt permissions (opens native simulation overlay).
        *   **Secondary Button**: **"Continue to Home with No Data"** (sets `currentScreen = AppScreen.HOME`, bypassing the remaining onboarding steps to respect user freedom instantly).
*   **Secondary Action**: User taps **"Skip for now"**.
    *   *Alternative Path*: Skips directly to the **Home Screen** immediately. When home loads, the central Orb operates in **NO_DATA mode** (Category 7), prompting the user with a friendly, interactive card to sync.
*   **System Back Button**: Returns user to **Medical Disclaimer**.

### Screen 6: Notification Permission Explanation (`AppScreen.ONBOARD_NOTIF`)
*   **Visual Elements**: Minimalist golden alarm bell floating against a dark velvet background.
*   **Standard Path**:
    *   *Action*: User taps **"Let's have it"**.
    *   *Simulation*: Triggers simulated Android system prompt.
    *   *Outcome A (Granted)*: Sets `notificationPermissionGranted = true` and advances to **Battery Guide**.
    *   *Outcome B (Denied)*: Displays inline toast with comforting microcopy: *"Silent mode active 🤫 | No problem! You can check your stats inside the app whenever you feel like looking."*
        *   **UX Behavior**: Swaps UI instantly to continue to **Battery Guide**.
*   **Secondary Action**: User taps **"Keep it silent"**.
    *   *Action*: Bypasses the request, leaving `notificationPermissionGranted = false`, and advances to **Battery Guide**.
*   **System Back Button**: Returns user to **Health Connect Explanation**.

### Screen 7: Battery Optimization Guide (`AppScreen.ONBOARD_BATTERY`)
*   **Visual Elements**: Sleek empty vector battery shape slowly filling with cozy warm green liquid.
*   **Primary Action**: User clicks **"Keep active"**.
    *   *Outcome*: Simulates OS prompt, sets `batteryOptimisationBypassed = true`, and advances to **Setup Complete**.
*   **Secondary Action**: User clicks **"Maybe later"** (bypasses step, continues to **Setup Complete** leaving optimization status untouched).
*   **System Back Button**: Returns user to **Notification Permission**.

### Screen 8: Setup Complete (`AppScreen.ONBOARD_LAUNCH`)
*   **Visual Elements**: Celebratory ring burst with soft emerald green particle sparks shooting from the center.
*   **Primary Action**: User clicks **"Enter Dashboard"**.
*   **Navigation**: Master state updates `currentScreen = AppScreen.HOME` with a sleek fade-transition.
*   **System Back Button**: Returns user to **Battery Guide**.

---

## 3. Post-Onboarding Navigation Flow (From Home Screen)

Once the user is on the **Home Screen**, the main bottom navigation and menu bar open multiple utility detail panels:

### Path A: Settings Panel
*   **Action**: User taps the **Gear Icon** in the top-right corner of the Home Dashboard.
*   **Navigation**: Opens the `Settings` screen.
*   **UX Configurations available here**:
    *   *Sync Interval Dropdown*: High-contrast bottom-sheet modal. Choose between: *1 hour, 4 hours, 8 hours, 12 hours*.
    *   *Tone Settings*: Adjust microcopy tone between: *Friendly (Swiggy/Zomato cozy), Zen (calm/meditative), Playful (active / high energy)*.
    *   *Direct toggles* for notification status.
*   **System Back Button / Left Header Arrow**: Takes the user instantly back to **Home**.

### Path B: Health Permission Details
*   **Action**: User taps the center **Guardian Orb** or the **"Connection Sync"** cards on the dashboard.
*   **Navigation**: Opens the full connection audit view detailing Health Connect integration state.
*   **UX Behavior**:
    *   Displays current permission lists (e.g., Sleep Duration, Heart Rate Variability, Activity Records).
    *   Displays a physical **"Disable Connection"** or **"Force Manual Background Sync"** button action.
*   **System Back Button**: Returns to **Home**.

### Path C: Privacy & Data Management
*   **Action**: User navigates to `Settings -> Privacy & Data`.
*   **Navigation**: Shows safe storage protocols stating that data remains strictly localized on-device.
*   **The Critical Action (Delete Local Data Confirmation)**:
    *   *Action*: User taps the high-contrast button labeled **"Delete all historical local cache"**.
    *   *UX Behavior*: Opens a native-style safety bottom-sheet confirmation modal.
        *   *If canceled*: Bottom sheet collapses gracefully, no state change.
        *   *If confirmed*: Completely flushes local state variables, sets `disclaimerAccepted = false`, resets mock systems, clears all historic variables, and routes the app gracefully back to **AppScreen.SPLASH** to let the user re-initiate their flow freshly.

---

## 4. Degraded Flows Matrix

This matrix describes the precise system feedback, visual shifts, and recovery paths for degraded biometric tracking states:

| Scenario / Trigger | Immediate Visual Shift on Dashboard | Companion Toast / Message | Primary Call-to-Action (CTA) inside Dashboard |
| :--- | :--- | :--- | :--- |
| **Health Connect Denied** | Central Orb goes gray scale with slow, sluggish movement pulsing on a flat baseline index. | *"No biometric footprints found. Let's try a quick refresh."* | **"Sync Wearable"** button floating card, which prompts secure re-authorization overlay or opens Settings directly. |
| **Notifications Denied** | Inside Settings, the **Notification Status** block shows an outlined "Silent 🤫" label instead of active emerald green badges. | *"No problem! Check your metrics whenever you open the app."* | **"Configure Alerts"** switch inside Settings, allowing the user to review notification values. |
| **Health Connect Not Installed** | Central Dashboard displays an artistic "central station empty path" silhouette with no data points. | *"Missing standard system bridge Bridge of harmony 🌈"* | Standard button labeled **"Get Health Connect on Google Play"** (which simulation-installs the package, flipping the state to `WAITING_FOR_SYNC` seamlessly). |
