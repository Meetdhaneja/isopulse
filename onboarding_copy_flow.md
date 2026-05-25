# Isopulse V1 Onboarding Copy & Flow Specification

This document provides the complete, refined Isopulse V1 onboarding copy and flow configuration. It is styled with warm, friendly microcopy (similar to Swiggy/Zomato) but kept premium, balanced, and free of medical terms or fear-inducing triggers.

---

## Screen 1: Welcome

*   **Screen Name**: `AppScreen.ONBOARD_WELCOME`
*   **Main Heading**: Hello, clear mornings 👋
*   **Short Description**: Welcome to Isopulse. We decode your wearable's quiet signals into simple, friendly battery checks. Let us set up your space.
*   **Visual Idea**: A soft, fading pulse ring in a dark twilight field, pulsating slow and steady, establishing immediate calm and visual breathing room.
*   **Primary Button Text**: Step inside
*   **Secondary Button Text**: None (uncompromised focus)
*   **Error/Denied State if Applicable**: None

---

## Screen 2: Why Isopulse Exists

*   **Screen Name**: `AppScreen.ONBOARD_WHY`
*   **Main Heading**: Pacing is your superpower 🧘
*   **Short Description**: Modern life skips the pause button. Isopulse exists to help you catch your breath, protect your focus, and balance active work with sweet rest.
*   **Visual Idea**: An animated timeline vector showing a chaotic zigzag wave transforming into a smooth, flowing wave with comfortable peaks.
*   **Primary Button Text**: Let us do this
*   **Secondary Button Text**: Go back
*   **Error/Denied State if Applicable**: None

---

## Screen 3: Medical Disclaimer

*   **Screen Name**: `AppScreen.ONBOARD_DISCLAIMER`
*   **Main Heading**: Friendly check, not a doctor 🩺
*   **Short Description**: We share calm insights and friendly trends, never medical advice or diagnostics. Please listen to your actual body and professional healthcare guides first.
*   **Visual Idea**: A clean, balanced shield symbol drawn with a single continuous warm glow gradient line. Quiet and secure.
*   **Primary Button Text**: I understand and agree
*   **Secondary Button Text**: None (Disclaimer is mandatory and unskippable; agreement is required to pass)
*   **Error/Denied State if Applicable**: None (Strict block until user checks "I agree with terms" checkbox or clicks primary button)

---

## Screen 4: Health Connect Explanation

*   **Screen Name**: `AppScreen.ONBOARD_HEALTH`
*   **Main Heading**: Connect the dots 🔗
*   **Short Description**: We use Google's secure Health Connect to read your smartwatch sleep and recovery metrics. No accounts needed. Safe, private, and local.
*   **Visual Idea**: A beautiful, glowing dynamic link animation. Two abstract rings gently gliding together to form an interlocking infinity loops shape.
*   **Primary Button Text**: Link your wearable
*   **Secondary Button Text**: Skip for now
*   **Error/Denied State if Applicable**:
    *   *Denied State*: "Connection needs a nod 👍 | Skip for now or let us enable it later in settings so we can show your daily battery curves." (The app continues gracefully in simulated/no-data mode if skipped or denied).

---

## Screen 5: Notification Permission Explanation

*   **Screen Name**: `AppScreen.ONBOARD_NOTIF`
*   **Main Heading**: Gentle whispers only 🍃
*   **Short Description**: No spam, no shouting. Just a subtle morning greeting with your battery level, and gentle reminders when it is time to wrap up the day.
*   **Visual Idea**: A tiny, minimalist golden bell hanging from a thin curved wire, surrounded by small particles floating up.
*   **Primary Button Text**: Let us have it
*   **Secondary Button Text**: Keep it silent
*   **Error/Denied State if Applicable**:
    *   *Denied State*: "Silent mode active 🤫 | No problem! You can check your stats inside the app whenever you feel like looking."

---

## Screen 6: Battery Optimization Guide

*   **Screen Name**: `AppScreen.ONBOARD_BATTERY`
*   **Main Heading**: Reliable in the background 🔋
*   **Short Description**: Android sometimes pauses helpful apps to save juice. By allowing Isopulse to bypass optimization, we can fetch your watch stats reliably at sunrise.
*   **Visual Idea**: A sleek, empty outline of a battery cell that fills up with a soft warm green liquid and stays full.
*   **Primary Button Text**: Keep active
*   **Secondary Button Text**: Maybe later (Fully dismissible; respects user's freedom)
*   **Error/Denied State if Applicable**: None (Bypassing is optional, continues gracefully to setup complete regardless)

---

## Screen 7: Setup Complete

*   **Screen Name**: `AppScreen.ONBOARD_LAUNCH`
*   **Main Heading**: You are all set! 🎉
*   **Short Description**: Your dashboard is warm, polished, and ready. Step into a world of balanced rhythms and beautiful mornings.
*   **Visual Idea**: A majestic concentric ring surge animation. The central Isopulse breathing core flares with a gorgeous green emerald aura, transitioning into the main dashboard.
*   **Primary Button Text**: Enter Dashboard
*   **Secondary Button Text**: None
*   **Error/Denied State if Applicable**: None
