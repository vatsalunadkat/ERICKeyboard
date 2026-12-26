# ERICK-171 - Gamer Mode

| Field | Value |
|---|---|
| **Status** | In Progress |
| **Type** | Story |
| **Priority** | To be set after the research |
| **Story Points** | To be estimated after the research |
| **Assignee** | Vatsal Unadkat |
| **Sprint** | Backlog |
| **Parent Epic** | ERICK-42 Keyboard UI & Visual Design |
| **Labels** | feature, mode, layout, research, android, ios |
| **Dependencies** | The layout research in this ticket comes before any build. The proposed Numbers entry needs the number pad (ERICK-168) |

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

## Research Result (2026-12-24)

**State: waiting for the owner's sign-off. The build was made before it, see Implementation Notes.**

The research read the code and public sources. Nothing was tried on a device. "Read" marks a source that was opened. "Summary" marks one seen only as a search result, so check it before you rely on it.

### What people type, and what matters

- Chat during play is very short. In one study of a shooter's public chat, messages averaged 1.4 words, and more than half were reactions. It covers one league, from 2007. ([Herring et al.](https://homes.luddy.indiana.edu/herring/hicss.bzflag.pdf), read)
- Players of a fast game seldom have time to type. Pings help, but teammates miss or misread them, so players still type the important things. ([League of Legends study](https://arxiv.org/html/2502.17935v1), read in part)
- What matters most, from these two: few gestures, one glance, an easy cancel, and free typing when a ready-made phrase is not enough.
- No source ranked single keys, and none covered emoji, player names or how people type numbers.
- Both sources are about play on a computer. How people chat in phone games is still open, see below.

### What others offer

- In 2012, the keyboard of Steam's Big Picture used the left stick to choose one of eight groups and a face button to choose one of four letters. Whether it still does was not checked. ([Engadget](https://www.engadget.com/2012-09-11-steam-big-picture-beta-hands-on.html), read)
- The Windows gamepad keyboard puts backspace and space on face buttons. ([Windows Insider blog](https://blogs.windows.com/windows-insider/2025/01/24/announcing-windows-11-insider-preview-build-22635-4805-beta-channel/), read)
- Games offer quick-chat groups on the d-pad, or a wheel that opens while a button is held. ([Rocket League](https://www.rocketleague.com/news/we-re-expanding-your-quick-chat-options), [Overwatch](https://www.gamespot.com/articles/new-overwatch-patch-notes-anniversary-skins-new-ch/1100-6477515/), summary)
- No keyboard made for games on a phone was looked at. This is still open, see below.
- The Xbox accessibility guidelines advise against controls that need two buttons at the same time, and cover chat wheels as well as text entry. ([XAG 107](https://learn.microsoft.com/en-us/xbox/accessibility/xbox-accessibility-guidelines/107), [XAG 119](https://learn.microsoft.com/en-us/gaming/accessibility/xbox-accessibility-guidelines/119), read)

### What is slow in ERICK today

Counted in gestures, not timed.

- Each letter is one chord with both dials. Space and Backspace are one swipe. In Quick Type, the default, a held left dial also serves the next letter of the same group. "need backup" is 10 chords and a swipe at most.
- A suggestion can end a word early, and the Gaming choice of the prediction domain moves some words from games up, such as "heal" and "raid". Both already help. But the suggestion bar needs a tap and a look, and a controller cannot choose from it.
- One-Handed mode locks the left direction, but it still uses both dials, and both sticks on a controller.
- `?` needs an extra Shift or Symbols step.
- Controller buttons do nothing: `handleControllerButton` in `KeyboardStateMachine.kt` is empty, and both platforms read only the sticks. A button to enter or leave the mode is new code.

### Proposed layout: a one-dial phrase wheel

One large wheel with labels takes the place of both dials. It has 6 directions in both dial section modes.

- **Two flicks per phrase.** The first flick chooses a group, the second chooses a phrase. Sending takes two more, Keys and Enter, unless "Send at once" is on. Any finger or either stick works, so one hand is enough.
- **Five groups of phrases:** callouts, counts, requests, reactions, and social with a few emoji. Each group has 5 phrases, and its sixth place is **Back**. That is 25 phrases, and the user can edit them.
- **The sixth group is Keys:** Enter, Backspace, Letters, Numbers, and Close, with Back in the sixth place. So choosing a phrase, sending it, deleting and leaving work with one stick or one finger, also when no controller button reaches the keyboard.
- **Letters and Numbers.** Letters switches to the normal dials, because a ready-made phrase is not always enough. It needs both dials or both sticks for a letter, as today. Numbers opens the number pad, which is for touch only, so this entry waits for ERICK-168. With a controller, digits stay on the normal dials. The button in the top bar goes back to the wheel. With a controller alone, that needs a controller button too.
- **Touch.** Lifting the finger chooses. Lifting it in the center cancels.
- **Controller.** The stick returns to the center between the two flicks. Buttons for Back, Enter and opening the mode are extras, if the first test below shows that they reach the keyboard.
- **Sending.** The phrase goes into the text field, and Enter comes next. "Send at once" is an option, off by default. Today Enter is a key press on Android and a new line on iOS, so whether it sends a message depends on the game.
- **In and out.** A button in the top bar opens the mode, and the same button or Close leaves it. With a controller alone, opening the mode needs a controller button. If none reaches the keyboard, the acceptance criterion "entered with a controller" needs another way in, or it has to change. Every hold of both sticks already types a letter, so such a gesture is not free.
- **Existing modes** keep their layouts.

What it costs:

- a new state with two steps in the shared module, and the wheel on both platforms
- storage and an editor for the phrases on both platforms
- 25 default phrases in ten languages, short enough for the wheel
- the wheel in the preview and in the practice flow

### Options dropped

| Option | Why it is not the proposal |
|---|---|
| Two-dial wheel: left for the group, right for the phrase | One chord per message, and the smallest change, but it needs both hands. It would hold about as many phrases |
| Normal dials plus a strip of phrase buttons | One tap per message and the least to learn. But a few buttons fit, a tap needs a look, and a controller cannot tap |
| A new letter layout | Users would learn the letters again, for messages that are mostly a few fixed phrases. Changing the layouts of today's modes is out of scope |

### Open before the build

1. Does the keyboard receive controller input while a game has the focus, and does the game react to the same press? Test this on a device first: it decides whether controller use is possible.
2. Which popular mobile games use the system keyboard for chat? A game that draws its own keyboard cannot use ERICK.
3. How much of a game do the dials cover in landscape?
4. On iOS, does a controller button reach the keyboard extension?
5. Does Enter send the message in those games, on Android and on iOS?
6. What do keyboards made for phone games offer, and what do people type in phone games? The research found no source for either.

### Owner's sign-off

- [ ] The proposed layout is accepted, or the changes to it are written here. Built on Samiksha's word on 2026-12-25, before this sign-off.

---

## Acceptance Criteria

- [x] The research result is written into this ticket: the proposed layout, its reasons, and the options dropped.
- [ ] The owner has signed off the layout before any code is written. Built on Samiksha's word on 2026-12-25, before this sign-off.
- [ ] Gamer mode can be entered and left on Android and on iOS, by touch and with a controller.
- [x] The mode's mappings live in the shared module and have shared tests.
- [x] The user guide describes the mode.

---

## Implementation Notes

- The wheel is a mode of the shared state machine, `KeyboardMode.GAMER`, a panel like the number pad. `GamerWheel.kt` holds the pages and `GamerPhrases.kt` the phrases. Each platform only draws the wheel.
- Changes from the proposed layout: the Keys page has Space in the place of Close, because Letters already leaves the wheel. The six fields fill the whole dial area. The top-bar button shows only while Gamer Mode is on, which is a new setting.
- The phrases can be changed in the app only, because a keyboard cannot type in its own settings. A phrase has at most 24 characters.
- Controller: Select opens and closes the wheel, B goes back and A presses Enter. A stick chooses when it goes back to the center.
- The wheel closes when the keyboard goes away, so that a stick types no phrase into a game. While the user does not see the keyboard, the controller does nothing in ERICK, also on the dials. The settings of the iOS keyboard cover it, so they count too.
- A controller that goes away chooses and types nothing. After a break with a stick out of the center, both sticks must be in the center at the same time before they work again.
- **Left out:** the practice flow has no lesson for the wheel yet. It follows after ERICK-152, which changes the lessons. The wheel shows its own labels, so the live preview stays empty while it is open.
- On iPhone, the ERICK app passes the controller on only while iOS keeps it running, and iOS can stop it soon after the user leaves it.
- **Not checked:** no controller and no game was tried, so the questions under "Open before the build" stay open. No native speaker read the phrases in the other nine languages. The iOS screens have no tests.
- The boxes above that are still open wait for the sign-off and a check by hand on both platforms.

---

## Out of Scope

- Changing the existing modes' layouts
- Game-specific profiles or per-game layouts (a follow-up, if the research points there)
- Anything that sends keystrokes off the device: ERICK stays offline
