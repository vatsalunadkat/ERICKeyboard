# ERICK-154 - Predictor Trust, Suggestion Clarity, And Domain Assistance

| Field | Value |
|---|---|
| **Status** | In Progress |
| **Type** | Story |
| **Priority** | High |
| **Story Points** | 8 |
| **Assignee** | Vatsal Unadkat |
| **Sprint** | Backlog |
| **Parent Epic** | ERICK-77 Kotlin Shared Core |
| **Labels** | feature, prediction, shared, android, ios, trust, research-followup |
| **Dependencies** | Build on ERICK-148 learned prediction persistence and the ERICK-151 Branch 6 findings about trust, visibility, and domain fit |

---

## Objective

Make ERICK's prediction system easier to trust and more useful in real typing by clarifying what suggestions mean, where they come from, and how domain-specific vocabulary can be added without moving layouts around.

---

## Why This Ticket Exists

- The shared predictor already learns locally, but the product does not explain its behavior very clearly.
- ERICK-151 Branch 6 found that the next predictor win is not a new optimizer objective. It is better trust, visibility, and domain fit.
- Domain-aware help is lower-risk and more immediately useful than more automatic layout changes.

---

## Current Surfaces To Build On

### Shared
- `android/shared/src/commonMain/kotlin/WordPredictionEngine.kt`
- `android/shared/src/commonMain/kotlin/KeyboardStateMachine.kt`
- `android/shared/src/commonMain/kotlin/KeyboardContracts.kt`

### Platform UI
- Android suggestion surfaces in `MyInputMethodService.kt`
- Help and learning copy on Android and iOS

---

## Proposed Scope

### 1. Clarify Suggestion Types

Users should be able to tell whether ERICK is showing:

- a completion of the current word
- a correction candidate
- a next-word suggestion

This can be done through lightweight labeling, ordering, or visual treatment, but it must stay readable in the current keyboard-height budget.

### 2. Improve Prediction Explainability

Add short help or quickstart copy that explains:

- how learned suggestions are created
- when a suggestion replaces the current word versus appends a next word
- that learning stays local to the device

### 3. Add Opt-In Domain Assistance

Introduce a small first pass of optional domain packs or vocabulary bundles that improve suggestions for specific contexts without touching the layout itself.

Examples:

- conversational texting
- productivity / office writing
- accessibility / assistive communication
- controller / gaming terminology

This should be opt-in and local-first.

### 4. Keep Learned Profiles Compatible With Future Language Work

Prediction profile storage should be reviewed for basic versioning and future compatibility so ERICK-140 does not have to undo this ticket later.

That does not mean shipping multilingual prediction here. It means avoiding another dead-end serialization format.

---

## Guardrails

- No optimizer-coupled prediction scoring
- No silent correction policy changes that conflict with the Branch 5 `No-Go`
- No automatic layout changes or hidden personalization

---

## Acceptance Criteria

- [ ] Users can distinguish completion, correction, and next-word suggestion behavior clearly enough to build trust
- [x] Help or quickstart copy explains how ERICK prediction works in plain language
- [x] At least one opt-in domain assistance path exists without requiring a network service
- [x] Learned prediction data remains local and compatible with future multi-language profile work. ERICK sends it nowhere; a backup of the iPhone contains it, see the notes below
- [x] Shared predictor behavior remains authoritative across Android and iOS
- [x] The ticket does not introduce silent correction or automatic layout mutation

---

## Implementation Notes

- **Suggestion types:** the shared `Suggestion` has a text, a type and a `typedLength`. A completion shows its new letters in bold, a correction has a line under it, and a next word looks as before. TalkBack and VoiceOver say the type and the word.
- **A changed letter always has a mark:** when ERICK adds letters, the word is a completion and the new letters are bold, also when an accent in the typed letters changes ("telef" and "teléfono"). The predictor does not suggest such a word today, because a correction has only one mistake. When it adds none but changes a letter or an accent ("manana" and "mañana"), the word is a correction with the line. Only a change between small and capital letters gives no mark.
- **Size:** a suggestion that is too wide for its cell gets smaller, also below its size at Default, so that the bar never cuts it off.
- **No next word known:** ERICK shows common words of the language in small letters. The sentence starters, such as "Hello", show only at the start of a sentence, by the rule of auto-capitalization. There they come before the next words of the last word: "This is my name. " does not give "is". An opening sign such as "¿" or a quote does not end the start of a sentence. The starters of a domain follow the same rules.
- **Space behind a sign:** a tap behind an opening sign gives "¿Hola", without a space. Only in French, "«" gets one. A quote that closes gets a space: "'yes,' and".
- **Limit at the start of a sentence:** when an app does not answer what is before the cursor, ERICK cannot know the place in the sentence. It then shows the sentence starters.
- **Help:** the section "How Suggestions Work" is in the help on both platforms, and the User Guide has the same facts.
- **Domains:** the four domains (Conversation, Productivity, Accessibility and Gaming) were there before. This ticket adds none.
- **Backup on Android:** the cloud backup leaves out the learned words, the blocked words and the recent emojis. The last two moved into a DataStore file of their own, `typed_content`, because the backup rules work on whole files. A direct transfer keeps all three from Android 9 on. Android 8.1 and lower have one rule for both ways, so there a transfer leaves them out too.
- **Backup on iPhone:** the learned words, the blocked words and the recent emojis are in the App Group settings, and a backup of the iPhone, also in iCloud, contains them. This ticket does not change that. The iOS texts and the User Guide say it.
- **Privacy texts:** both apps and the iOS keyboard show the same sentences, from `PrivacyTexts` in the shared module. `docs/privacy-policy.html` is not part of this ticket.
- **Stored profile:** a language, a line, a section or a column from a newer version stays in the stored text when ERICK saves. A deleted word takes away an unknown line only when the first column of the line has the word, and never a line of `[meta]`.
- The box that is still open needs people who use ERICK. Also not checked yet: the screen readers by ear, and a cloud backup and a direct transfer on Android.