# ERICK-169 - Haptic Pattern Customization

| Field | Value |
|---|---|
| **Status** | In Progress |
| **Type** | Story |
| **Priority** | Low |
| **Story Points** | 5 |
| **Assignee** | Samiksha Bisen |
| **Sprint** | Backlog |
| **Parent Epic** | ERICK-42 Keyboard UI & Visual Design |
| **Labels** | feature, accessibility, feedback, android, ios, settings, haptics |
| **Dependencies** | Builds on existing haptic feedback implementation from v0.7.4-beta |

---

## Objective

Allow users to configure different haptic vibration patterns and intensities for different keyboard actions, enabling users to distinguish actions by feel alone. This is especially valuable for visually impaired users and as a non-visual feedback channel.

---

## Why This Matters

- The current haptic system has only two levels: strong (utility keys) and light (letters). This is functional but doesn't distinguish between the many different actions ERICK supports.
- Users with low vision or who type without looking at the screen benefit from distinct tactile feedback for different event types.
- Different haptic patterns for errors vs. successful chords vs. suggestions provide a non-visual communication channel.
- Power users can fine-tune feedback to match their sensitivity preferences.
- Aligns with ERICK's accessibility-first mission — haptics are an inclusion feature, not just polish.

---

## Current Surfaces To Build On

### Android
- `android/app/src/main/java/com/vatoo/erick/MyInputMethodService.kt` — current haptic feedback calls (strong/light vibration)
- `android/app/src/main/java/com/vatoo/erick/MainSettingsContent.kt` — Feedback settings section

### iOS
- `ios/ERICK/ErickKeyBoard/KeyboardViewController.swift` — current haptic feedback (UIImpactFeedbackGenerator)
- `ios/ERICK/ErickKeyBoard/SettingsView.swift`

---

## Proposed Scope

### 1. Define Haptic Action Categories

Separate feedback into distinct categories that can be independently configured:

| Category | Trigger Events | Default Pattern |
|---|---|---|
| **Letter Commit** | Chord fires and produces a character | Light tap |
| **Utility Action** | Space, Enter, Backspace, Shift, Symbols toggle | Medium tap |
| **Suggestion Accept** | Tapping a suggestion in the suggestion bar | Light double-tap |
| **Error / Invalid** | Invalid chord, no-op action, blocked word | Sharp buzz |
| **Mode Change** | Caps Lock on/off, Symbols on/off, Emoji open/close | Distinct pattern |
| **Delete (accelerating)** | Each character/word deleted during hold | Rhythmic pulse (speeds up) |

### 2. Add Intensity Controls Per Category

In settings, under the Feedback section:

- Global haptic toggle (existing) stays as master switch
- When enabled, show per-category sliders or segmented controls:
  - **Off** / **Light** / **Medium** / **Strong** for each category
- Users can disable specific categories while keeping others active

### 3. Add Distinct Haptic Patterns

Implement differentiated vibration patterns beyond just intensity:

- **Single tap**: brief single pulse (letters)
- **Double tap**: two quick pulses (suggestions, confirmations)
- **Long pulse**: sustained vibration (errors, invalid actions)
- **Rhythmic**: repeating pattern (accelerating backspace)

Platform capabilities:
- Android: `VibrationEffect.createOneShot()`, `createWaveform()`, and `createPredefined()` on API 26+; fallback to basic vibration on older APIs
- iOS: `UIImpactFeedbackGenerator` (light/medium/heavy), `UINotificationFeedbackGenerator` (success/warning/error), `UISelectionFeedbackGenerator`

### 4. Controller Rumble Alignment

- Controller rumble (where supported) should follow the same category settings
- If letter feedback is set to "Off" but utility is "Strong," controller rumble should respect that split

### 5. Settings UI

Add an expandable sub-section under "Feedback" in settings:

```
Feedback
├── Haptic Feedback: [ON/OFF]
├── Customize Haptics...
│   ├── Letters: [Off] [Light] [Medium] [Strong]
│   ├── Utility Keys: [Off] [Light] [Medium] [Strong]
│   ├── Suggestions: [Off] [Light] [Medium] [Strong]
│   ├── Errors: [Off] [Light] [Medium] [Strong]
│   ├── Mode Changes: [Off] [Light] [Medium] [Strong]
│   └── Reset to Defaults
├── Typing Sounds: [ON/OFF]
```

---

## Acceptance Criteria

- [x] At least 5 distinct haptic categories can be independently configured
- [x] Each category supports Off / Light / Medium / Strong intensity
- [ ] Different categories produce distinguishably different tactile patterns
- [x] Global haptic toggle still works as a master on/off switch
- [ ] Controller rumble respects per-category settings where hardware supports it
- [x] Settings persist across keyboard restarts
- [x] "Reset to Defaults" restores the factory haptic configuration
- [ ] Works on Android (API 26+ with graceful fallback) and iOS
- [ ] Error/invalid chord feedback is distinguishable from successful commit feedback by feel alone

---

## Implementation Notes

- The types, levels, defaults and patterns are in the shared `HapticFeedback.kt`. Each platform stores one string for each type, `haptic_level_<type>`, and plays the pattern.
- `KeyboardStateMachine` reports an invalid chord, a Shift or a mode change the user made, and each deletion through `KeyboardActionDelegate.onHapticFeedback`. It also reports a single deletion, as a utility key, so that a held backspace never vibrates twice.
- Shift counts as a utility key, as in the table above; Caps Lock, Symbols and the emoji panel are mode changes. Before this ticket, none of them vibrated.
- Held delete is a sixth row in the settings, which the sketch above does not show.
- The error pattern is for a chord without a character. Other actions without an effect give no error. A word from the blocklist (ERICK-164) gives none either, because the user can still type it.
- On iOS the feedback generators of UIKit have no pulse length. The type selects the generator style and the level sets the intensity. An error is three heavy impacts, because the system's error notification has no strength.
- The iOS host app has no feedback section, so the rows are only in the settings of the keyboard.
- The ticked boxes are proven by the tests and the code. The other boxes wait for a check by hand: an emulator and a simulator do not vibrate, so the feel needs an Android phone, an iPhone and a controller with rumble.

---

## Out of Scope

- Custom waveform editor (too complex for first pass)
- Audio pattern customization (separate from haptics, covered by typing sounds)
- Per-language haptic profiles
- Haptic feedback for scrolling or navigation within settings
