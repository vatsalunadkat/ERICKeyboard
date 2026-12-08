# ERICK-171 - Gamer Mode

| Field | Value |
|---|---|
| **Status** | Backlog |
| **Type** | Story |
| **Priority** | To be set after the research |
| **Story Points** | To be estimated after the research |
| **Assignee** | Vatsal Unadkat |
| **Sprint** | Backlog |
| **Parent Epic** | ERICK-42 Keyboard UI & Visual Design |
| **Labels** | feature, mode, layout, research, android, ios |
| **Dependencies** | None. The layout research in this ticket comes before any build |

---

## Objective

Add another keyboard mode, called gamer mode, to the ERICK apps on Android and iOS.
What the mode's layout should be is not decided: this ticket starts with research, and the build follows the layout that research settles.

---

## Why This Matters

- ERICK is a dual-joystick keyboard that already works with a physical gaming controller (ERICK-61, ERICK-84), so people who play are a natural audience.
- Typing during a game is different from writing a message: it is short, fast and often one-handed or done without looking.
- A mode made for that could be a reason to pick ERICK that other keyboards do not offer.

---

## Current Surfaces To Build On

### Shared module
- `android/shared/src/commonMain/kotlin/KeyboardContracts.kt` - `KeyboardMode` (today: `NORMAL`, `SHIFTED`, `CAPS_LOCKED`, `SYMBOLS`, `SYMBOLS_SHIFTED`, `EMOJI`) and `InputAction`
- `android/shared/src/commonMain/kotlin/KeyboardLogic.kt` - chord maps and single-swipe actions
- `android/shared/src/commonMain/kotlin/KeyboardStateMachine.kt` - mode transitions

### Android
- `android/app/src/main/java/com/vatoo/erick/MyInputMethodService.kt`
- `android/app/src/main/java/com/vatoo/erick/MainSettingsContent.kt`

### iOS
- `ios/ERICK/ErickKeyBoard/KeyboardViewController.swift`
- `ios/ERICK/ErickKeyBoard/KeyboardViewModel.swift` and `KeyboardContainerView.swift`
- `ios/ERICK/ErickKeyBoard/SettingsView.swift`

---

## Proposed Scope

### 1. Research the layout (first, and its result is written into this ticket)

Questions the research answers:

- What do people type while they play: chat lines, short commands, names, numbers, emoji?
- Which keys or actions matter most in that moment, and which of today's chords are too slow for it?
- What do other gaming keyboards and in-game chat boxes offer, on phones and on consoles?
- Should the mode change the chord layout, add ready-made phrases, change the dial's look, or a mix of these?
- How should it behave with a physical controller connected, and how with touch only?
- How does the user enter and leave the mode: a setting, a gesture, or a top-bar button?

The result is a proposed layout with its reasons, the options that were dropped, and the owner's sign-off.

### 2. Build the mode from the signed-off layout

- The shared module carries the mode and its mappings, so Android and iOS behave the same.
- Both platforms draw the mode and offer the way in and out that the research chose.
- The preview and the practice flow show the mode's layout.

### 3. Document it

- `docs/documentation/User_Guide.md` and the layout documents named in the "Documentation And Diagram Update Matrix" of `AGENTS.md`.

---

## Acceptance Criteria

- [ ] The research result is written into this ticket: the proposed layout, its reasons, and the options dropped.
- [ ] The owner has signed off the layout before any code is written.
- [ ] Gamer mode can be entered and left on Android and on iOS, by touch and with a controller.
- [ ] The mode's mappings live in the shared module and have shared tests.
- [ ] The user guide describes the mode.

---

## Out of Scope

- Changing the existing modes' layouts
- Game-specific profiles or per-game layouts (a follow-up, if the research points there)
- Anything that sends keystrokes off the device: ERICK stays offline
