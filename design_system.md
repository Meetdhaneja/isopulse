# Isopulse V1 Design System

This specification outlines the complete, production-grade visual design language for Isopulse, prioritizing a calm, premium, warm dark-mode interface. The system avoids clinical or medical aesthetics, focusing instead on high-contrast negative space, soft ambient glows, and human, emotionally supportive feedback.

---

## 1. Color Palette (Calm Dawn Theme)

| Token Name | Color Value | Hex Code | Visual Intent & Usage |
| :--- | :--- | :--- | :--- |
| **Isopulse Background** | Dark Warm Slate | `#0C0E12` | Deep, comforting, eye-safe midnight canvas. |
| **Isopulse Surface Dark** | Layered Soft Charcoal | `#161920` | Secondary surface cards; elevates depth over background. |
| **Isopulse Primary Accent** | Emerald Green Glow | `#10B981` | Positive biometrics, active states, premium highlights. |
| **Isopulse Secondary Accent** | Deep Sky Blue | `#0284C7` | Connectivity, sync operations, balanced indicators. |
| **Isopulse Warning Aura** | Soft Ochre Gold | `#F59E0B` | Low battery or rest state prompts (no urgent alarms/reds). |
| **Text Primary** | Absolute Crisp Off-White | `#F3F4F6` | High readability headers. |
| **Text Secondary** | Medium Slate | `#9CA3AF` | Supporting text, micro-labels, and descriptions. |
| **Text Tertiary** | Dark Slate Silver | `#4B5563` | Inline timestamps and inactive icon guides. |

*   **Design Rule**: Strictly avoid pure black (`#000000`) to minimize organic screen burn and sharp contrast strain. Avoid aggressive alert reds to prevent medical/hospital fear triggers.

---

## 2. Typography Rules

Isopulse leverages an artistic typographic pairing to establish rhythm and structure.

| Level | Size (sp) | Line Height | Tracking (Letter Spacing) | Formatting & Font Style |
| :--- | :--- | :--- | :--- | :--- |
| **Heading 1 (Display)** | `28.sp` | `36.sp` | `-0.02em` (Tight) | Bold Display, Space Grotesk / Sans |
| **Heading 2 (Section)** | `20.sp` | `28.sp` | `-0.01em` | Bold, semi-rounded display |
| **Body (Default)** | `15.sp` | `22.sp` | `0.01em` (Regular) | Regular, clean Sans (Inter/System) |
| **Micro Labels (Data)** | `12.sp` | `16.sp` | `0.05em` (Wide) | Medium, monospace numbers style or uppercase |

*   **Scaling Rule**: Always use relative scale values (`sp`) to respect user-configured system display accessibility heights.

---

## 3. Spacing Rules

To maintain physical breathing room and aesthetic negative space, Isopulse is constructed around a strict Material Design 3 **8dp grid**.

*   **Boundary Padding**: `24.dp` around all outer-screen margins.
*   **Card-to-Card Gap**: `16.dp` for standard vertical hierarchy.
*   **Inline Component Gap**: `12.dp` between titles and inner body lines.
*   **Target Spacing**: Minimum touch targets **MUST** remain `48.dp` x `48.dp` across all buttons, chips, and toggles (complying with `minimumInteractiveComponentSize`).

---

## 4. Card Styles

Every information card embodies clean physical depth through layered tonal elevations rather than raw solid lines.

*   **Corner Radius**: `16.dp` minimum, `24.dp` for large containers.
*   **Border Stroke**: Thin `1.dp` border of semi-transparent silver (`Hex #4B5563` at `35%` opacity) to define boundaries crisply without hard lines.
*   **Background Layering**: Built with `Surface(tonalElevation = 2.dp)` of the warm slate canvas, allowing a subtle lighter background shade to separate data cards.

---

## 5. Button Styles

Buttons are the tactile pivots of our design, featuring soft organic ripples, comfortable shapes, and distinct feedback paths.

```
[ Solid Primary Action ] -> Filled pill shape, IsopulsePrimaryAccent, absolute contrast label.
[ Outlined Cancel/Skip ] -> Thin border, transparent center, TextSecondary label.
```

*   **Primary Button**:
    *   *Shape*: Fully rounded pill shape (`CornerSize(percent = 50)`).
    *   *Colors*: Bright Emerald Green highlight with a deep charcoal text label for excellent readability.
*   **Secondary/Skip Button**:
    *   *Shape*: Fully rounded outline frame.
    *   *Border*: `1.dp` of Text Tertiary.
    *   *Text Color*: Text Secondary.

---

## 6. Icon Style

We use the official **Material Symbols** style library consistently to maintain visual clarity.

*   **Active States**: Filled style, matching the state color.
*   **Inactive/Secondary States**: Outlined style, in Text Tertiary.
*   **Dynamic Angles**: Prefer `Icons.AutoMirrored` variants for any directional buttons (such as back arrows, forward chevrons) to align perfectly with systematic reading layout logic.

---

## 7. Guardian Orb Visual Style

The centerpiece of Isopulse represents the active "state of being" of the user, expressed purely through abstract shape and light loops.

*   **Anatomy of the Orb**:
    1.  *Outer Ambient Ring*: An outer circle matching the current simulated state color with a soft `40%` opacity radial gradient. Scales dynamically with a smooth breathing speed.
    2.  *Inner Core Ring*: A tight, high-contrast nested circle (`0.81f` scale factor) with an `85%` opacity gradient core blending into transparent outer edges.
    3.  *Central Ring Stroke*: A constant physical ring (`110.dp` diameter) rendered with a thin structural stroke to ground the floaty glow layers.
*   **Safety Implementation**: Always perform bounds guarding on canvas size variables (`size.width / 2f`) to ensure they remain strictly positive (`> 0f`) before passing to `Brush.radialGradient()`. This prevents low-allocation viewport crashes.

---

## 8. Notification Visual Style

Isopulse notifications act as non-intrusive micro-reminders, avoiding stress or high-frequency alarms.

*   **Structure**: Uniquely restricted to a **maximum of 2 lines** (Title + Body).
*   **Microcopy**: Maximum **one emoji** to keep focus high and noise levels low. Use conversational, friendly phrases (inspired by premium lifestyle design/modern microcopy).
*   **Constraint**: No more than **12 words per line** to prevent wordy truncation on small notification shades.

---

## 9. Empty State Style

When biometrics are missing or empty, the app replaces blank panels with peaceful, artistic placeholder spaces.

*   **Aesthetic Layout**: Deep, structured white space surrounding a single centered minimalist icon (e.g., a quiet wireless radar or an empty canvas frame).
*   **Caring Assistance**: Always include a friendly, comforting action tip (e.g., *"Smartwatch sleeping? Give your band a quick nudge to fetch sync specs"*), encouraging interaction with positive, effortless momentum.

---

## 10. Motion & Animation Rules

All transitions in Isopulse are engineered to mimic organic breathing intervals, avoiding robotic instant triggers.

*   **Breathing Core Interval**: Standard cycle period of `3000ms`, animated using an infinite transition with a smooth `FastOutSlowInEasing`.
*   **Screen Transition Duration**: Under `300ms` using `AnimatedContent` containing a gentle fade-in blended with a subtle vertical upward slide.
*   **Tactile Spring Curves**: All slider drags and interactive triggers use a bouncy spring motion (`spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow)`) to feel tactile, premium, and satisfyingly physical.
