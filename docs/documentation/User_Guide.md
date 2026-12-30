# ERICK User Guide

**Version**: 2.2.0  
**Last Updated**: May 17, 2026

This guide also describes the features of the next version. The part "Unreleased" of the [changelog](https://github.com/vatsalunadkat/ERICKeyboard/blob/main/CHANGELOG.md) shows what is new in it.

---

## What Is ERICK?

ERICK stands for **Ergonomic Radial Inclusive Controller Keyboard**.

It is a keyboard for Android and iOS that replaces rows of tiny keys with **two large directional controls** (dials). To type a letter, you move the left and right dials in two directions. That pair of directions creates a character **chord**.

ERICK is designed to make typing:

- easier to learn
- more comfortable on small screens
- more accessible for users who struggle with precise tapping
- possible with a physical game controller as well as touch

## Who Is ERICK For?

ERICK is mainly aimed at:

- people with motor limitations or reduced dexterity
- people who find normal touch keyboards tiring or frustrating
- users who want controller-based typing
- users who care about offline privacy

It can also help everyday users who want larger touch targets, controller support, or a different way to type on phones, TVs, and other screen-based devices.

**Availability:** Android is available now on [Google Play](https://play.google.com/store/apps/details?id=com.vatoo.erick). The iOS App Store release is coming soon.

---

## Getting Started

### Android

1. Install ERICK from [Google Play](https://play.google.com/store/apps/details?id=com.vatoo.erick). If you are testing a local build, you can still build from source.
2. Open **Settings → System → Languages & input → On-screen keyboard**.
3. Enable **ERICK Keyboard**.
4. Open any text field and switch to ERICK via the keyboard-switcher notification.

### iOS

1. The iOS App Store release is coming soon. If you are testing ERICK today, install the app on your device from a local Xcode build or other development distribution.
2. Open **Settings → General → Keyboard → Keyboards → Add New Keyboard**.
3. Select **ErickKeyBoard**.
4. Tap on ErickKeyBoard and enable **Allow Full Access** (required for settings persistence and controller support).
5. Switch to ERICK when typing in any app.

### Quickstart and Practice

- The host app now treats **Quickstart** and **Practice Lessons** as the main learning path, with optional help shown only when you ask for it.
- The host app now offers a **Quickstart** that teaches the two-dial model, utility swipes, the input modes with One-Handed, the text and dial sizes, and controller typing. It also names lessons to try next.
- The quickstart opens automatically only on the first launch of the host app, then stays out of the way on later launches.
- After that first launch, use **How to Type** to open **Replay Quickstart**, which appears above the **Practice Lessons** button.
- The quickstart keeps its action buttons readable on smaller screens and with larger accessibility text sizes.
- The **Practice Lessons** hub has a recommended order. Each lesson has one goal and a few short drills:
  1. **First Letters** - two short words, with 6 sections
  2. **Utility Swipes** - the space and the period
  3. **Numbers**
  4. **Symbols**
  5. **8-Section Transition** - the words of the first lesson, with 8 sections
- After these, **One-Handed** and **Controller Drill** are follow-up lessons, and **Quote Practice** is the advanced step.
- Before you start, each lesson shows its dial mode, layout and input mode, and why it uses them. Opening the lesson applies these settings.
- When you leave a lesson or the app, your own settings come back. When you return to the lesson, its settings come back too. If the system closes the app during a lesson, your settings come back the next time you open ERICK.
- A setting that you change yourself during a lesson stays as you set it, also when you change it behind the gear and go back to the lesson. **Apply Setup** brings the settings of the lesson back.
- ERICK cannot see that you want a setting of the lesson for yourself when you change it to another value and then back. Your old value then comes back at the end of the lesson. To keep the settings of the lesson, use **Keep these settings**.
- When a lesson is complete, **Keep these settings** makes the settings of the lesson your own. The button is not there when your settings are already the same.
- **Quote Practice** uses your own settings.
- Practice lessons now keep the default screen compact and move the longer explanation behind the question-mark help action.
- Lesson actions now appear only when they are useful, such as when ERICK is not active yet or a setting is different from the one of the lesson.
- Guided lessons include compact **Previous Part** and **Next Part** arrow controls plus **Previous Lesson**. **Next Lesson** appears after the current lesson is complete.
- Completed lessons are highlighted as complete in the hub and reopen with **Replay Lesson** instead of **Resume Lesson**.
- On Android, the lesson can open the keyboard picker directly. On iOS, the lesson can focus the practice field and open Settings, but you still use the globe key to switch to ERICK because iOS does not allow apps to change the active keyboard directly.
- Quote Practice remains the advanced freeform step and is launched from within the lesson flow after the guided drills.

### Using Practice Lessons

1. Open **Practice Lessons** from the host app.
2. Pick the lesson that matches the skill you want to practice.
3. Check the lesson header to see the current part and the settings that the lesson uses.
4. Tap the question-mark help action if you want the full lesson explanation or success hint.
5. Use the contextual lesson actions only if you need to switch back to ERICK, focus the practice field, or go back to the settings of the lesson with **Apply Setup**.
6. Complete each drill in order.
7. Use **Previous Part** and **Next Part** within a lesson, or **Previous Lesson** and **Next Lesson** to move across the learning path.
8. When a lesson is complete, use **Replay Lesson** to run it again, **Keep these settings** to go on typing with its settings, or launch **Quote Practice** when the guided drills feel easy enough for freeform typing.

## What You See on Screen

When ERICK opens, you will see:

- **Two circular dials** (joysticks) side by side while the main typing keyboard is active
- A **top row** with an emoji button and a `123` button on the left (and the wheel button in [Gamer Mode](#gamer-mode)), a live preview or 3-word suggestion strip in the center, and the settings button on the right
- A **floating mode badge** below the top row whenever Shift, Caps Lock, or Symbols is active

When the emoji keyboard, the number pad or the phrase wheel is open, the top row stays in place and the panel takes the place of the dials.

---

## How Typing Works

### Character Chords

Typing is based on a simple pattern:

1. **Swipe one dial** in one of 8 directions (N, NE, E, SE, S, SW, W, NW) to choose a character group. In 6-section mode there are 6 directions: up-left, up-right, right, down-right, down-left and left.
2. **Swipe the other dial** in a direction to choose a specific character inside that group.
3. **Release the dials** - the character is typed. In Quick Type, let go of the second dial first: see [Input Modes](#input-modes).

This means every letter uses the same two-movement interaction instead of asking you to reach for different-sized keys in different places.

### Character Groups (Logical / A–Z Layout)

In the default Logical layout, characters are arranged alphabetically:

| Left Direction | Characters (selected by Right Direction: N, NE, E, SE, S, SW, W, NW) |
|---|---|
| **N** | a, b, c, d, e |
| **NE** | f, g, h, i, j |
| **E** | k, l, m, n, o |
| **SE** | p, q, r, s, t |
| **S** | u, v, w, x, y |
| **SW** | z, \\, [, ], \` |
| **W** | 1, 2, 3, 4, 5 |
| **NW** | 6, 7, 8, 9, 0 |

**Example:** To type the letter **"e"**, swipe the left dial **N** and the right dial **S** (5th position in the N group).

### Shift and Caps Lock (8-Section Default)

| Mode | Letters | Numbers/Symbols | How to Activate |
|---|---|---|---|
| **Normal** | lowercase (a–z) | digits (0–9) | Default state |
| **Shifted** | UPPERCASE (A–Z) | symbols (! @ # $ % ^ & * ( )) | Single-swipe SW |
| **Caps Lock** | UPPERCASE (A–Z) | digits (0–9) | Single-swipe NW |

- **Shift** auto-resets after one chord (type one uppercase letter, then returns to normal). On Android, a new text field also starts without the Shift that you set by hand, and Caps Lock stays.
- **Auto-Capitalize** shifts automatically after sentence-ending punctuation plus space, after Enter, and at the start of empty text fields, but never in a password. You can turn it off in Settings → Input Mode.
- **Caps Lock** persists until toggled off with another NW single-swipe.
- In 6-section mode, Caps Lock is not on the single-swipe wheel; see the Dial Mode section below.

### Single-Direction Actions in 8-Section Mode

Some actions use only one dial while the other stays at center:

| Direction | Function | Shifted Variant |
|---|---|---|
| **N** | Move cursor to line start | Move Home |
| **NE** | Type `,` (comma) | Type `<` |
| **E** | SPACE | SPACE |
| **SE** | Type `.` (period) | Type `>` |
| **S** | ENTER (new line) | ENTER |
| **SW** | Toggle SHIFT | Toggle SHIFT |
| **W** | BACKSPACE | BACKSPACE |
| **NW** | Toggle CAPS LOCK | Toggle CAPS LOCK |

### Accelerating Backspace

Holding the backspace direction (W with 8 sections, left with 6 sections) provides progressively faster deletion:

| Hold Duration | Behavior |
|---|---|
| 0 – 300 ms | No deletion (prevents accidental trigger) |
| 300 – 1,500 ms | Delete 1 character every 100 ms |
| 1,500 – 3,000 ms | Delete 1 word every 200 ms |
| 3,000 ms + | Delete 1 word every 100 ms |

Release the dial at any point to stop deleting.

---

## Emoji Keyboard

### Opening and Closing

- Tap the `😀` button on the left side of the top row to open the emoji keyboard.
- The same button changes to `ABC` while the emoji keyboard is open. Tap `ABC` to return to the typing mode you were using before.
- Opening the emoji keyboard does not change the total keyboard height. The dial area is replaced by the emoji panel until you return.

### Tabs and Recents

- The emoji keyboard uses 11 tabs in this order: `Recent`, `Smileys & Emotion`, `People & Body`, `Animals & Nature`, `Food & Drink`, `Travel & Places`, `Activities`, `Objects`, `Symbols`, `Flags`, `Emoticons`.
- The `Recent` tab stores up to 32 entries locally on your device and mixes emoji with emoticons in one most-recent-first list. It leaves out what you insert in a password field, on Android in a private browser tab, and on iPhone in a field where autocorrection and spell checking are both off.
- The `Emoticons` tab contains ASCII faces and kaomoji such as `:)`, `xD`, `^_^`, and `¯\_(ツ)_/¯`. Tapping one inserts the literal text.

### Skin Tones and Bottom Bar

- Long-press a supported human emoji to open the skin-tone chooser. You can pick the default yellow option or one of the 5 Fitzpatrick tone variants.
- ERICK remembers the last tone you chose for that base emoji until the current keyboard view is recreated.
- The bottom bar includes `ABC` to return to the dial keyboard and `⌫` for backspace. Holding `⌫` uses the same accelerating backspace timing as the dial backspace action.

---

## Number Pad

Use the number pad for phone numbers, PINs, and other text with many digits.

### Opening and Closing

- Tap the `123` button on the left side of the top row to open the number pad. It takes the place of the dials, and the keyboard height does not change.
- The same button changes to `ABC` while the number pad is open. Tap `ABC` to return to the typing mode you were using before.
- The emoji button still opens the emoji keyboard, and `123` opens the number pad from there.

### Keys

| Page | Row 1 | Row 2 | Row 3 | Row 4 |
|---|---|---|---|---|
| Numbers | `1` `2` `3` `+` | `4` `5` `6` `-` | `7` `8` `9` `,` | `.` `0` `⌫` `#+=` |
| Symbols | `(` `)` `*` `+` | `/` `#` `%` `-` | `=` `:` `$` `,` | `.` Space `⌫` `123` |

- `#+=` opens the page with symbols, and `123` in the bottom row goes back to the numbers. The number pad always opens on the numbers.
- Tap `⌫` to delete one character. Hold it to delete faster, with the same timing as the dial backspace action.
- Two quick taps on Space type two spaces. They do not type a period.
- ERICK never learns a word or a number with digits from the number pad, so it does not suggest your PIN or card number later.
- A game controller cannot type on the number pad. Tap `ABC` first. With [Gamer Mode](#gamer-mode) on, **Select** opens the phrase wheel from here.

---

## Gamer Mode

Gamer mode gives you a wheel of ready-made phrases, such as "Need help". Two flicks type a phrase, with one finger or one stick. The wheel has six large fields and takes the place of the dials.

### Turning It On

- Open **Settings**, then **Input Mode**, and turn on **Gamer Mode**. It is off by default. On iPhone, the switch is in the ERICK app and in the settings of the keyboard.
- A new button then shows in the top row, beside `123`. On Android it shows a small wheel, and on iPhone a game controller.
- Your input mode (Quick Type, Steady Type, or One-Handed) stays as it is.

### Opening and Closing

- Tap the wheel button to open the wheel. The button then shows `ABC`. Tap it to go back to the dials.
- With a controller, press **Select** to open or close the wheel. It also opens the wheel from the emoji keyboard and the number pad.
- The wheel always opens on its first page. It also closes when the keyboard goes away and, on iPhone, when you open the settings of the keyboard.

### Two Flicks

Touch the wheel, slide toward a field, and lift your finger. With a controller, push either stick toward a field and let it go back to the center.

1. The first flick chooses a group.
2. The second flick types the phrase. The wheel then shows the first page again.

If you lift your finger in the center, nothing is chosen. So to cancel a flick, slide back to the center.

| Place | First page | Phrase pages | Keys page |
|---|---|---|---|
| Top left | Callouts | Phrase 1 | Enter |
| Top right | Counts | Phrase 2 | `⌫` (Backspace) |
| Right | Requests | Phrase 3 | Space |
| Bottom right | Reactions | Phrase 4 | Letters |
| Bottom left | Social | Phrase 5 | Numbers |
| Left | Keys | Back | Back |

- ERICK puts a space before a phrase when the text before the cursor does not end with a space or a line break.
- **Letters** goes back to the dials, and from Symbols to the letters, with Shift on when Auto-Capitalize asks for it. **Numbers** opens the number pad. Its `ABC` button goes to the dials, not to the wheel.
- ERICK does not learn words from a phrase. Suggestions are hidden while the wheel is open.
- TalkBack and VoiceOver can read and choose each field.

### Send at Once

**Send at Once** presses Enter after each phrase. It is off by default. The switch shows below Gamer Mode while Gamer Mode is on. Some apps then start a new line and do not send the message.

### Your Own Phrases

In the ERICK app, open **Settings**, then **Input Mode**, then **Phrases**. You can change each of the 25 phrases.

- A phrase has at most 24 characters. An emoji counts as two or more.
- An empty phrase goes back to the default one.
- The default phrases follow your keyboard language. A phrase that you changed stays the same in every language.
- **Reset to Defaults** removes all your changes.
- On iPhone, the keyboard shows your changes the next time it opens.

| Group | Default phrases in English |
|---|---|
| Callouts | Enemy here, Behind you, Watch out, Incoming, All clear |
| Counts | 1 left, 2 left, 3 left, 4 left, All down |
| Requests | Need help, Need healing, Cover me, Wait for me, Follow me |
| Reactions | Nice!, Thanks!, Sorry!, Yes, No |
| Social | Good game, Good luck, One more?, 😂, 👍 |

### Controller Buttons

| Button | What it does | When it works |
|---|---|---|
| **Select** | opens or closes the wheel | Gamer Mode is on and the keyboard is visible |
| **A** | presses Enter | the wheel is open |
| **B** | goes back to the first page | the wheel is open |

On iPhone, open the ERICK app first so that it can pass your controller on to the keyboard. The app can pass your controller on only while iOS keeps the app running, and iOS can stop it soon after you leave it. Nobody has tried this with a game yet. See [Physical Controller Support](#physical-controller-support).

### Android and iPhone

| What | Android | iPhone |
|---|---|---|
| Wheel by touch | yes | yes |
| Wheel by stick, and Select, A, and B | yes | only while iOS keeps the ERICK app running, not tried with a game |
| Screen reader | TalkBack | VoiceOver |
| Gamer Mode and Send at Once switches | ERICK app settings | ERICK app and keyboard settings |
| Phrase editor | ERICK app | ERICK app only |

---

## Layout Options

ERICK ships with two built-in layouts and supports custom layouts.

### Logical (A–Z)

The default layout. Characters are arranged in a predictable A–Z order so the system is easier to learn and remember. Recommended for new users.

### Efficiency

A layout designed around character frequency so common English letters (e, t, a, o, i, n, s, h, r, d…) are placed on the easiest chord combinations. Intended for users who want more speed after they become comfortable with ERICK.

In 6-section mode, the built-in Efficiency preset now uses the current mixed-shortform research winner rather than the older placeholder arrangement.

English currently keeps the dedicated built-in Efficiency map. When another keyboard language is active, ERICK falls back to the language-aware Logical layout even if Efficiency stays selected in settings.

### Custom

Your own saved layout. You can create and switch between custom layouts in settings.

### Switching Layouts

1. Open the ERICK app or keyboard settings.
2. Navigate to the **Layout** section.
3. Select **Logical**, **Efficiency**, or any saved custom layout.
4. The keyboard updates immediately.

## Language Profiles

ERICK currently ships shared keyboard-language profiles for **English**, **Spanish**, **Portuguese**, **French**, **German**, **Italian**, **Norwegian Bokmål**, **Danish**, **Swedish**, and **Finnish**.

1. Open the ERICK app or keyboard settings.
2. Navigate to the **Language** section.
3. Select the language you want to type with.
4. The keyboard updates immediately on both Android and iOS.

The names of the actions on the right dial, such as Space and Backspace, are in this language too, also with a custom layout. In German, for example, the dial says "Leerzeichen" and "Rücktaste". A long name has two lines or smaller letters, so that it stays inside its segment.

Current behavior:

- English keeps the dedicated Efficiency layout.
- The other supported languages use language-aware Logical maps. Their special letters are on the letter dials or in Symbols, as below.
- In **8-section** mode, extra language characters appear directly in the language-aware logical map.
- In **6-section** mode, extra language characters live in the **Symbols** layer (swipe up-left with the right dial) so the shipped utility wheel stays unchanged.
- With a built-in layout, every language types each sign of a computer keyboard, with 8 and with 6 sections.
- **Portuguese** is Brazilian Portuguese: the suggestions use words such as "celular", "trem" and "ônibus".
- Each language has its own suggestions. In **German**, the nouns in ERICK's own word list are suggested with a capital, for example "Straße"; words that ERICK learned from you show in small letters, unless you type a capital. In **French** and **Italian**, a suggestion such as "l'" gets no space behind it, so you can type the next word directly, and ERICK completes and learns that word on its own.
- Learned predictions are stored separately per language, so switching languages does not overwrite your English history.
- The host app, settings, quickstart, practice lessons, help, and quote-practice UI follow the selected keyboard language on both Android and iOS.

### Special Letters With 6 Sections

To open Symbols, swipe up-left with the right dial alone. The key shows `#+=`. Then swipe the left dial and the right dial as the first column says. For a capital letter, swipe Shift (up-right) first. An empty cell means that the language has no special letter there.

| Left, then right | Spanish | Portuguese | French | German | Italian | Norwegian Bokmål | Danish | Swedish | Finnish |
|---|---|---|---|---|---|---|---|---|---|
| Up-left, up-right |  |  | ç Ç |  |  |  |  |  |  |
| Up-left, right |  | ú Ú | ü Ü |  |  |  |  |  |  |
| Up-left, down-right | á Á | á Á | à À | ä Ä | à À | æ Æ | æ Æ | å Å | ä Ä |
| Up-left, down-left |  |  | œ Œ |  |  |  |  |  |  |
| Up-right, right |  | õ Õ | û Û |  |  |  |  |  |  |
| Up-right, down-left | é É | à À | â Â | ö Ö | è È | ø Ø | ø Ø | ä Ä | ö Ö |
| Up-right, left | ü Ü | é É | ë Ë |  | ù Ù |  |  |  |  |
| Right, right | ¡ | ó Ó | ô Ô |  |  |  |  |  |  |
| Right, left | í Í | â Â | é É | ü Ü | é É | å Å | å Å | ö Ö | å Å |
| Down-right, left |  | ô Ô | ù Ù |  |  |  |  |  |  |
| Down-left, up-left | ú Ú | ç Ç | ê Ê |  | ò Ò |  |  |  |  |
| Down-left, up-right | ó Ó | ã Ã | è È | ß ẞ | ì Ì | é É | é É | é É |  |
| Down-left, down-right | ¿ | í Í | ï Ï |  |  |  |  |  |  |
| Left, right | ñ Ñ | ê Ê | î Î |  |  |  |  |  |  |

The special letters take the empty places of Symbols. Spanish, Portuguese, French and Italian have more than four of them, so their letters also take the places of some signs. Those signs move to the Shift page of Symbols. In the other languages no sign moves. In Spanish, Portuguese, French and Italian, rare signs such as `∑` and `π` are not on the dials. The signs `. , ? ! ' " - : ; ( ) / @ # * + = $ % &` stay on the first page in every language.

---

## Dial Mode

ERICK supports two dial geometries. You can switch between them in **Settings → Dial Mode**.

### 8-Section (Default)

The standard mode with **8 directions** (N, NE, E, SE, S, SW, W, NW), each spanning **45°**. This provides 64 chord positions (8×8). All original features use this mode.

### 6-Section

An optional mode with **6 directions** (up-left, up-right, right, down-right, down-left and left; not straight up or down), each spanning **60°**. The wider segments can be easier to target, especially for users with reduced dexterity.

**Key differences in 6-section mode:**

| Feature | 8-Section | 6-Section |
|---|---|---|
| Directions | 8 (45° each) | 6 (60° each) |
| Chord positions | 64 | 36 |
| Normal mode characters | 26 letters + 10 digits + symbols | 26 letters + 10 digits |
| Symbols mode | Not available | Up-left single-swipe toggles Symbols |
| Custom layouts | Available | Not available: ERICK types the Logical layout until you go back to 8 sections |
| Left dial rings | 3 inner rings | 2 inner rings |
| Shift toggle | SW single-swipe | Up-right single-swipe |
| Enter | S single-swipe | Down-left single-swipe |
| Backspace | W single-swipe | Left single-swipe |
| Space | E single-swipe | Right single-swipe |
| Period | SE single-swipe | Down-right single-swipe |
| Caps Lock | NW single-swipe | Not available (use Symbols instead) |

**6-Section Single-Direction Actions:**

| Direction | Function |
|---|---|
| **Up-left** | Toggle SYMBOLS mode |
| **Up-right** | Toggle SHIFT |
| **Right** | SPACE |
| **Down-right** | Type `.` (period) |
| **Down-left** | ENTER |
| **Left** | BACKSPACE |

**Symbols Mode** (6-section only): When enabled, the dials show punctuation, brackets, math operators, and other special characters instead of letters. Swipe up-left again to return to normal typing. Shift works within Symbols mode to access Unicode currency, math, and arrow characters. Other languages have their [special letters](#special-letters-with-6-sections) in Symbols. In Spanish, Portuguese, French and Italian, some signs move or go away to make room.

---

## Input Modes

ERICK includes three input modes. You can switch between them in **Settings → Input Mode**.

The same settings section includes **Auto-Capitalize**, which is on by default. When enabled, ERICK automatically enters Shift after `.`, `!`, or `?` followed by a space, after Enter/newline, and when a new empty text field starts. If you manually turn Shift off at an auto-capitalization point, ERICK keeps it off for that sentence start. In a password field, ERICK never shifts by itself.

It also includes **Double-Space for Period**, which is on by default. Swipe Space twice quickly after a word, and ERICK replaces the first space with a period and a space. Two slower swipes still type two spaces. In password, email and web address fields, two spaces always stay two spaces.

### Quick Type (Default)

The fastest mode. The character is typed when you **let go of the right dial**, while you still hold the left one. If you let go of the left dial first, no letter is typed. With **Left-Handed Mode**, the dials change places. Recommended for most users.

### Steady Type

A more deliberate mode. ERICK types one letter when you **let go of one of the two dials**, and it does not matter which one. Before the next letter, both dials must be **in the center**, so a dial that you still hold cannot type a second letter. Useful for:

- users who are still learning the chord system
- situations where accuracy matters more than speed

### One-Handed

Designed for single-hand typing:

1. Swipe the left dial to a direction - it **locks** in that direction when you release.
2. Swipe the right dial - the chord is formed using the locked left direction plus the right direction.
3. Characters are typed each time you release the right dial.
4. After each letter the lock is gone. Swipe the left dial again for the next letter.
5. A change between 6 and 8 sections also ends the lock.

This allows typing with a single thumb, because you never need both dials at the same time.

---

## Word Prediction and Autocorrect

ERICK includes a built-in prediction engine that runs entirely offline.

### How Predictions Appear

A **suggestion bar** displays up to 3 word suggestions above the dials. Suggestions update in real time as you type each character, pause while the emoji keyboard, the number pad or the phrase wheel is open, and resume when you return with `ABC`. ERICK shows no suggestions in a password field. On Android, the same applies to a field that asks the keyboard not to learn, for example in a private browser tab.

### Types of Suggestions

1. **Completions** - Words that start with what you have typed so far (e.g., typing "hel" → "hello", "help"). The letters that you typed are regular, and the new letters are **bold**.
2. **Corrections** - Words that differ from yours in one letter (e.g., typing "helo" → "hello"), in two swapped letters (e.g., "teh" → "the"), or only in one accent (e.g., "manana" → "mañana"). ERICK shows them when there are fewer than three completions. A correction has a line under it. When only small and capital letters change, the word has no mark. ERICK also learns a word with a typing error, but it goes on offering the correction until you used that word a few times. The same applies to a word that you add yourself.
3. **Next words** - After a complete word, the words that often follow it (e.g., after "I" → "am", "have", "was"). They have no mark. When ERICK knows no next word, it shows common words of the language, such as "the". At the start of a sentence, it shows words that often start one, such as "Hello", also behind an opening sign such as "¿" or a quote. Some apps do not tell ERICK what is before the cursor. There it always shows the words for the start of a sentence.

**Capitals:** completions and corrections take the capitals that you typed. "Hel" offers "Hello", and "HEL" offers "HELLO". With Caps Lock on, "H" offers "HELLO" too. Next words take the capitals of Shift and Caps Lock: with Shift on, the first letter is a capital, and with Caps Lock on, all letters are. A tap on a next word turns Shift off, as a letter does.

With a screen reader, each suggestion says its type and its word, for example "Correction, their".

### Using Suggestions

- **While you type a word, a tap replaces it** with the suggestion. **After a complete word, a tap adds the next word.** ERICK never changes a word without a tap.
- When you put the cursor behind a word that is already there, the suggestions are for that word, and a tap replaces only the part before the cursor. On a web page on iPhone, iOS does not always tell ERICK that you went to another field of the same page. The suggestions are then still for the old field. A tap on one adds that word and deletes nothing.
- Suggestion acceptance now adds spacing more intelligently around punctuation and next-word predictions.
- Frequently used words rise in rank over time. See [Your Learned Words](#your-learned-words) for where ERICK keeps them.
- **The words at the start of a sentence** vary by the active keyboard language. In English, they also vary by the Prediction Domain. The domains hold English words, so they change nothing in another language.
- When the cursor stands directly before a word, a new suggestion gets a space behind it.
- Learned words and learned bigrams are stored separately per keyboard language.
- All predictions run fully offline: ERICK does not send what you type to anybody.

### Blocking a Word

- **Long-press a suggestion**, then tap **Block** to never see that word as a suggestion again, or **Cancel** to keep it. The bar shows "Blocked" for a moment.
- With a screen reader, the action on a suggestion is named **Block this word**.
- A blocked word stays blocked in every language, in upper and lower case. You can still type it.
- To unblock a word, to add words yourself, or to clear the list, open **Settings → Prediction → Blocked Words**.
- On iOS, add words in the ERICK app. The keyboard's own settings can unblock words and clear the list.

### Your Learned Words

Open **Settings → Prediction → Learned Words** to see the words ERICK learned and how often you typed them. On iOS, open the settings in the ERICK app.

- ERICK learns the words that you type, and which words you type one after the other. It suggests a word more often when you use it more often.
- ERICK does not send these words to anybody. It stores them on your device.
- **Backup on Android**: the cloud backup of your phone does not contain the learned words, the blocked words, and the recent emojis. A direct transfer to a new phone takes them along, from Android 9 on. Without a direct transfer, [export your learned words](#export-and-import) first.
- **Backup on iPhone and iPad**: a backup of the device, also in iCloud, contains the learned words, the blocked words, and the recent emojis.
- ERICK does not learn what you type in a password field. On Android, the same applies to a field that asks the keyboard not to learn, for example in a private browser tab. When an app or a web page shows a password as normal text, ERICK cannot always know that it is a password, above all on iPhone. You can delete such a word on the Learned Words screen.
- On iPhone, ERICK also learns nothing in a field where autocorrection and spell checking are both off, because in some apps this is a password that the app shows. It still shows suggestions there.
- **Language**: the list shows one language at a time. A change in one language does not change another one.
- **Search words** filters the list. Upper and lower case do not matter.
- **Add** a word that you want ERICK to suggest. It is one word, without spaces or hyphens.
- **Delete** a word with the bin beside it on Android, or swipe the word to the left on iOS. ERICK also forgets the word pairs with it. If the word is in the built-in dictionary, ERICK can still suggest it: [block it](#blocking-a-word) to stop that.
- **Clear All Learned Words** forgets all words and word pairs of the language that you see. ERICK asks first, because you cannot undo it.
- On iOS, the list shows only the words that the keyboard learned while **Allow Full Access** was on. Without it, the keyboard cannot share its words with the app.

#### Export and Import

- **Export** saves the words and word pairs of the language that you see in a file, and opens the share sheet. The file is plain text and can hold names and other private words. ERICK never sends it: you choose where it goes.
- **Import** adds the words of such a file to the language that the file names. If a word is there already, the higher count stays. Nothing is deleted.
- ERICK tells you how many words and word pairs it merged, and how many entries it skipped. If it cannot use the file, it says why, and changes nothing.

#### The File Format

The file is JSON in UTF-8, and you can edit it with a text editor:

```json
{
  "format": "erick-learned-words",
  "version": 1,
  "language": "ENGLISH",
  "words": [
    {"word": "erick", "count": 7, "added": true},
    {"word": "hello", "count": 3, "added": false}
  ],
  "pairs": [
    {"first": "hello", "second": "erick", "count": 4}
  ]
}
```

| Field | Meaning |
|---|---|
| `format` | Always `erick-learned-words` |
| `version` | Always `1` |
| `language` | `ENGLISH`, `SPANISH`, `PORTUGUESE`, `FRENCH`, `GERMAN`, `ITALIAN`, `NORWEGIAN_BOKMAL`, `DANISH`, `SWEDISH`, or `FINNISH` |
| `words` | The learned words. `word` is one word of up to 64 characters, without spaces or hyphens. `count` is how often you typed it, a whole number from 1; a number above 1000000 counts as 1000000. `added` puts the word higher in the suggestions; without it, ERICK uses `false`. In a language other than English, this counts only for a word that is not in ERICK's own dictionary. ERICK also sets it for a typed word that is not in its dictionary. |
| `pairs` | Two words that you typed one after the other, with their `count`. Both must be in `words`; ERICK skips a pair with another word. ERICK uses the pairs to suggest the next word. |

The order of the fields does not matter, and ERICK ignores fields that it does not know. It skips an entry that is not valid. The file can be up to 5 MB.

---

## Custom Layout Creator

### Creating a New Layout

1. Open the ERICK app → **Settings** → **Manage Custom Layouts**.
2. Choose one of:
   - **Create Blank** - starts with the Logical layout as a template.
   - **Duplicate from Built-In** - clone either Logical or Efficiency as a starting point.

   A copy of Logical has the special letters of the language that you type in, for example `ä`, `ö`, `ü` and `ß` in German. The layout keeps these letters when you change the language later.
3. **Name your layout** (1–30 characters).

### Editing a Layout

The editor presents a visual 8-direction grid for each left-dial direction:

- Click any cell to assign or change a character.
- Edit both **normal** and **shifted** character mappings.
- Each direction must have exactly 8 character entries.
- No duplicate characters within the normal or shifted map.

If ERICK cannot save the layout, the editor stays open and a message says why, for example which characters are in two places. Correct the layout and save it again.

### Saving

Custom layouts are saved locally on the device (Android DataStore / iOS App Group UserDefaults).

---

## Settings

Settings are organized into collapsible sections with short summaries so you can scan the page before opening the details.

### Start Here

- On Android, the settings screen begins with a short overview that points most users toward **Language**, **Dial Mode**, **Input Mode**, and **Accessibility** first.
- **Setup Wizard** asks a few questions and sets the fitting settings for you (see [Setup Wizard](#setup-wizard)).

### Setup Wizard

The button **Setup Wizard** is at the top of the settings: on Android, in the ERICK app on iOS, and in the keyboard's own settings on iOS. You can run it as often as you like, and still change each setting by hand.

The wizard opens with the answers that fit your settings. **Text size** has no answer when only some of its three settings are larger. The list **Settings that change** at the end shows each setting that **Apply** changes, with its new value. A setting that is not in the list stays as it is.

| Question | What the answers set |
|---|---|
| **Main typing setup** | **Controller first** selects **Full 8-direction layout** in the next question. On Android, **Controller first** and **Both** also set the controller dead zone to 25% and turn the Y-axis inversion off. **Touch first** leaves the controller settings alone. ERICK does not store this answer, so the wizard always opens with **Touch first** |
| **Dial preference** | **Larger targets** sets 6 sections, **Full 8-direction layout** sets 8. Only this answer sets the dial, and you can change it after another answer selected it |
| **Typing style** | **Fastest path** sets Quick Type, **Steadier confirmation** sets Steady Type. **One-Handed** sets One-Handed, and selects **Larger targets** in the question above |
| **Handedness** | Left-Handed Mode on or off |
| **Colors** | **Colorblind-safe palette** turns Colorblind Mode on. It keeps a colorblind-safe palette that you chose before, and uses Okabe-Ito in the place of Pastel or your own colors. **Standard** turns the mode off, and otherwise changes nothing |
| **Text size** | **Larger** sets Label Size and Preview and Suggestion Size to Large, and turns High Emphasis Preview on. An Extra Large size stays. When one of the three is larger and you choose **Standard**, all three go back to their defaults |

### Language

- Switch between English, Spanish, Portuguese, French, German, Italian, Norwegian Bokmål, Danish, Swedish, and Finnish
- Language entries and key settings titles keep the English name in parentheses so you can recover from an accidental language switch
- Non-English languages currently use logical-first maps with extra characters routed through language-aware logical or symbols slots
- Learned predictions stay isolated per language

### Dial Mode

- Switch between **8-section** and **6-section** dial geometry.
- Use this first if you need larger directional targets. [Text and Dial Size](#text-and-dial-size) makes the dials themselves larger.

### Layout

- Logical (A–Z), Efficiency, or any saved custom layout
- English keeps the dedicated Efficiency map; other languages currently fall back to the language-aware Logical map
- Manage Custom Layouts - open the layout editor. On iPhone, the editor is in the ERICK app, not in the settings inside the keyboard: a keyboard cannot type into its own fields.

### Appearance

- **Theme**: System Default, Light Mode, Dark Mode, AMOLED Black
  - AMOLED Black makes the keyboard pure black, which saves power on OLED screens. The text, icons and direction colors are those of Dark Mode, and the app's own screens use the normal dark theme
- **Keyboard Height**: a slider from 75% (Compact) to 150% (Large) in steps of 5%; the default is 100%
  - The dials stay round. In portrait on a phone they already fill the width, so a height above 100% adds space around them and does not make them larger. A smaller height can make them smaller.
  - Above 100%, the keyboard stops at 60% of the screen height, so in landscape the slider may have little or no effect above 100%. On Android, the keyboard also leaves 30% of the height free at every setting, so that the app above stays visible. On a phone in landscape, the slider then changes nothing.
  - The top bar keeps its height, and the emoji keyboard, the number pad and the phrase wheel have the same height as the dials.
- **Background Image**: a photo of your own behind the whole keyboard, also behind the emoji keyboard, the number pad and the phrase wheel
  - Tap **Choose Image** and pick a photo. ERICK shows the middle of it, and a small preview in the settings. On iOS, do this in the ERICK app: the keyboard's own settings can change the overlay and remove the image, but not choose or blur it.
  - **Overlay Opacity** puts a see-through layer between the photo and the keyboard, from 0% to 80%. It starts at 40%. Below 20%, text can be hard to read, and the settings say so.
  - **Overlay Style** sets the color of that layer. **Auto** is light in a light theme and dark in a dark theme. You can also choose **Dark** or **Light**.
  - **Blur** goes from 0 to 20 and starts at 0. It makes a busy photo calmer.
  - **Remove Image** deletes ERICK's copy of the photo and brings back the normal background.
  - The photo also replaces the black background of the AMOLED Black theme. It does not show in the ERICK app itself.
- **Font**: System Default, Verdana, Georgia, OpenDyslexic
- **Custom Colors**: **Pastel**, with softer colors, or **Create Your Own**, a palette with your own eight colors, one for each direction of the dial. With 6 sections, the editor shows the six colors that the dial uses, with their directions, and the other two stay stored
  - Tap **Edit Colors**, choose a direction, and change its color: on Android with the sliders, on iPhone with the color picker, and on both with a hex color or with R, G and B from 0 to 255. **Save** stores the colors, and Back leaves the old ones.
  - On iPhone, change the colors in the ERICK app: a keyboard cannot type into its own fields. In the keyboard's own settings you choose the palette.

### Accessibility

- **Colorblind Mode** - toggle on to reveal color palette options:

| Palette | Best For |
|---|---|
| **Okabe-Ito** | All types of color blindness (universal) |
| **Deuteranopia** | Green-blind users |
| **Protanopia** | Red-blind users |
| **Tritanopia** | Blue-blind users |

Pastel and your own palette are under [Appearance](#appearance), **Custom Colors**. One of them and Colorblind Mode cannot be on together: when you choose one, the other goes off.

- **Left-Handed Mode** - mirrors the joystick positions
- **Text and Dial Size** - larger labels, a larger preview, and larger dials, each on its own (see [Text and Dial Size](#text-and-dial-size)). In the keyboard's own settings on iOS, the same four settings are directly under Accessibility, without the preview

### Feedback

- **Haptic Feedback** - vibration for your actions on the keyboard, and controller rumble on supported hardware; off by default. This switch turns all types below on or off.
- **Customize Haptics** - shown while Haptic Feedback is on. Set each type of action to Off, Light, Medium or Strong. ERICK plays the vibration once when you choose. **Reset to Defaults** brings back the defaults in this table. On iOS, these settings are in the keyboard's own settings, not in the ERICK app.

| Type | When | Pattern | Default |
|---|---|---|---|
| **Letters** | A character or an emoji is typed | One short pulse | Light |
| **Utility Keys** | Space, Enter, Shift, a single Backspace, cursor keys | One longer pulse | Medium |
| **Suggestions** | You tap a suggestion | Two short pulses | Light |
| **Errors** | A chord has no character | One long pulse | Strong |
| **Mode Changes** | You switch Caps Lock, Symbols, the emoji panel, the number pad or the phrase wheel, or change the page of the pad or the wheel | One short pulse, then a longer one | Medium |
| **Held Delete** | Each deletion while you hold Backspace | One very short pulse | Light |

An iPhone cannot make a pulse longer, so there each type has its own kind of tap instead, for example a crisp one for Utility Keys and a soft one for Held Delete, and an error is three quick heavy taps. On an Android phone that cannot change its vibration strength, Light, Medium and Strong feel the same.

- **Typing Sounds** - system click sounds when typing

### Input Mode

- Quick Type, Steady Type, or One-Handed (see [Input Modes](#input-modes))
- **Auto-Capitalize** - automatically shifts after sentence boundaries, Enter/newline, and new empty fields, but never in a password; enabled by default
- **Double-Space for Period** - two quick Space swipes type a period and a space; enabled by default
- **Gamer Mode** - adds a button for a wheel of ready-made phrases, with **Send at Once** and **Phrases** (see [Gamer Mode](#gamer-mode)); off by default

### Prediction

- **Prediction Domain** - General, Conversation, Productivity, Accessibility, or Gaming: the kind of English words ERICK suggests first
- **Blocked Words** - the words ERICK never suggests; add, unblock, or clear them (see [Blocking a Word](#blocking-a-word))
- **Learned Words** - the words ERICK learned from you; search, add, delete, clear, export, or import them (see [Your Learned Words](#your-learned-words))

### Controller

- **Android**: Adjust controller dead zone, invert the Y-axis if needed, and open **Controller Diagnostics** for live stick feedback. The diagnostics screen also includes a local **Confusion Drill** that records only aggregate expected-versus-resolved direction buckets for the current session, with no typed text or raw stick traces stored. When **Haptic Feedback** is enabled, supported controllers can also rumble on controller-typed input.
- **iOS**: Controller behavior follows the active system connection and the same lesson flow, but controller calibration is currently documented through the host app workflow rather than a dedicated diagnostics screen. When **Haptic Feedback** is enabled and the keyboard extension can access the controller directly, supported controllers can also rumble on controller-typed input.

### Privacy and Security

- Privacy details are kept in a separate info view so the main settings screen stays easier to scan.
- Both apps and the settings inside the iOS keyboard give the same facts: see [Privacy](#privacy).

---

## Text and Dial Size

Open the ERICK app, then **Settings → Accessibility → Text and Dial Size**. The top of the screen shows the keyboard with the sizes you choose. Touch the dials to try them: nothing is typed, and the keyboard does not have to be turned on.

| Setting | Choices | Use it when |
|---|---|---|
| **Label Size** | Default, Large, Extra Large | the letters and action names on the dials are hard to read |
| **Preview and Suggestion Size** | Default, Large, Extra Large | the characters or the suggested words in the top bar are hard to read |
| **Dial Size** | Default, Large, Maximum | you often miss a direction |
| **High Emphasis Preview** | on or off | you lose sight of the active character |

- The settings do not change each other, and the keyboard keeps its height.
- A label grows only as far as its segment allows, so in the narrow segments near the center it grows less, or not at all.
- The top bar keeps its height too, so a long word grows less than a short one. A word that is too long for its place gets smaller, so that it always fits.
- Larger dials use the empty space around them. How much they grow depends on your phone.
- High Emphasis Preview gives the preview a strong border, and dims the other labels while you use a dial. It also makes the active character larger where the bar has room. With an Extra Large preview, or with very large system text on Android, the character already fills the height of the bar and does not grow more.

**With other settings:**

- **6-Section Dial Mode**: for the largest targets, turn it on. Its segments are larger than a dial size can make them, and labels have more room to grow. You can use both together.
- **One-Handed**: the sizes work the same way. High Emphasis Preview helps you see the locked row.
- **Controller**: you do not touch the dials, so a larger preview helps more than larger dials.

---

## Accessibility Features

ERICK includes:

- **Large touch targets** - two dials instead of dozens of tiny keys
- **Text and dial sizes** - larger labels, preview, suggestions, and dials, each on its own, and a high emphasis preview
- **Left-handed mode** - mirrors the joystick layout so the character dial sits under the dominant thumb
- **Colorblind-safe palettes** - 4 palettes designed for different types of color vision, plus Pastel and a custom palette editor
- **Dyslexia-friendly fonts** - OpenDyslexic (both platforms)
- **Controller support** - physical game controller input for users who cannot use touchscreens
- **One-handed typing mode** - lock one dial and type entirely with the other
- **Haptic feedback** - optional vibration with its own pattern and strength for each type of action, so you can tell them apart by feel
- **Visual indicators** - floating shift / caps / symbols badge plus the color-coded preview bar

These are not extra add-ons. They are part of the main design of the keyboard.

---

## Physical Controller Support

ERICK supports physical game controllers (DualShock 4, Xbox, 8BitDo, and others) as an alternative to touchscreen input.

### Setup

- **Android**: Pair your controller via Bluetooth or USB. The left and right analog sticks map directly to the on-screen dials. Controller and touch input can be used simultaneously.
- **iOS**: Pair your controller via Bluetooth. Open the ERICK host app - it will detect the controller and bridge input to the keyboard extension via the shared App Group. This works while iOS keeps the ERICK app running. iOS can stop the app soon after you leave it, and nobody has tried a controller with a game yet.

### How It Works

- **Left analog stick** → left dial direction
- **Right analog stick** → right dial direction
- A dead zone of 0.25 prevents accidental input from stick drift.
- With **Haptic Feedback** enabled, controller-originated input still uses the normal key vibration and can also rumble supported controllers, with the strengths from **Customize Haptics**.
- You can switch freely between touch and controller input.
- While you do not see the keyboard, the controller types nothing. On Android, its input then goes to the app. On iPhone, the same applies while the settings of the keyboard are open.
- When the controller disconnects while you hold a stick, ERICK types nothing.
- When you hold a stick while the controller or the keyboard goes away, neither stick does anything until both were in the center at the same time. Touch works all the time.

---

## Privacy

ERICK is designed to work fully offline.

- No internet permission
- No cloud typing service
- No analytics or tracking SDKs

- **ERICK does not send what you type to anybody.** When you [export your learned words](#export-and-import), you make a file yourself and choose where it goes.
- **On your device, ERICK stores** the words that it learns, the words that you block, your phrases for gamer mode, and your recent emojis. It also stores your settings, custom layouts, practice progress, and background image.
- **You can see and delete the learned words** in the settings of the ERICK app: see [Your Learned Words](#your-learned-words).
- **On Android, the cloud backup** contains your settings and phrases. It does not contain the learned words, the blocked words, and the recent emojis. A direct transfer to a new phone takes them along, from Android 9 on.
- **A backup of your iPhone or iPad**, also in iCloud, contains the learned words, the blocked words, the recent emojis, your settings, and your phrases.
- **Version 2.2.0** has no screen for the learned words. On Android, it also learns what you type in a password field, and the cloud backup contains the learned words and the recent emojis.

If you choose a background image, ERICK keeps a small copy of that one photo on your device, without its location data and outside backups. It cannot see your other photos.

---

## Troubleshooting

### Another keyboard on the lock screen after a restart (Android)

After you restart your phone, Android shows a system keyboard for your password. This is normal: Android opens the settings of ERICK only after the first unlock. ERICK is back as soon as you unlock the phone.

### The keyboard does not appear

- **Android**: Verify ERICK is enabled in **Settings → System → Languages & input → On-screen keyboard**. Restart the device if it still does not appear.
- **iOS**: Ensure the keyboard is added in **Settings → General → Keyboard → Keyboards** and that **Allow Full Access** is enabled.

### The wrong characters appear

- Check which layout is active (Logical, Efficiency, or a custom layout) in Settings → Layout.
- If you are using a custom layout, confirm that its character mappings are correct.

### Suggestions are missing

- Suggestions appear while typing letters. They do not activate for symbols or numbers.
- Predictions show in the suggestion bar when both dials are at rest.
- Suggestions pause while the emoji keyboard, the number pad or the phrase wheel is open. Tap `ABC` to return to the dial keyboard.
- ERICK shows no suggestions in a password field and, on Android, in a private browser tab. On a web page, and in some apps, the text fields after a password that already have text can also get no suggestions, until you go to an empty field.
- If one word is missing, check **Settings → Prediction → Blocked Words**.

### Controller input is not working

- **Android**: Ensure the controller is paired in Bluetooth settings and recognized by the system. If it still feels wrong, open **Controller Diagnostics** to inspect live stick input, dead zone, and Y-axis inversion.
- **iOS**: The controller must be connected to the **host app** (not just the keyboard extension). Open the ERICK app and verify the controller shows as connected. The bridge transfers input to the keyboard extension while iOS keeps the app running. If the controller stops, open the ERICK app again.

### Controller typing has no rumble

- Ensure **Haptic Feedback** is enabled in Settings → Feedback, and that the type of action is not Off under **Customize Haptics**.
- **Android**: Some controllers do not expose a hardware vibrator. In that case typing still works and the phone or tablet still provides the normal ERICK haptic feedback.
- **iOS**: Controller rumble requires the keyboard extension to have direct access to the controller's GameController haptics. Bridge-only controller input still types normally, but may not expose hardware rumble.

### Backspace deletes too much

- Accelerating backspace kicks in after holding for 300 ms. For single-character deletion, swipe to the left and let go quickly.
- The `⌫` buttons of the emoji keyboard and the number pad use the same hold timing.

### One-Handed mode feels unusual

- One-Handed mode intentionally changes how chords are entered. The left dial locks a direction on release, then the right dial completes each chord.
- If this is not what you want, switch back to Quick Type or Steady Type in Settings → Input Mode.

### Settings not persisting on iOS

- Ensure **Allow Full Access** is enabled for the keyboard extension. Without it, the keyboard cannot read from shared App Group storage.

---

## Final Note

ERICK is meant to be learned over time. Most users will feel more comfortable after a short practice period, especially when starting with the Logical layout and then moving to faster layouts later if they want to.

For bugs or feature requests, open an issue on the [GitHub repository](https://github.com/vatsalunadkat/ERICKeyboard).
