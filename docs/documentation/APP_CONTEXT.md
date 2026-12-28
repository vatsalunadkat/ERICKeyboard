# ERICK - Application Context & Architecture

Canonical source note: the repo-root `APP_CONTEXT.md` is authoritative, and `docs/documentation/APP_CONTEXT.md` is a mirrored copy for docs navigation. Update the root file first, then copy it with `python3 scripts/check_ai_docs.py --write`; never edit the docs copy by hand.

**Version**: 2.2.0  
**Last Updated**: May 17, 2026  
**Project**: Ergonomic Radial Inclusive Controller Keyboard (ERICK)
**Distribution**: Android is live on Google Play at `https://play.google.com/store/apps/details?id=com.vatoo.erick`; the iOS App Store release is coming soon.

## Executive Summary

ERICK is a cross-platform keyboard system for Android and iOS that replaces rows of tiny keys with two large directional controls. Users type by combining left and right movements into character chords using touch or a physical game controller. The application uses Kotlin Multiplatform to share core keyboard logic between Android and iOS implementations, including layout handling, emoji-mode routing, prediction, accessibility behavior, controller support, guided practice, and locally learned suggestion behavior.

## Architecture Overview

### High-Level System Architecture
```
┌─────────────────────────────────────────────────────────┐
│                 Platform Layer (UI/OS)                  │
│  ┌─────────────────────┐      ┌─────────────────────┐   │
│  │   Android IME       │      │   iOS Extension     │   │
│  │  - MyInputMethod    │      │  - KeyboardView     │   │
│  │    Service          │      │    Controller       │   │
│  │  - JoystickView /   │      │  - KeyboardContainer│   │
│  │    EmojiPanelView   │      │    View + Emoji UI  │   │
│  │  - DataStore prefs  │      │  - App Group prefs  │   │
│  └──────────┬──────────┘      └──────────┬──────────┘   │
└─────────────┼────────────────────────────┼──────────────┘
              │                            │
              └──────────┬─────────────────┘
                         │
┌────────────────────────▼────────────────────────────────┐
│          Shared Module (Kotlin Multiplatform)           │
│  ┌─────────────────────────────────────────────────┐    │
│  │  KeyboardStateMachine                           │    │
│  │  - Chord input processing & state tracking      │    │
│  │  - Word buffer management                       │    │
│  │  - Suggestion orchestration                     │    │
│  │  - Accelerating backspace logic                 │    │
│  │  - Controller input normalization               │    │
│  │  - Punctuation-aware suggestion acceptance      │    │
│  └─────────────────────────────────────────────────┘    │
│  ┌─────────────────────────────────────────────────┐    │
│  │  KeyboardLogic                                  │    │
│  │  - Direction mapping (8-way and 6-way radial)   │    │
│  │  - Character resolution (Logical/Efficiency)    │    │
│  │  - Custom layout support                        │    │
│  │  - Symbols mode chord maps (6-section)          │    │
│  └─────────────────────────────────────────────────┘    │
│  ┌─────────────────────────────────────────────────┐    │
│  │  WordPredictionEngine                           │    │
│  │  - Trie-based word completions                  │    │
│  │  - Bigram next-word predictions                 │    │
│  │  - Edit-distance autocorrect (also swaps)       │    │
│  │  - ~700 word dictionary with frequency tiers    │    │
│  │  - Learned word profile + persisted bigrams     │    │
│  └─────────────────────────────────────────────────┘    │
│  ┌──────────────────────────────────────────────────┐   │
│  │  KeyboardContracts                               │   │
│  │  - Interfaces and data classes                   │   │
│  │  - Platform abstractions (KeyboardActionDelegate)│   │
│  └──────────────────────────────────────────────────┘   │
│  ┌─────────────────────────────────────────────────┐    │
│  │  ColorPalettes                                  │    │
│  │  - Standard, 4 colorblind-safe, Pastel, custom  │    │
│  │  - Direction-to-color mapping                   │    │
│  └─────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────┘
```

### High-Level System Architecture (Mermaid)

```mermaid
graph TB
    subgraph Platform["Platform Layer (UI / OS)"]
        subgraph Android["Android IME + Host App"]
            A1[MyInputMethodService]
            A2[JoystickView + EmojiPanelView]
            A3[SettingsActivity / SettingsScreen / MainSettingsContent]
            A4[MainActivity]
            A5[PreferencesManager - DataStore]
            A6[PracticeHubActivity]
            A7[ControllerDiagnosticsActivity]
            A8[HelpActivity]
        end
        subgraph iOS["iOS Keyboard Extension + Host App"]
            I1[KeyboardViewController]
            I2[KeyboardContainerView + JoystickView + EmojiPanelView]
            I3[SettingsView - Extension]
            I4[ContentView + PracticeHubView]
            I5[App Group UserDefaults]
            I6[ControllerBridge]
            I7[HelpView]
        end
    end

    subgraph Shared["Shared Module - Kotlin Multiplatform"]
        S1[KeyboardStateMachine]
        S2[KeyboardLogic]
        S3[WordPredictionEngine]
        S4[KeyboardContracts - Interfaces & Enums]
        S5[ColorPalettes - 7 Palettes incl. Custom]
        S6[CustomLayout + CustomLayoutSerializer]
        S7[KeyboardFactory - iOS Init Helper]
        S8[KeyboardLanguageProfiles + PredictionProfileBundle]
        S9[ControllerInputProcessor + ErickAppTranslations]
    end

    A1 -->|implements KeyboardActionDelegate| S4
    A1 -->|handleTouch| S1
    A1 -->|chord resolution| S2
    A2 -->|touch dx,dy| A1
    A3 -->|language/theme/font/controller prefs| A5
    A5 -->|Flow updates| A1
    A4 -->|opens practice hub| A6
    A4 -->|opens diagnostics| A7
    A4 -->|opens help| A8
    A7 -->|reuses shared controller normalization| S9

    I1 -->|implements KeyboardActionDelegate| S4
    I1 -->|handleTouch| S1
    I6 -->|controller stick data via App Group| I1
    I2 -->|touch dx,dy| I1
    I3 -->|preferences| I5
    I5 -->|settings read| I1
    I4 -->|starts controller bridge| I6
    I4 -->|opens help| I7

    S1 -->|resolveChord| S2
    S1 -->|getSuggestions| S3
    S1 -->|commitText / sendInputAction| S4
    S1 -->|language switching + learned profile bundle| S8
    S2 -->|custom layout lookup| S6
    S2 -->|language-aware overlays| S8
    S2 -->|palette colors| S5
    S3 -->|localized base dictionaries| S8
    A3 -->|shared app translations| S9
    I3 -->|shared app translations| S9
```

### AI-First Change Routing

```mermaid
flowchart TD
    Start[Behavior or UX change request] --> Decision{What changed?}
    Decision -->|Chord geometry, preview order, utility mapping| Logic[KeyboardLogic.kt\nKeyboardLogicTest.kt]
    Decision -->|Controller normalization, assisted lock, suggestion state| ControllerFlow[ControllerInputProcessor.kt\nKeyboardStateMachine.kt\nControllerInputProcessorTest.kt\nKeyboardStateMachineTest.kt]
    Decision -->|Prediction ranking, language dictionaries, learning, persistence| Predictor[WordPredictionEngine.kt\nWordPredictionEngineLearningTest.kt]
    Decision -->|Language selection, diacritics, profile bundling, shared translations| Language[KeyboardLanguageProfiles.kt\nPredictionProfileBundle.kt\nErickAppTranslations.kt]
    Decision -->|Android IME behavior or suggestion taps| AndroidIME[MyInputMethodService.kt\nEmojiPanelView.kt]
    Decision -->|Android settings, setup wizard, custom layout, palette| AndroidSettings[SetupWizard.kt\nMainSettingsContent.kt\nSetupWizardDialog.kt\nSettingsScreen.kt\nCustomLayoutListScreen.kt\nCustomLayoutEditorScreen.kt\nCustomPaletteEditorScreen.kt]
    Decision -->|Android host quickstart, help, practice, diagnostics| AndroidHost[MainActivity.kt\nMainScreenContent.kt\nPracticeHubActivity.kt\nHelpActivity.kt\nControllerDiagnosticsActivity.kt]
    Decision -->|iOS keyboard extension behavior or settings| IosExtension[KeyboardViewController.swift\nKeyboardContainerView.swift\nEmojiPanelView.swift\nSettingsView.swift\nSetupWizardView.swift]
    Decision -->|iOS host quickstart, practice, help, settings| IosHost[ContentView.swift\nLearningHubViews.swift\nHelpView.swift\nSettingsView.swift\nCustomPaletteEditorView.swift\nSetupWizardView.swift]
    Decision -->|User-facing docs or architecture drift| Docs[APP_CONTEXT.md\nREADME.md\nUser_Guide.md\nJira tickets]
```

### Detailed Class Diagram - Shared Module

```mermaid
classDiagram
    class KeyboardStateMachine {
        -delegate: KeyboardActionDelegate
        -coroutineScope: CoroutineScope
        -keyboardLogic: KeyboardLogic
        -predictor: WordPredictionEngine
        -currentLanguage: KeyboardLanguage
        -predictionProfilesByLanguage: Map
        +currentMode: KeyboardMode
        +leftHandedMode: Boolean
        +isNextWordMode: Boolean
        +handleTouch(x, y, isLeft, actionDown, actionUp)
        +fireChord()
        +getPreviewCharacter(): String
        +acceptSuggestion(suggestion, textBeforeCursor, textAfterCursor): SuggestionAcceptance
        +updateSuggestions()
        +setKeyboardLanguage(language: KeyboardLanguage)
        +setBlockedWords(words: Set~String~)
        +refreshPredictionProfile()
        +refreshCurrentWord()
        +startNewField()
        +setPrivateField(isPrivate: Boolean)
        +setFieldAllowsLearning(allowsLearning: Boolean)
        +setLayoutType(type: LayoutType)
        +setCustomLayout(layout: CustomLayout)
        +setControllerDeadZone(dz: Float)
    }

    class KeyboardLogic {
        +activeLanguage: KeyboardLanguage
        +getDirectionFromXY(x, y): Direction
        +getChordResult(left, right, mode, layout?): Any?
        +getSingleSwipeResult(dir, mode, layout?): Any?
        +getPreviewItems(dir, mode, layout?): List
    }

    class WordPredictionEngine {
        +createWithDefaultDictionary(language: KeyboardLanguage): WordPredictionEngine
        +getSuggestions(currentWord, limit): List~String~
        +getNextWordSuggestions(prevWord, limit, isSentenceStart): List~String~
        +getDefaultSuggestions(limit): List~String~
        +setBlockedWords(words: Set~String~)
        +learnWord(word, count, userAdded)
        +learnBigram(previousWord, nextWord, count)
        +exportLearnedProfile(): String
        +importLearnedProfile(serializedProfile: String)
    }

    class KeyboardContracts {
        <<interface>> KeyboardActionDelegate
        <<enum>> Direction
        <<enum>> KeyboardMode
        <<enum>> LayoutType
        <<enum>> InputAction
        <<enum>> KeyboardLanguage
        <<enum>> ControllerButton
    }

    class KeyboardLanguageProfiles {
        <<object>>
        +profile(language: KeyboardLanguage): KeyboardLanguageProfile
        +supportsEfficiencyLayout(language: KeyboardLanguage): Boolean
    }

    class PredictionProfileBundle {
        <<object>>
        +serialize(profiles: Map): String
        +deserialize(serialized: String): Map
    }

    class LearnedWords {
        <<object>>
        +words(bundle, language): List~LearnedWord~
        +search(words, query): List~LearnedWord~
        +addWord(bundle, language, word): String
        +deleteWord(bundle, language, word): String
        +clearWords(bundle, language): String
        +exportFile(bundle, language): String
        +readFile(text): LearnedWordsFile
        +merge(bundle, file): String
    }

    class KeyboardActionDelegate {
        <<interface>>
        +commitText(text: String)
        +sendInputAction(action: InputAction)
        +replaceTextBeforeCursor(charsToDelete: Int, text: String)
        +onModeChanged(mode: KeyboardMode)
        +onHapticFeedback(type: HapticType)
        +onSuggestionsUpdated(suggestions: List)
        +getCurrentWordPrefix(): String
        +loadPredictionProfile(): String
        +savePredictionProfile(serializedProfile: String)
    }

    class ColorPalettes {
        <<object>>
        +getPalette(type: ColorPaletteType): List~ColorEntry~
    }

    class CustomLayout {
        +name: String
        +singleSwipeNormalMap: Map
        +singleSwipeShiftedMap: Map
        +chordNormalMap: Map
        +chordShiftedMap: Map
    }

    class CustomLayoutManager {
        -storage: CustomLayoutStorage
        +getAllLayouts(): List~CustomLayout~
        +saveLayout(layout: CustomLayout)
        +deleteLayout(name: String)
    }

    class CustomLayoutSerializer {
        <<object>>
        +serialize(layout: CustomLayout): String
        +deserialize(json: String): CustomLayout
    }

    class KeyboardFactory {
        <<object>>
        +createEngine(delegate: KeyboardActionDelegate): KeyboardStateMachine
    }

    KeyboardStateMachine --> KeyboardLogic : uses
    KeyboardStateMachine --> WordPredictionEngine : uses
    KeyboardStateMachine --> PredictionProfileBundle : persists
    LearnedWords --> PredictionProfileBundle : changes the stored text
    KeyboardStateMachine --> KeyboardActionDelegate : calls delegate
    KeyboardLogic --> KeyboardLanguageProfiles : resolves overlays
    WordPredictionEngine --> KeyboardLanguageProfiles : loads resources
    KeyboardLogic --> CustomLayout : optional layout
    KeyboardLogic --> ColorPalettes : palette lookup
    CustomLayoutManager --> CustomLayoutSerializer : JSON conversion
    KeyboardFactory --> KeyboardStateMachine : creates
```

### Class Diagram - Android Platform Layer

```mermaid
classDiagram
    class MyInputMethodService {
        -stateMachine: KeyboardStateMachine
        -leftJoystick: JoystickView
        -rightJoystick: JoystickView
        -serviceScope: CoroutineScope
        -preferencesManager: PreferencesManager
        +onCreate()
        +onDestroy()
        +commitText(text: String)
        +sendInputAction(action: InputAction)
        +replaceTextBeforeCursor(charsToDelete: Int, text: String)
        +onModeChanged(mode: KeyboardMode)
        +onHapticFeedback(type: HapticType)
        +onSuggestionsUpdated(suggestions: List)
    }

    class JoystickView {
        -keyboardMode: KeyboardMode
        +onDraw(canvas: Canvas)
        +onTouchEvent(event: MotionEvent): Boolean
        +updateThumb(dx, dy)
        +resetThumb()
    }

    class MainActivity {
        +onCreate(savedInstanceState: Bundle?)
    }

    class SettingsActivity {
        +onCreate(savedInstanceState: Bundle?)
    }

    class PreferencesManager {
        +layoutType: Flow~String~
        +theme: Flow~String~
        +font: Flow~String~
        +colorPalette: Flow~String~
        +leftHanded: Flow~Boolean~
        +customLayoutId: Flow~String~
        +createCustomLayoutStorage(): AndroidCustomLayoutStorage
    }

    MyInputMethodService ..|> KeyboardActionDelegate : implements
    MyInputMethodService --> JoystickView : touch dispatch
    MyInputMethodService --> PreferencesManager : observes
    SettingsActivity --> PreferencesManager : writes
```

### Class Diagram - iOS Platform Layer

```mermaid
classDiagram
    class KeyboardViewController {
        -stateMachine: KeyboardStateMachine
        -viewModel: KeyboardViewModel
        -keyboardLogic: KeyboardLogic
        +viewDidLoad()
        +commitText(text: String)
        +sendInputAction(action: InputAction)
        +replaceTextBeforeCursor(charsToDelete: Int, text: String)
        +onModeChanged(mode: KeyboardMode)
        +onHapticFeedback(type: HapticType)
        +handleTouch(dx, dy, isLeft, isDown, isUp)
    }

    class KeyboardViewModel {
        +previewText: String
        +previewItems: [KeyboardPreviewItem]
        +keyboardMode: WheelMode
        +suggestions: [String]
        +isLeftHanded: Bool
        +isDarkMode: Bool
        +fontPreference: String
        +resolvedFont: Font
    }

    class JoystickView_SwiftUI {
        +direction: WheelDirection
        +mode: WheelMode
        +onTouch: Closure
    }

    class ControllerBridge {
        +shared: ControllerBridge
        +start()
        +stop()
        -pollStickData()
        -writeToAppGroup()
    }

    class SettingsView_Extension {
        -expandedSection: String?
        +mainSettingsForm: View
    }

    class IOSCustomLayoutStorage {
        +loadAll(): [CustomLayout]
        +save(layout: CustomLayout)
        +delete(name: String)
    }

    KeyboardViewController ..|> KeyboardActionDelegate : implements
    KeyboardViewController --> KeyboardViewModel : updates
    KeyboardViewController --> JoystickView_SwiftUI : touch events
    KeyboardViewController --> ControllerBridge : controller polling
    SettingsView_Extension --> IOSCustomLayoutStorage : manages layouts
```

### Sequence Diagram - Chord Input (Touch → Character)

```mermaid
sequenceDiagram
    participant User
    participant JoystickView
    participant IMEService as MyInputMethodService / KeyboardViewController
    participant SM as KeyboardStateMachine
    participant Logic as KeyboardLogic
    participant WPE as WordPredictionEngine
    participant TextField

    User->>JoystickView: Touch & swipe left dial (direction N)
    JoystickView->>IMEService: onTouch(dx, dy, isLeft=true, down=true)
    IMEService->>SM: handleTouch(dx, dy, isLeft=true, down, up=false)
    SM->>Logic: getDirectionFromXY(dx, dy) → Direction.N
    Note over SM: Store leftDirection = N

    User->>JoystickView: Touch & swipe right dial (direction E)
    JoystickView->>IMEService: onTouch(dx, dy, isLeft=false, down=true)
    IMEService->>SM: handleTouch(dx, dy, isLeft=false, down, up=false)
    SM->>Logic: getDirectionFromXY(dx, dy) → Direction.E
    Note over SM: Store rightDirection = E

    User->>JoystickView: Release the right dial (Quick Type)
    JoystickView->>IMEService: onTouch(0, 0, isLeft, down=false, up=true)
    IMEService->>SM: handleTouch(0, 0, isLeft, false, true)
    SM->>SM: fireChord()
    SM->>Logic: getChordResult(N, E, NORMAL) → "m"
    SM->>IMEService: delegate.commitText("m")
    IMEService->>TextField: insertText("m")
    SM->>WPE: getSuggestions("m", 3)
    WPE-->>SM: ["my", "me", "make"]
    SM->>IMEService: delegate.onSuggestionsUpdated(["my", "me", "make"])
```

### Sequence Diagram - Settings Change (UI → Persistence → Keyboard)

```mermaid
sequenceDiagram
    participant User
    participant SettingsUI as SettingsScreen / SettingsView
    participant Prefs as PreferencesManager / UserDefaults
    participant IME as MyInputMethodService / KeyboardViewController
    participant SM as KeyboardStateMachine

    User->>SettingsUI: Select "Efficiency" layout
    SettingsUI->>Prefs: write layoutType = "efficiency"
    Prefs-->>IME: Flow emits "efficiency" (Android) / UserDefaults read (iOS)
    IME->>SM: setLayoutType(LayoutType.EFFICIENCY)
    Note over SM: All subsequent chords use Efficiency layout maps
    SM-->>IME: Layout updated (preview data changes)
    IME-->>User: Keyboard reflects new layout immediately
```

### Sequence Diagram - Word Prediction & Suggestion Tap

```mermaid
sequenceDiagram
    participant User
    participant SuggestionBar
    participant IME as MyInputMethodService / KeyboardViewController
    participant SM as KeyboardStateMachine
    participant WPE as WordPredictionEngine
    participant TextField

    Note over User: User has typed "hel" via chords
    SM->>WPE: getSuggestions("hel", 3)
    WPE-->>SM: ["hello", "help", "held"]
    SM->>IME: onSuggestionsUpdated(["hello", "help", "held"])
    IME->>SuggestionBar: Display ["hello", "help", "held"]

    User->>SuggestionBar: Tap "hello"
    SuggestionBar->>IME: onSuggestionTapped(0)
    IME->>SM: acceptSuggestion("hello")
    SM-->>IME: (charsToDelete=3, word="hello")
    IME->>TextField: deleteBackward() × 3
    IME->>TextField: insertText("hello")

    SM->>WPE: getNextWordSuggestions("hello", 3)
    WPE-->>SM: ["world", "there", "how"]
    SM->>IME: onSuggestionsUpdated(["world", "there", "how"])
```

### Technology Stack

**Cross-Platform:**
- Kotlin Multiplatform (KMP) - Shared business logic
- Coroutines - Async operations and state management

**Android:**
- Kotlin - Primary language
- Android IME Framework - Custom keyboard implementation
- XML Layouts + Canvas - JoystickView and keyboard UI
- DataStore - Type-safe preferences storage
- Material Design 3 - Settings UI components

**iOS:**
- Swift + SwiftUI - Keyboard extension UI
- UIInputViewController - Custom Keyboard Extension
- GameController framework - Physical controller support
- App Group UserDefaults - Shared preferences between app and extension
- SharedKeyboard.xcframework - KMP compiled binary

## Core Components

### 1. Shared Module (Kotlin Multiplatform)

Located in `android/shared/src/commonMain/kotlin/`

#### KeyboardStateMachine
**Purpose**: Manages the state transitions of joystick inputs to form complete chords, tracks word buffer for predictions, and orchestrates suggestion updates.

**Key Responsibilities**:
- Chord input processing (left/right dial direction → character output)
- Word buffer management (tracks current partial word for predictions)
- Suggestion orchestration (triggers WordPredictionEngine on each keystroke)
- Accelerating backspace (hold to delete chars, then words with increasing speed)
- Controller input normalization (dead zone, axis mapping)
- Left-handed mode (swaps dial roles)
- Preview data generation (characters for held dial directions)

**Key Methods**:
- `handleTouch(dx, dy, isLeft, isDown, isUp)`: Processes touch/controller input
- `fireChord()`: Resolves and commits the active chord
- `acceptSuggestion(suggestion, textBeforeCursor, textAfterCursor)`: Replaces partial word with tapped suggestion. If the text before the cursor does not end with that word, it deletes nothing and adds the suggestion as a new word, with a space behind it when another word follows
- `refreshCurrentWord()`: Compares the word buffer with the word before the cursor and, when they differ, takes that word and does not learn the old one. While the user holds Backspace, what is left of the typed word still counts as typed. A word that comes only from the text is not learned until the user types a letter into it: it gives next-word suggestions, but starts no learned pair. When the app gives no answer (`getCurrentWordPrefix` returns null), nothing changes. Android calls it from `onUpdateSelection` and when the input of a field restarts; iOS from `textDidChange`, after each emoji and after each deletion, because iOS does not call `textDidChange` for the keyboard's own text. A limit: when the user goes to another field of the same web page, Safari does not always report it, and the keyboard then still reads the text of the old field. Before a tapped suggestion deletes a word, `KeyboardViewController.acceptAfterCursorCheck` therefore moves the cursor one letter to the left, because iOS then reads the text again (about 20 ms on the simulator, at most 300 ms), and back. `CursorCheck` looks whether the same word still stands before the cursor. If not, `forgetCurrentWord()` clears the word buffer, so the suggestion deletes nothing. For 300 ms after that, the keyboard ignores the late reports of iOS, and then reads the text once. Not covered: when the user types on in the new field, the two half words can be learned as one. When the cursor stands behind the first letter of the new field, the keyboard cannot know whether the cursor moved, and adds the word before that letter. When a new touch comes before the answer of iOS, the keyboard trusts the old text
- `startNewField()`: Forgets the word, the word before it and the mark of a deleted word, and takes the word before the cursor. It also ends a Shift that the user set by hand; Caps Lock and Symbols stay. Android calls it from `onStartInput` when another field starts. A restart (`restarting`) counts as the same field, and so does the first start of an editor within 3 seconds after a rotation, when the app and the field id are the same (`FieldStarts.kt`). A limit: Android also reports a restart when the user goes to another field of the same web page. iOS does not call it, because it has no sure sign of a new field
- `areBothDialsAtHome()`: Returns true when no dials are active (for showing suggestions)
- `updateSuggestions()`: Queries predictor and notifies delegate

#### KeyboardLogic
**Purpose**: Translates chord combinations into characters.

**Responsibilities**:
- Direction enumeration (UP, DOWN, LEFT, RIGHT, CENTER)
- Chord-to-character mapping
- Special character handling
- Layout switching support

#### KeyboardContracts
**Purpose**: Defines interfaces and data structures shared between platforms.

**Key Interfaces**:
- `KeyboardActionDelegate`: Platform callback for key events (`commitText`, `sendInputAction`, `replaceTextBeforeCursor`, `onModeChanged`, `onHapticFeedback`, `onSuggestionsUpdated`, `getCurrentWordPrefix`)
- `Direction`: 8-way directional enum (N, NE, E, SE, S, SW, W, NW, NONE); 6-section mode uses N, NE, SE, S, SW, NW (no E, W)
- `DialSectionMode`: Dial geometry mode (EIGHT_SECTION / SIX_SECTION)
- `KeyboardLanguage`: The one list of languages, with the stored key, the names, and the line in the settings of each one
- `KeyboardMode`: Keyboard mode (NORMAL, SHIFTED, CAPS_LOCKED, SYMBOLS, SYMBOLS_SHIFTED, EMOJI, NUMPAD, GAMER)
- `InputAction`: System actions (BACKSPACE, SPACE, ENTER, cursor moves, TOGGLE_SYMBOLS, TOGGLE_EMOJI, etc.). The emoji toggle is exposed through platform chrome rather than any dial binding.
- `LayoutType`: Layout selection (LOGICAL, EFFICIENCY, CUSTOM)
- `InputMode`: Input mode selection (INSTANT / Quick Type, CONFIRM / Steady Type, ASSISTED / One-Handed)

### 2. WordPredictionEngine (Shared Module)

Located in `android/shared/src/commonMain/kotlin/WordPredictionEngine.kt`

**Purpose**: Trie-based word prediction with completions, autocorrect, and next-word predictions.

**Features**:
- **Word Completions**: All words with the prefix, sorted by frequency (e.g., "ca" → "can", "call", "case")
- **Spelling Corrections**: Edit distance with trie pruning: a missing, extra or wrong letter, or two swapped neighbors, is one mistake (max distance 1 for the suggestions). A learned word outside the word list can be a typo: until it has three uses, it keeps its corrections, and in the corrections of another word only one such word comes before the second real word (`USES_OF_A_KNOWN_WORD`; a tap on a suggestion counts as two uses)
- **Bigram Next-Word Predictions**: ~70 common word pairs (e.g., "my" → "name", "name" → "is")
- **Default Suggestions**: Common sentence starters ("I", "The", "Hello") at the start of a sentence
- **Common Words**: The most frequent words of the language, for a place inside a sentence where no next word is known
- **Domain Packs**: Extra English words for a prediction domain. Other languages do not use them
- **~700 Word Dictionary**: 4 frequency tiers (ultra-common 1000, common 500, everyday 200, extended 100)
- **Words of the other languages**: `words/` has one file for each language, with the same 4 tiers and the next words. A word stands there as a suggestion shows it, for example the German "Straße"; matching, blocking and learning use small letters
- **Special letters**: with 8 sections they are on the letter dials. With 6 sections `KeyboardLanguageProfiles` puts them in Symbols, on the empty places and those of some signs, and moves the signs that lose a place to the Shift page of Symbols. `KeyboardLogic` builds these maps one time for each language. `DialCharactersTest` checks that every language types every printable ASCII sign

**Key Methods**:
- `getSuggestions(currentWord, limit)`: Completions + corrections for a partial word
- `getNextWordSuggestions(previousWord, limit, isSentenceStart)`: Bigram-based next-word predictions, or else the default suggestions or common words
- `getDefaultSuggestions(limit)`: Fallback suggestions for start of input
- `setBlockedWords(words)`: Words that no suggestion shows (see [Word Blocklist](#word-blocklist-erick-164))
- `acceptSuggestion(suggestion)`: Returns (charsToDelete, wordToInsert) for proper replacement

### 2.5. CustomLayout & CustomLayoutSerializer (Shared Module)

Located in `android/shared/src/commonMain/kotlin/CustomLayout.kt` and `CustomLayoutSerializer.kt`

**Purpose**: Defines, manages, and persists user-created custom keyboard layouts.

**Key Classes**:
- **`CustomLayout`** (data class): Holds a named layout with separate normal/shifted maps for single-swipe and chord bindings
- **`SingleSwipeBinding`** (sealed class): Represents either a character or an InputAction for a single-swipe direction
- **`CustomLayoutManager`**: CRUD operations for custom layouts, backed by a `CustomLayoutStorage` interface
- **`CustomLayoutStorage`** (interface): Platform-specific persistence - implemented by `AndroidCustomLayoutStorage` (SharedPreferences; its `changes` tell the open keyboard about an edit or a deletion) and `IOSCustomLayoutStorage` (App Group UserDefaults)
- **`CustomLayoutSerializer`** (object): JSON serialization/deserialization of `CustomLayout` objects

### 3. Android Implementation

Located in `android/app/src/main/java/com/vatoo/erick/`

#### MyInputMethodService
**Purpose**: Android IME service that integrates the keyboard with the Android OS.

**Responsibilities**:
- IME lifecycle management (onCreate, onDestroy)
- Input view creation and management
- Connection to text fields via InputConnection
- Integration with KeyboardStateMachine
- Top-row rendering with emoji, number pad and phrase wheel buttons, preview or suggestions, and settings button
- Floating shift, caps, and symbols badge rendering
- Emoji panel, number pad and phrase wheel swapping, and recent-emoji persistence
- Physical controller support (InputManager polling)
- Theme support (light/dark mode, colorblind palettes, fonts)
- Accelerating backspace behavior

**Key Features**:
- Custom XML layout (`keyboard_simple.xml`) with Canvas-based `JoystickView` plus a shared-catalog-backed `EmojiPanelView`, a `NumpadPanelView` and a `GamerWheelView`
- Left emoji or `ABC` button toggles `KeyboardMode.EMOJI`, and the `123` or `ABC` button beside it toggles `KeyboardMode.NUMPAD`, without changing keyboard height. In gamer mode, a third button toggles `KeyboardMode.GAMER`
- Preview capsule and suggestion bar share the center slot and both hide while the emoji panel, the number pad or the wheel is open. In gamer mode, the suggestions start further right and can shrink below their normal size
- Floating shift, caps, and symbols badge sits below the top row instead of inside it
- Smart suggestion insertion (replaces partial word, adds space for next-word predictions)
- Settings button for quick access to preferences

#### JoystickView
**Purpose**: Custom Android View for rendering and handling touch-based joystick input.

**Features**:
- Circular touch area with visual feedback
- Directional detection (8-way or 4-way)
- Return-to-center animation
- Configurable sensitivity and dead zones
- Real-time position tracking

**Technical Details**:
- Extends `View`
- Custom `onDraw()` for rendering
- `onTouchEvent()` for input handling
- Callback interface for direction changes

#### MainActivity
**Purpose**: Onboarding and IME enablement UI.

**Features**:
- **Guided Setup Flow**:
  1. Check if ERICK is enabled in system settings
  2. Check if ERICK is selected as current keyboard
  3. Provide direct links to system settings
- Helper functions to detect IME status
- Jetpack Compose UI for modern, responsive design
- Navigation to settings

#### SettingsActivity / SettingsScreen
**Purpose**: Configuration UI for keyboard preferences.

**Settings Available**:
- **Layout Mode**: Logical (A–Z), Efficiency, Custom
- **Theme**: System Default, Light, Dark, AMOLED Black (radio buttons). The AMOLED Black surface colors are in `AmoledColors.kt` and, on iOS, `AmoledColors.swift`; the app's own screens treat it as dark
- **Background Image**: a photo behind the keyboard, with overlay opacity, overlay style, and blur (see [Background Image](#background-image-erick-170))
- **Font**: System, Verdana, Georgia, OpenDyslexic
- **Custom Colors**: Pastel palette, Create Your Own (full color editor with HSV/hex/RGB). `CustomPalette` reads and writes the stored colors on both platforms. On iOS, the editor is in the host app only
- **Accessibility**:
  - Colorblind mode with 4 palettes (Okabe-Ito, Deuteranopia, Protanopia, Tritanopia). It replaces Pastel or a custom palette, and choosing one of those turns it off
  - Left-handed mode (mirrors joystick layout)
- **Input Mode**: Quick Type, Steady Type, One-Handed
- **Feedback**: Haptic vibration with a strength for each of six action types, typing sounds
- **Custom Layout**: Full chord-to-character editor with color indicators

**Technical Details**:
- Built with Jetpack Compose (Material Design 3)
- Accordion-style collapsible sections (Layout, Appearance, Accessibility, Privacy & Security) - only one section expanded at a time
- Compact radio buttons for font and theme selection
- Animated chevron rotation on expand/collapse
- Persists to DataStore

#### PreferencesManager and LayoutPreferences (DataStore)
**Purpose**: Type-safe, asynchronous persistence of user settings.

**Stored Preferences**:
- `PreferencesManager.kt` stores the settings in the Preferences DataStore named `settings`. Its keys and defaults are the table under "DataStore Schema" in [Configuration and Preferences](#configuration-and-preferences).
- `LayoutPreferences.kt` is a second Preferences DataStore, `keyboard_settings`, with the single key `keyboard_layout` (`LOGICAL` or `EFFICIENCY`, default `LOGICAL`). `SettingsViewModel.kt` reads it, and `SettingsActivity.kt` passes it to `SettingsScreen.kt`.

- `TypedContentStore.kt` is a third one, `typed_content`, with `blocked_words` and `recent_emojis`. `PreferencesManager.kt` reads and writes it. Its migration takes both keys out of `settings`, where they were before.

**Backup**:
- The cloud backup leaves out `typed_content` and the learned words (SharedPreferences file `prediction_profile`), and a direct transfer to a new phone takes them. The rules name the files: `res/xml/data_extraction_rules.xml` for Android 12 and higher, `res/xml-v28/backup_rules.xml` for Android 9 to 11, and `res/xml/backup_rules.xml` for lower versions, which cannot tell the two apart and leave the files out of both.
- `res/xml-v28/backup_rules.xml` lists what goes into a backup, so a new file with settings needs a line there.
- iOS keeps the learned words, the blocked words, and the recent emojis in the App Group settings, and a backup of the iPhone, also in iCloud, contains them.
- `PrivacyTexts.kt` in the shared module has the sentences that both apps and the iOS keyboard show about this. Change it when the storage or the backup rules change.

**Technical Approach**:
- Uses Preferences DataStore (key-value)
- Coroutine-based async reads/writes
- Flow-based reactive updates

### 4. iOS Implementation

Located in `ios/ERICK/`

#### KeyboardViewController
**Purpose**: iOS Custom Keyboard Extension (`UIInputViewController`) - the core entry point for the ERICK keyboard on iOS.

**Responsibilities**:
- Hosts SwiftUI keyboard UI via `UIHostingController`
- Connects to text fields via `textDocumentProxy`
- Integrates `KeyboardStateMachine` from SharedKeyboard.xcframework. The state machine keeps its delegate, so it gets a `WeakKeyboardDelegate` and not the controller itself: otherwise iOS could never free an old keyboard
- Physical controller support via `GCController` notifications
- Forwards joystick directions to shared state machine

**Key Features**:
- SwiftUI-based UI hierarchy (KeyboardContainerView → top bar + floating badge + JoystickView, EmojiPanelView, NumpadPanelView or GamerWheelView)
- Left emoji or `ABC` button toggles `KeyboardMode.EMOJI`, and the `123` or `ABC` button beside it toggles `KeyboardMode.NUMPAD`, while the centered badge reflects shifted, caps-locked, or symbols states. In gamer mode, a third button toggles `KeyboardMode.GAMER`, and the suggestions can shrink below their normal size
- `EmojiPanelView` uses the shared Unicode/CLDR catalog, 11 category tabs, long-press skin tones, and App Group-backed recents
- Live preview capsule with color-coded character display outside the emoji, number pad and gamer modes
- 3-suggestion bar for word completions and next-word predictions outside the emoji, number pad and gamer modes
- Controller polling via `DisplayLink` for analog stick input
- Settings persistence via App Group UserDefaults (`group.com.vatoo.erick`)

#### JoystickView (SwiftUI)
**Purpose**: Touch-based joystick input rendered in SwiftUI.

**Features**:
- Circular touch area with visual knob
- 8-directional detection with configurable dead zone
- Spring-back animation to center
- Left-handed mode support (swaps joystick positions)

#### SettingsView
**Purpose**: In-app and keyboard extension settings UI.

**Settings Available** (mirrors Android):
- Setup wizard, dial mode, layout mode, theme, background image, font, colorblind palette, custom color palette, text and dial size, input mode, prediction domain, haptic feedback and its strengths (keyboard extension only), typing sounds, left-handed mode, custom layout
- Keyboard extension uses accordion-style collapsible sections (matching Android), with animated chevron and compact radio rows
- Host app uses standard SwiftUI Form with Section
- Persisted via App Group UserDefaults (shared between host app and keyboard extension)

#### SharedKeyboard.xcframework
**Purpose**: Kotlin Multiplatform compiled framework consumed by Swift.

**Provides**:
- `KeyboardStateMachine` - same chord processing, word buffer, suggestion engine
- `KeyboardLogic` - chord resolution and layout maps
- `WordPredictionEngine` - trie, bigrams, autocorrect
- `ColorPalettes` - accessibility color schemes

**Integration**: Built via Gradle `assembleSharedKeyboardXCFramework` task, copied into `ios/ERICK/SharedKeyboard.xcframework/`.

### 5. Data Flow

> **Note**: Detailed sequence diagrams for all three flows below are provided in the Architecture Overview section above as Mermaid diagrams that render on GitHub.

#### Input Flow (Touch to Character)

1. User touches and swipes a JoystickView dial
2. JoystickView detects direction and calculates dx/dy offset
3. Platform IME service receives the touch callback
4. `KeyboardStateMachine.handleTouch(dx, dy, isLeft, isDown, isUp)` processes the input
5. `KeyboardLogic.getDirectionFromXY()` converts coordinates to a `Direction` enum
6. `fireChord()` is called when the right dial releases while the left is held (Quick Type), or when one of the two releases (Steady Type, which then waits until both are in the center)
7. `KeyboardLogic.getChordResult(leftDir, rightDir, mode)` resolves the character
8. `delegate.commitText(character)` sends text to the active text field
9. `WordPredictionEngine.getSuggestions()` updates the suggestion bar

#### Settings Flow

1. User opens Settings (from onboarding screen or keyboard gear button)
2. SettingsScreen (Android Compose) or SettingsView (iOS SwiftUI) renders collapsible sections
3. User changes a setting (radio button, toggle, or picker)
4. Preference is written to DataStore (Android) or App Group UserDefaults (iOS)
5. IME service observes the change via Flow (Android) or reads on next keyboard open (iOS)
6. `KeyboardStateMachine` is updated (e.g., `setLayoutType()`, `setCustomLayout()`)
7. Keyboard behavior reflects the change immediately

## Chord Input System

### Chord Definition

A "chord" is a combination of two joystick directions (left stick + right stick) that maps to a character.

**Example Chords**:
- Left: UP, Right: UP → "A"
- Left: RIGHT, Right: UP → "5"
- Left: CENTER, Right: DOWN → "backspace"

### Layout Modes

1. **Logical Mode**: Predictable A-Z ordering intended to make the system easier to learn
2. **Efficiency Mode**: Frequency-optimized placement of common letters on easier chords
3. **Custom Mode**: User-defined chord-to-character mapping via the Custom Layout Creator

### State Machine Logic

The state machine prevents accidental inputs and ensures proper chord completion:

1. **Idle State**: Waiting for input
   - Both joysticks at center
   - No pending chord

2. **FirstStickActive**: One joystick moved
   - Records which joystick moved and in what direction
   - Waits for second joystick
   - Timeout (if implemented) returns to Idle

3. **ChordComplete**: Both joysticks have moved
   - Chord is resolved to character
   - Character is output
   - State resets to Idle (or waits for joysticks to return to center)

### Auto-Capitalization (ERICK-163)

`KeyboardStateMachine` shifts the next letter at the start of a sentence. The feature is on by default and has a toggle in settings on both platforms.

- **When it shifts**: the text before the cursor (the last 128 characters, read through `KeyboardActionDelegate.getTextBeforeCursor`) is empty, ends with a newline, holds only whitespace other than a newline (spaces, tabs), or ends with `.`, `!`, or `?` followed by such whitespace (`shouldAutoCapitalize`). A newline followed by spaces or tabs is not a sentence start: the rule trims trailing whitespace but keeps newlines, so an indented new line gets no shift. The punctuation alone, with nothing after it, is enough in the checks after a Space, Enter, or Backspace action, when the setting is switched on, and in every `refreshAutoCapitalization()` call. The state machine's own check right after it commits text (a typed character or an accepted suggestion) is stricter and needs the whitespace.
- **What it changes**: only `NORMAL` to `SHIFTED`. It never acts in `CAPS_LOCKED`, `SYMBOLS`, or `SYMBOLS_SHIFTED`. In `EMOJI`, `NUMPAD` and `GAMER` it changes the mode the dials return to. A shift it applied before `SYMBOLS` comes back with the letters only when the context still calls for it (`hadAutoShiftBeforeSymbols`). When a new field started in Symbols, the text there decides, unless Caps Lock was on before.
- **Taking it back**: a shift it applied (`autoShiftActive`) returns to `NORMAL` once the capital letter is committed, or as soon as the context no longer calls for a capital.
- **Manual override**: when the user turns off a shift that auto-capitalization applied, the state machine remembers that context (`autoShiftSuppressedContext`) and does not shift there again until the context changes or another field starts (`startNewField()`).
- **Setting**: `auto_capitalization`, default on. Android stores it in DataStore (`PreferencesManager.autoCapitalization`), and `MyInputMethodService` passes it to `setAutoCapitalizationEnabled`. iOS stores it in the App Group defaults from both `SettingsView.swift` files, and `KeyboardViewController` passes it on.
- **Passwords**: the platform turns the rule off in a password field (`applyAutoCapitalization` in both files). Each call to `setAutoCapitalizationEnabled` forgets the manual override, so Android calls it only when the value changes. iOS also calls it each time the keyboard opens, but in `textDidChange` only when the value changes. A field that only asks for no learning keeps the rule.
- **Platform refresh**: the platform layers call `refreshAutoCapitalization()` themselves. Android calls it in `MyInputMethodService` from `onStartInput`, `onStartInputView`, and `onSuggestionTapped`. iOS calls it in `KeyboardViewController` from `viewWillAppear`, `textDidChange`, and `onSuggestionTapped`.
- **Tests**: `KeyboardStateMachineTest.kt` in `android/shared/src/commonTest/kotlin/`.

### Double-Space Period (ERICK-166)

Two Space swipes within 300 ms (`DOUBLE_SPACE_WINDOW_MS` in `KeyboardStateMachine.kt`) replace the first space with a period and a space. The feature is on by default and has a toggle in settings on both platforms.

- **When it replaces**: the last input was a Space, and the text before the cursor ends with one space that follows a letter, a digit, a closing quote, or a closing bracket. After other punctuation, after more than one space, or in an empty field, the second Space is a normal space.
- **How it knows**: the state machine records the last committed text and its time (`lastCommit`). Any other input clears the record, and so does the replacement, so a third quick Space is a normal space. Other double-tap shortcuts can use the same record.
- **One edit**: the platform makes the change in `KeyboardActionDelegate.replaceTextBeforeCursor`. A backspace key event followed by a commit may arrive out of order on Android.
- **Auto-capitalization**: it runs after the replacement, so the next letter is a capital when that setting is on.
- **Fields left alone**: the platform turns the rule off in password, email and web address fields, where two spaces must stay two spaces (`applyDoubleSpacePeriod` in `MyInputMethodService.kt` and `KeyboardViewController.swift`).
- **Setting**: `double_space_period`, default on, stored and passed on like `auto_capitalization`, to `setDoubleSpacePeriodEnabled`.
- **Tests**: `KeyboardStateMachineTest.kt`, with a clock the tests control.

### Keyboard Height (ERICK-167)

A slider in settings, Appearance, sets the keyboard height from 75% to 150% of the default, in steps of 5%.

- **The rule**: `KeyboardHeightScale.kt` in the shared module owns the limits, the rounding, and `targetHeight`. The height it returns is for the whole keyboard with its top bar. Above 100% it stops at 60% of the screen height, but never below the default height. At 100% or less, the screen height does not matter.
- **Android**: `DialAreaLayout` holds the dials, the emoji panel, the number pad and the phrase wheel. It measures the dials for the default height, applies the rule, and takes off the top bar, which stays 40dp (`keyboard_top_bar_height`). The keyboard is at most 70% of the available height (`MAX_SHARE_OF_AVAILABLE_HEIGHT`) at every scale: in landscape, an app such as Chrome closes the keyboard when it covers everything. All children fill it, so a panel always has the height of the dial area.
- **iOS**: `KeyboardViewController.updateKeyboardHeight` sets the constant of the height constraint. The default is 280 points. The priority stays 999, so the limits of the system win.
- **Dials**: they stay round and use the space they have. In portrait on a phone they already fill the width, so above 100% the dial area gets taller and the dials do not grow.
- **Setting**: `keyboard_height_scale`, default `1.0`. A change applies while the keyboard is open.
- **Tests**: `KeyboardHeightScaleTest.kt`.

### Haptic Patterns (ERICK-169)

With the `haptic_feedback` switch on, each action gives the vibration of its type. `HapticFeedback.kt` in the shared module holds the types (`HapticType`), the levels Off, Light, Medium and Strong (`HapticLevel`), the defaults, and the pattern for a type and a level (`HapticType.pattern`, a list of `HapticPulse`).

| Type | Default | Pattern | Who starts it |
|---|---|---|---|
| Letters | Light | 18 ms | platform, in `commitText` |
| Utility keys | Medium | 25 ms | platform, in `sendInputAction` and `replaceTextBeforeCursor`; state machine for Shift and a single deletion |
| Suggestions | Light | 18 ms, 60 ms pause, 18 ms | platform, in `onSuggestionTapped` |
| Errors | Strong | 100 ms | state machine, for a chord without a character |
| Mode changes | Medium | 18 ms, 120 ms pause, 40 ms | state machine, for Caps Lock, Symbols, the emoji panel, the number pad and its page key, and the phrase wheel and its pages |
| Held delete | Light | 12 ms for each deletion | state machine; platform for the backspace of the emoji panel |

- **Reports**: the state machine calls `KeyboardActionDelegate.onHapticFeedback` for what the platform cannot tell. A `BACKSPACE` or `DELETE_WORD` in `sendInputAction` gives no feedback of its own, because only the caller knows whether the backspace is held. This way one action never gives feedback twice.
- **Not reported**: mode changes the user did not make, such as the automatic capital, the return to lowercase after a capital, and a settings change.
- **Android**: `HapticPlayer.kt` plays the pulses as a waveform, for the phone and for a controller. Before API 26, or without amplitude control, the times stay and the strength is the default one.
- **iOS**: `HapticPlayer.swift` uses UIKit impact generators, which have no pulse length. The type selects the generator style (letters and suggestions `.light`, utility keys `.rigid`, mode changes `.light` then `.heavy`, held delete `.soft`), and the level sets the intensity: 0.5, 0.75 and 1.0 for Light, Medium and Strong. These values are its own, because the strengths of the shared pulses feel faint as an impact. The start times come from the shared pattern, except for an error: three `.heavy` impacts, 60 ms apart. A controller gets the pulses through Core Haptics (`performControllerHaptic` in `KeyboardViewController.swift`): the level sets the intensity, the type sets the sharpness, and a pulse longer than that of a letter is a continuous event.
- **Settings**: `HapticSettings.kt` on Android and `HapticSettingsView.swift` in the iOS keyboard extension. The iOS host app has no feedback settings.
- **Tests**: `HapticFeedbackTest.kt` for the patterns, defaults and stored keys, and `KeyboardStateMachineTest.kt` for the reports.

### Suggestion Types (ERICK-154)

The suggestion bar shows what a tap does: a completion has its new letters in bold, a correction has a line under it, and a next word has no mark.

- **Capitals**: `withCapitalsOf` in `Suggestion.kt` gives a completion or a correction the capitals of the typed letters, with "ẞ" for "ß". ERICK learns the word in small letters as before. With Caps Lock, one typed letter is enough for a word in capitals. A next word gets the capitals of the mode. `KeyboardStateMachine` keeps the words of the bar without capitals in `suggestedWords`, and `withCapitals` adds them, again after each change of the mode. A tap on a next word uses up a Shift, also one from before Symbols.
- **The type**: `KeyboardStateMachine` gives the platform a list of `Suggestion(text, type, typedLength)` in `onSuggestionsUpdated`. `suggestionFor` in `Suggestion.kt` compares the word with the typed letters. A longer word that starts with them, apart from accents and capitals, is a completion, and any other is a correction, also when only an accent changes. A word that changes only capitals is a completion without new letters, so it has no mark. `typedLength` counts the letters that stay regular, with an elision such as "l'". `WordPredictionEngine` still works with texts only.
- **Drawing**: `SuggestionText.kt` on Android uses spans, and `KeyboardSuggestionBar` on iOS joins two `Text` views. The bar always uses the system font. `TextFit.scale` gets the width with the bold letters and a `minScale` of 0, so a word always fits in its cell. On iOS, `minimumScaleFactor` does the rest, because the system font sets small letters further apart.
- **Screen readers**: they say the type and the word. `SuggestionType.textKey` finds the text in `ErickAppTranslations`.
- **Space before a word**: `acceptSuggestion` puts no space behind an opening sign (`OPENING_SIGNS`, the same list as for the start of a sentence). A quote opens at the start of the text and behind white space, an opening sign, a dash, "/", ":", "=" or an elision such as "l'". In other places it closes, and the word gets a space. Speech that breaks off with a dash ("But I—") gets none. In French, a space goes behind "«".
- **Sentence starters and common words**: `KeyboardStateMachine.isAtSentenceStart` uses the rule of auto-capitalization, and looks past an opening sign such as "¿" or a quote. There the bar shows the starters, before any known next word. In another place it shows common words when no next word is known. An apostrophe alone counts as a quote, not as a word. When the platform gives no text before the cursor, this counts as the start of a sentence.
- **Tests**: `SuggestionTest.kt`, `TextFitTest.kt`, `LanguageSuggestionsTest.kt`, and `KeyboardStateMachineTest.kt`.

### Word Blocklist (ERICK-164)

The user can block a word, and no suggestion shows it again: not as a completion, a correction, a next word, or a default suggestion. The list applies to all languages. A blocked word can still be typed, and ERICK still learns it, so it comes back with its rank when the user unblocks it.

- **One owner**: the platform storage owns the list, under the key `blocked_words`. Android changes it in one DataStore edit (`PreferencesManager.addBlockedWord`, `removeBlockedWord`, `clearBlockedWords`). iOS reads the App Group again before each change (`BlockedWordsStore.swift`, one copy per target), and the keyboard also reads it in `textDidChange`, so that a change in the host app reaches a keyboard on screen.
- **One rule for a word**: `WordBlocklist.normalize` makes a word lower case, uses the straight apostrophe, and removes everything but letters, digits, and apostrophes from both ends. It returns null when nothing is left, when it is longer than 64 characters, or when another character is left inside (`two words`, `well-known`), because no suggestion can match such a text. `KeyboardStateMachine` uses the same `isWordCharacter`.
- **Filtering**: `WordPredictionEngine` leaves blocked words out before each limit applies, so other words fill the free places. `KeyboardStateMachine.setBlockedWords` keeps the list when a new engine is made for another language, and updates the visible suggestions at once.
- **On the keyboard**: a long-press on a suggestion shows `Block "word"?` in place of the suggestion bar, with Block and Cancel. After Block, the bar shows "Blocked" for 1.5 seconds. Dial input, new suggestions, the emoji panel, the number pad, or opening the keyboard again closes the question.
- **In settings**: the Blocked Words screen, under Prediction, adds, unblocks, and clears words. The iOS keyboard's own settings have a short version without the text field, because a keyboard cannot type into itself.
- **Tests**: `WordBlocklistTest.kt` and `KeyboardStateMachineTest.kt`.

### Number Pad (ERICK-168)

The `123` button in the top bar opens a number pad in the place of the dials (`KeyboardMode.NUMPAD`), and `ABC` closes it.

- **The keys**: `NumpadLayout.kt` in the shared module owns the two pages as rows of `NumpadKey`. `NumpadPanelView` on each platform only draws them, keeps the current page, and starts on the first page each time the pad opens.
- **Panels and dials**: the emoji panel, the pad and the phrase wheel use one `togglePanel` in `KeyboardStateMachine`. It remembers the last mode of the dials (`lastDialMode`), also when the user goes from one panel to the other. `isPanelOpen()` is the check that ignores the dials and the controller, and hides the suggestions.
- **Typing**: `commitNumpadKey` commits the text, so the word buffer stays correct while the suggestions are hidden. Auto-capitalization moves the shift behind the pad (`dialMode`), so the dials come back in the right mode. A space on the pad is not recorded for the double-space period.
- **Backspace**: `pressNumpadBackspace` and `releaseNumpadBackspace` use the repeat of the dials (`startBackspaceRepeat`). A short tap deletes one character on release. `cancelNumpadBackspace` only stops the repeat: when the system cancels the touch, or when the pad closes.
- **Pad digits are not learned**: a word that contains digits from the pad can be a PIN or a card number, so `finishBufferedWord` does not learn it (`wordHasNumpadDigits`). The mark stays until the word buffer has no digits. A word with a digit that the buffer reads back from the editor gets the mark too, because the editor does not say where its text comes from. Other words are learned as before.
- **Tests**: `NumpadLayoutTest.kt` and `KeyboardStateMachineTest.kt`.

### Gamer Mode (ERICK-171)

A third panel (`KeyboardMode.GAMER`): a wheel of six fields that types ready-made phrases. It is off by default.

- **Shared**: `GamerWheel.kt` holds the pages and fields, and follows the finger and both sticks (`WheelPointers`). `GamerPhrases.kt` holds the default phrases for each `KeyboardLanguage` and reads and writes the changes of the user. `KeyboardStateMachine` owns the actions (`handleGamerTouch`, `chooseGamerField`, `handleControllerButton`). The wheel uses the six directions of the 6-section dial in both dial modes.
- **Platforms**: `GamerWheelView` on each platform only draws the wheel, takes the touch, and offers each field to the screen reader. Android keeps the shape of the fields in `GamerWheelGeometry.kt` and the rules for the first finger, a held button and a hidden keyboard in `GamerInput.kt`. No label is larger than 1.3 times the smallest one of its page.
- **Flow**: the wheel button or Select opens the first page. A lift, or a stick back at the center, chooses the field. A group opens its page. A phrase is committed, with a space before it when needed, and the first page shows again. With Send at Once, Enter follows. A phrase is not learned. Letters always shows letters: from Symbols, the dials come back in `NORMAL`, or in `SHIFTED` when Auto-Capitalize asks for it.
- **Units**: the shared code reads a touch on the wheel in dp and points, so its center has a radius of 40 on both platforms. The touches on the Android dials are still in pixels.
- **What closes the wheel**: the wheel button, Select, Letters, Numbers (opens the number pad), the emoji and `123` buttons, turning Gamer Mode off, the keyboard going away (`onWindowHidden` on Android, `viewWillDisappear` on iOS), and the settings of the iOS keyboard, which cover it.
- **Sticks without a release**: `cancelSticks()` ends both sticks, on the wheel and on the dials, without a choice and without typing. Zeros would be a release. The platforms call it when the controller goes away, when the bridge data is too old, when the keyboard goes away, and when the iOS keyboard opens its settings. When a stick is out of the center then, ERICK ignores both until both are in the center at the same time, because the other stick alone would type a space, delete or press Enter. Touch still works. `ControllerBridge.swift` removes `controller_timestamp` when the controller goes away.
- **A keyboard that the user does not see**: ERICK ignores the sticks and the buttons, also for the dials. The platforms still pass the sticks on with `isListening = false`, so that a stick that is pushed in this time does nothing later. On iOS, the first position after a gap in the data counts as such too (`hasMissedSticks`). Android gives the event to the app (`isInputViewShown`). iOS checks `isControllerInputAllowed`, which is also false while the settings of the keyboard are open (`KeyboardViewModel.showSettings`).
- **Controller buttons**: Select, A and B. Android reads them in `onKeyDown`, and a button that ERICK does not use goes to the app. iOS reads them in `KeyboardViewController`, and from `ControllerBridge.swift`, which counts the presses in the App Group (`controller_select_presses`, `controller_a_presses`, `controller_b_presses`).
- **Stored keys**: `gamer_mode`, `send_at_once`, `gamer_phrases`.
- **Settings**: both switches are under Input Mode. The phrase editor is `GamerPhrasesScreen.kt` on Android and `GamerPhrasesView.swift` in the iOS host app. The iOS keyboard reads the settings each time it opens.
- **Tests**: `GamerWheelTest.kt`, `GamerPhrasesTest.kt` and `KeyboardStateMachineTest.kt`; on Android also `GamerInputTest.kt`, `GamerWheelGeometryTest.kt`, `GamerPhrasesScreenTest.kt` and `HiddenWheelTest.kt`.

### Learned Words (ERICK-162)

The Learned Words screen, under Prediction in the settings, shows the learned words of one language with their counts. The user can search, add, delete, and clear them, export them to a JSON file, and import such a file. The User Guide describes the file.

- **One place for each format**: `LearnedProfile.kt` parses and writes the stored text of one language, and `WordPredictionEngine` uses it. `PredictionProfileBundle.kt` joins the languages. `LearnedWordsFile.kt` reads and writes the JSON file, with the helpers of `JsonText.kt` that `CustomLayoutSerializer` uses too.
- **Parts that this version does not know**: a language, a line, a section, or a column that a newer version stored stays as text and goes back at each save, and the version number does not go down. A line before the first section, a third column other than "0" or "1", a fourth column on a profile line of the bundle, and a version that is not a whole number stay too. A word that the user deletes takes away an unknown line only when the first column of the line has the word, and never a line of `[meta]`. `PredictionProfileBundle.serialize` gets the text that it replaces for this.
- **Pure functions**: `LearnedWords` works on the stored text. A platform reads the text, calls a function, and stores the result, so both platforms follow the same rules. A word that the user enters follows the rule of the blocked words (`normalizeEnteredWord` in `WordText.kt`).
- **Storage**: Android keeps the text in the SharedPreferences file `prediction_profile`, key `serialized_prediction_profile` (`PredictionProfileStore.kt`, for the keyboard and the screen). iOS keeps it in the App Group, key `prediction_profile`.
- **The keyboard and the screen**: the keyboard holds the profiles in memory. Before it learns a word or changes the language, and when it opens, `KeyboardStateMachine` reads the stored text again. If another part changed it, the keyboard loads it into a new engine, so it never writes a deleted word back. If the user deleted the word that the keyboard still holds as typed text, the keyboard keeps the text but does not learn that word at the next finished word; after that it learns it as usual. The keyboard does not learn a word of more than 64 characters. After each save it reads the text back: where the platform cannot save (iOS without Full Access, the diagnostics screen on Android), the old text does not count as a change.
- **Private fields**: the platform calls `setPrivateField` when the field changes (`applyPrivateField` in `MyInputMethodService.kt` and `KeyboardViewController.swift`). In a private field, `KeyboardStateMachine` keeps the word buffer empty, learns nothing, and shows no suggestions. The start and the end of a private field clear the word buffer and `lastCompletedWord`, so no text goes from one field into the learned words of the next. The platform leaves an emoji from such a field out of the recent ones: Android reads `isPrivateField`, and iOS reads `isLearningAllowed`. On Android, a field is private when it is a password or has `IME_FLAG_NO_PERSONALIZED_LEARNING` (`FieldPrivacy.kt`). When the input restarts, or when the same field starts again after a rotation (`FieldStarts`), a private field that has text stays private, because "Show password" changes the type while the password is still there. The price: on one web page, after a password, the text fields that have text also count as password fields, until the user goes to an empty field. The same happens in apps that draw all fields in one view. The limit: when an app shows the password before the user types it, and uses a normal text type, ERICK cannot know that it is a password. On iOS, a field is private when `isSecureTextEntry` is true or `textContentType` is a password. iOS shows its own keyboard in a secure field, and also in a shown password that has the content type of a password. If an app or a web page sets no content type, ERICK opens there. In a UIKit field that was secure before, iOS then reports autocorrection and spell checking as off, and `applyPrivateField` calls `setFieldAllowsLearning(false)`: `KeyboardStateMachine` learns nothing and the controller leaves emojis out of the recent ones, but the state machine keeps the word buffer and still shows suggestions, because other fields can have the same settings. A SwiftUI field with `autocorrectionDisabled()` and a web field with `autocorrect=off` and `spellcheck=false` also report both as off. In any other web field, and in an app that puts a normal field in the place of the secure one (usual in SwiftUI), iOS gives no sign that the text is a password. When Safari does not report another field of the same page, the setting of the old field stays until the next report.
- **Import**: the file names its language, and the words go there. The higher count wins, a set "added" flag stays set, and a count stops at 1000000. ERICK skips an entry that is not valid, a word of more than 64 characters, and a pair with a word that the file does not list. It refuses broken JSON, another format, a newer version, an unknown language, and a file larger than 5 MB, and then changes nothing.
- **Export**: the file is plain text. Android writes it to the cache folder `learned_words`, the only folder that its `FileProvider` shares, and deletes it at the next visit to the screen. iOS deletes it when the share sheet closes.
- **Order**: the file uses the plain order of the characters. Each platform sorts the shown list with its own rules for the chosen language, so that a word with an accent stands where a reader expects it.
- **Not in the iOS keyboard**: its own settings do not have this screen. Without Full Access, the keyboard cannot give its words to the app, and the empty list says so.
- **Tests**: `LearnedWordsTest.kt`, `CustomLayoutSerializerTest.kt`, and `KeyboardStateMachineTest.kt`.

### Background Image (ERICK-170)

The user can choose a photo in settings, Appearance. The keyboard shows it behind the dials, the top bar, the emoji panel, the number pad, and the phrase wheel, in every theme. It does not show in the app's own screens.

- **The rules**: `KeyboardBackground.kt` in the shared module owns the limits and defaults of the overlay and the blur, the Auto style (a light overlay in a light theme, a dark one in a dark theme), the warning below 20% overlay, the size of the stored copy (short side up to 1080 pixels, long side up to 2160, never enlarged), and the strength of the blur for that size.
- **Two stored copies**: `original.jpg` has no blur, and `shown.jpg` is the one the keyboard loads. A blur change starts from `original.jpg`. Both are drawn again on a new picture, so no location or other photo data is left. The keyboard keeps the photo in memory and reads the file again only when the setting `background_image_version` changes. A missing or broken file means the normal background.
- **One folder for each version**: a new photo or a new blur writes both copies into a new folder, named after its version. Saving that number in `background_image_version` is the one step that makes the change, and then the other folders are deleted. When something fails, the new folder is deleted and the photo of before stays. The settings screen deletes what an interrupted change left behind when it opens. Remove Image clears the number first, then the folders.
- **Android**: `BackgroundImageStore` writes to `filesDir/keyboard_background`. `PhotoBlur.kt` blurs in code, because `RenderEffect` needs API 31. Only Android uses it. It is plain Kotlin in the shared module, with its tests there. `KeyboardBackgroundView` draws the photo and the overlay. The backup rules in `res/xml` leave the folder out.
- **iOS**: only the app chooses, stores, and blurs a photo (`BackgroundPhotoImporter`), because a keyboard extension gets little memory. The files are in the App Group folder `KeyboardBackground`, outside backups. The keyboard's own settings can change the overlay and remove the image. All keyboard controllers of a process share one photo in memory (`KeyboardViewController.loadedBackground`).
- **Readable text**: over a photo, each text and button outside the dials has an almost solid surface in the color of the theme. An emoji has none, and gets a thin shadow in a dark theme.
- **Tests**: `KeyboardBackgroundTest.kt` and `PhotoBlurTest.kt`.

### Text and Dial Size (ERICK-149)

Four settings under Accessibility: label size, preview and suggestion size, dial size, and High Emphasis Preview. Each one works alone, and with all of them at Default the keyboard draws as it did before them.

- **Presets**: `DisplaySizePresets.kt` in the shared module owns the storage keys and the numbers of `TextSizePreset` and `DialSizePreset`. An unknown key gives Default.
- **Labels**: `DialLabelFit` finds the largest scale at which the outline of a label stays inside its own segment. A segment is wider near the rim, so a label may also move outward. A label is never smaller than at Default. The platforms measure the outline and keep the result, because the dials draw at each move of a thumb.
- **Names of the actions**: `KeyboardLogic.getSingleSwipeLabel` gives them in `activeLanguage`, from `ErickAppTranslations`. A soft hyphen in a name is a place where a line may end. Each platform makes one or two lines and, where the name is still too long, a smaller text. Only then is a label smaller than its Default size.
- **Top bar**: it stays 40 high. `TextFit` gives the largest text that fits, for the live preview, each suggestion, and the block question, and never less than at Default. Two texts can be smaller (`minScale`): a suggestion, so that a word is never cut off, and the block question in gamer mode, where the wheel button takes a part of the bar. On Android it measures in pixels after the system font size.
- **Dials**: a larger dial fills more of its frame, and gets a part of the empty space around it. On Android, `DialAreaLayout` takes the same amount from the padding above and below the dials, so the keyboard keeps its height. On iOS, `DialRowFit` in the shared module places the dials. Where the height is the limit, a larger dial size keeps the size of the one before it, and never makes a dial smaller. The thumb and its largest movement follow the size of the dial.
- **High emphasis**: `HighEmphasis` gives the colors of the dimmed segments and labels. A dimmed label keeps a contrast of 3:1 to its segment, in every palette.
- **The preview in the app**: `KeyboardPreviewView` (Android) and `TextAndDialSizeView` (iOS) use the views of the keyboard without a state machine, so they cannot type. For that, the iOS app target compiles some files of the `ErickKeyBoard` folder, through an exception set in `project.pbxproj`.
- **Settings**: `label_size`, `preview_size`, `dial_size`, and `high_emphasis_preview`. A change applies while the keyboard is open.
- **Tests**: `DisplaySizePresetsTest.kt`, `DialRowFitTest.kt`, `DialLabelFitTest.kt`, `TextFitTest.kt`, and `HighEmphasisTest.kt`.

### Practice Lessons (ERICK-152)

The host apps have a quickstart and a list of practice lessons in a recommended order. A lesson uses its own dial mode, layout and input mode while it is on screen, and then gives the user's settings back.

- **One content**: `PracticeLessons.kt` in the shared module has the quickstart steps and the lessons, translated through `ErickAppTranslations`. The platform is a parameter, because Controller Diagnostics exists only on Android. The quickstart takes the title of a lesson from the lesson itself. The quickstart joins some texts from more than one entry, for example with a lesson title or the list of swipes: `sixSectionSwipes` has the directions and actions of the 6-section dial, for the quickstart and both Help screens. In a text, name the real direction ("up-left") and not the `Direction` value, which does not match it with 6 sections. The drill words with a `drill_` key are chosen for each language.
- **Progress**: the stored progress has the ids of the lessons, so an id must not change. `existingIds` leaves out the ids of lessons that no longer exist.
- **The settings of a lesson**: `LessonSettings.kt` in the shared module decides, and the platforms only store. While a lesson is open, the key `lesson_settings` holds the id of the lesson, the user's settings and those of the lesson. At the end, a setting that still has the value of the lesson gets the user's value back, and one that the user changed stays. The id makes the end of a lesson do nothing when another one is already open.
- **A pause**: when the screen of a lesson stops, `LessonSettings.pause` gives a `LessonPause` with the settings that the user and the lesson have at that time, and the screen holds it. When the same screen comes back, `start` treats each setting that is different from the pause as a change by the user, and the lesson does not replace it. On iOS a pause does not count when another lesson was open since then: the lesson then sets all its settings again, and what the user changed comes back at its end.
- **Android**: a lesson starts in `ON_START` and ends in `ON_STOP` or when its screen closes. The writes run in `ErickApplication.lessonSettingsScope`, which outlives the screen, and each one is one DataStore edit. `ErickApplication` gives leftover settings back when the process starts, also when only the keyboard starts it. The app never starts before the first unlock of the phone, when no store can be read: no part of it is `directBootAware`. Until then, Android shows a system keyboard.
- **iOS**: a lesson starts and ends with its view and with `scenePhase`. `LessonSettingsStore` stores the user's settings before those of the lesson replace them, and `ERICKApp` gives leftover settings back. iOS shows the next lesson before the last one goes away, so `start` first gives the user's settings back and then begins the next lesson. An open `PracticeLessonView` keeps its lesson, also when the screen below it offers another one. The keyboard reads the settings when it opens, and `SettingsObserver` tells it about a change while it is open.
- **Tests**: `PracticeLessonsTest.kt` types each drill with `KeyboardStateMachine` on the dials of its lesson, in each language. It also checks that each named swipe does what the texts say, and `LessonSettingsTest.kt` covers the settings.

## Configuration and Preferences

### DataStore Schema (Android - Preferences DataStore)

Keys and defaults as defined in `PreferencesManager.kt`. On Android, `recent_emojis` and `blocked_words` are in the store `typed_content`, and the others in `settings`:

| Key | Type | Default |
|---|---|---|
| `layout_type` | string | `logical` |
| `theme_mode` | string | `system` (also `light`, `dark`, `amoled`) |
| `dark_theme` | boolean | `false` |
| `colorblind_mode` | boolean | `false` |
| `color_palette` | string | `okabe_ito` |
| `custom_palette_colors` | string | `DEFAULT_CUSTOM_COLORS`, eight hex colors |
| `keyboard_language` | string | `english` |
| `left_handed_mode` | boolean | `false` |
| `font_preference` | string | `system` |
| `keyboard_height_scale` | float | `1.0` |
| `label_size`, `preview_size` | string | `default` (also `large`, `extra_large`) |
| `dial_size` | string | `default` (also `large`, `maximum`) |
| `high_emphasis_preview` | boolean | `false` |
| `custom_layout_id` | string | empty, no custom layout selected |
| `custom_layouts_json` | string | defined but neither read nor written; the layouts are saved by `AndroidCustomLayoutStorage` in the SharedPreferences file `custom_layouts`, key `layouts_json` |
| `haptic_feedback` | boolean | `false` |
| `haptic_level_letters`, `haptic_level_suggestions`, `haptic_level_held_delete` | string (`off`, `light`, `medium`, `strong`) | `light` |
| `haptic_level_utility_keys`, `haptic_level_mode_changes` | string, the same values | `medium` |
| `haptic_level_errors` | string, the same values | `strong` |
| `typing_sounds` | boolean | `false` |
| `auto_capitalization` | boolean | `true` |
| `double_space_period` | boolean | `true` |
| `gamer_mode`, `send_at_once` | boolean | `false` |
| `gamer_phrases` | string (JSON, only the changed phrases) | empty |
| `input_mode` | string | `instant` |
| `prediction_domain` | string | `general` |
| `six_section_dial` | boolean | `false` |
| `controller_dead_zone` | float | `0.25` |
| `controller_y_axis_inverted` | boolean | `false` |
| `recent_emojis` | string | `[]` |
| `blocked_words` | string set (a string array on iOS) | empty |
| `background_image_version` | long (an integer on iOS) | not set, no photo |
| `background_overlay_percent` | int | `40` |
| `background_overlay_style` | string | `auto` (also `dark`, `light`) |
| `background_blur` | int | `0` |
| `onboarding_completed`, `onboarding_dismissed` | boolean | `false` |
| `onboarding_step` | int | `0` |
| `practice_attempted_lessons`, `practice_completed_lessons` | string set (on iOS `learning.attemptedLessons` and `learning.completedLessons`, comma-separated strings in the standard defaults of the app) | empty |
| `lesson_settings` | string | not set, no lesson is open |

### App Group UserDefaults (iOS)

Settings are stored in a shared App Group (`group.com.vatoo.erick`) so both the host app and the keyboard extension share the same preferences. The settings in the two `SettingsView.swift` files use the same key names as the Android table above (for example `layout_type`, `theme_mode`, and `auto_capitalization`).

### Build Configuration

**Android App Module** (`android/app/build.gradle.kts`):
- compileSdk: 36
- minSdk: 24
- targetSdk: 36
- Dependencies: Compose, DataStore, Material3, Coroutines

**Shared Module** (`android/shared/build.gradle.kts`):
- Kotlin Multiplatform plugin
- Android library target (minSdk 24, compileSdk 36)
- iOS targets: iosX64, iosArm64, iosSimulatorArm64
- XCFramework output: "SharedKeyboard"

## Development Workflow

### Adding a New Feature

1. **Shared Logic** (if cross-platform):
   - Add to `shared/commonMain/kotlin/`
   - Write platform-agnostic code
   - Define interfaces in KeyboardContracts if platform-specific implementation needed

2. **Android Implementation**:
   - Add UI in `app/src/main/` (Compose or XML)
   - Wire up to shared logic in MyInputMethodService or relevant Activity
   - Add preferences to LayoutPreferences if persistent

3. **Testing**:
   - Unit tests for shared module
   - Android instrumentation tests for UI
   - Manual testing on physical device or emulator

### Adding a New Language

`KeyboardLanguage` in `KeyboardContracts.kt` is the one list of languages. Both apps and the iOS keyboard build their settings from it, in its order, so a new language needs no change in the Kotlin code of the Android app or in the Swift code. Steps 1 to 5 are in `android/shared/src/commonMain/kotlin/`:

1. `KeyboardContracts.kt`: one entry in `KeyboardLanguage`, with the stored key, its own name, its English name, and the English text of its line in the settings. The stored key never changes, because the phone keeps it. `PredictionProfileBundle` and the learned words file store the name of the entry, such as `GERMAN`, so that name never changes either
2. `KeyboardLanguageProfiles.kt`: its locale tag, its special letters, and its default suggestions
3. `words/`: a file with its words and next words, and its line in `LanguageWords.of`
4. `GamerPhrases.kt`: its default phrases
5. `ErickAppTranslations.kt`: the translation of every text into the new language, and the new settings line in all languages
6. `android/shared/src/commonTest/kotlin/`: the new language in the written-out lists of `KeyboardLanguageTest`, `DialCharactersTest`, `LanguageSuggestionsTest`, and `ErickAppTranslationsTest`. The other shared tests loop over the list, so a missing part of steps 1 to 5 fails the build or a test
7. The iOS framework: run `./gradlew assembleSharedKeyboardXCFramework` in `android/`, and replace the folder `ios/ERICK/SharedKeyboard.xcframework` with `android/shared/build/XCFrameworks/release/SharedKeyboard.xcframework`. Do not copy it into the old folder. Without this step, the iOS build still passes, but the iPhone does not offer the language
8. The texts that name all languages: `README.md`, `docs/documentation/User_Guide.md` (the list, the table of special letters, and the values of the learned words file), `docs/documentation/Play_Store_Copy.md`, and `docs/index.html`

### Version History

- **v0.7.4-beta** (Current):
  - Three input modes: Quick Type, Steady Type, One-Handed
  - Custom color palettes with full color editor (HSV/hex/RGB)
  - Haptic feedback & typing sounds (toggleable)
  - Pastel palette icon fix (black icons on low-luminance colors)
  - Preview capsule text cutoff fix
  - Shift/caps indicator redesign

- **v0.5.1-alpha**:
  - Typing practice mini-game (Android Compose + iOS SwiftUI)
  - Outlined/stroked preview text for readability across light/dark themes
  - Website redesign (React + Vite + Tailwind SPA)
  - Architecture diagrams (drawio + PNG)
  - AD_ID opt-out in Android manifest
  - iOS Settings GitHub link
  - Shift indicator relocation to prevent capsule overlap
  - Switched to ERICK Source Available License 1.0

- **v0.4.2-alpha**:
  - Collapsible accordion-style settings menu (Android + iOS)
  - Compact radio buttons for font/theme selection
  - All code comments translated to English
  - Comprehensive documentation updates

- **v0.4.0-alpha**:
  - Word prediction & autocorrect (trie, bigrams, edit distance)
  - Next-word and sentence-level predictions
  - Accelerating backspace
  - Always-on suggestion bar with smart space insertion
  - Physical gaming controller input (Android + iOS)
  - iOS keyboard extension fully functional

- **v0.3.0-alpha**:
  - Custom Layout Creator with chord editor and color indicators
  - Preview bar with animated capsule and color-coded characters
  - Light/Dark mode + System theme support
  - Accessibility fonts (Verdana, Georgia, OpenDyslexic)
  - Shift / CapsLock indicators
  - Left-handed mode
  - Colorblind mode with 6 palettes
  - Efficiency layout (letter-frequency optimized)

- **v0.2.1-alpha**:
  - Kotlin Multiplatform shared module
  - Settings UI with DataStore
  - JoystickView touch input
  - Onboarding flow
  - ERICK logo and branding

- **v0.1.x**:
  - Initial Android IME prototype
  - Basic XML keyboard layout
  - Simple touch input

## Future Architecture Considerations

### Language Expansion And Localized Product Surfaces
- Add dedicated Efficiency layouts and benchmark packs for non-English languages beyond the current logical-first fallback
- Extend the shared translation catalog and language resources as new host-app, help, and practice surfaces ship
- Explore broader script support beyond the current Latin-based profiles once the shared multilingual foundation is stable

### Typing Speed Analytics
- Persistent WPM and accuracy tracking with personal bests
- Chord frequency heatmaps and error rate analysis
- Privacy-preserving (local-only, opt-in)

### Cloud Sync
- Backend service for settings and custom layout sync
- Authentication (Google, Apple Sign-In)
- Conflict resolution for multi-device users

## Key Files Reference

### Configuration Files
- `android/gradle/libs.versions.toml` - Dependency versions
- `android/app/build.gradle.kts` - App module build config
- `android/shared/build.gradle.kts` - KMP shared module config
- `android/settings.gradle.kts` - Module declarations

### Shared Module (Kotlin Multiplatform)
- `android/shared/src/commonMain/kotlin/KeyboardStateMachine.kt` - Core state logic, word buffer, suggestion orchestration, symbols, emoji, number pad and gamer mode transitions, KeyboardFactory
- `android/shared/src/commonMain/kotlin/KeyboardLogic.kt` - Chord resolution, layout maps (Logical, Efficiency, Custom)
- `android/shared/src/commonMain/kotlin/KeyboardContracts.kt` - Platform interfaces (Direction, KeyboardMode, LayoutType, InputAction, KeyboardActionDelegate)
- `android/shared/src/commonMain/kotlin/KeyboardHeightScale.kt` - Limits, rounding, and target height for the keyboard height setting
- `android/shared/src/commonMain/kotlin/CursorCheck.kt` - Whether the word before the cursor is still the same, for iOS
- `android/shared/src/commonMain/kotlin/HapticFeedback.kt` - Haptic action types, levels, defaults and patterns
- `android/shared/src/commonMain/kotlin/KeyboardBackground.kt` - Limits, defaults, and rules for the photo behind the keyboard
- `android/shared/src/commonMain/kotlin/PhotoBlur.kt` - The blur of the photo, for Android only
- `android/shared/src/commonMain/kotlin/DisplaySizePresets.kt` - Label, preview and dial size presets
- `android/shared/src/commonMain/kotlin/SetupWizard.kt` - Questions, rules and summary of the setup wizard
- `android/shared/src/commonMain/kotlin/DialRowFit.kt` - The sizes and places of the dials on the iOS keyboard
- `android/shared/src/commonMain/kotlin/DialLabelFit.kt`, `android/shared/src/commonMain/kotlin/TextFit.kt` - How far a label on a dial and a text in the top bar can grow
- `android/shared/src/commonMain/kotlin/HighEmphasis.kt` - Colors and sizes of the High Emphasis Preview
- `android/shared/src/commonMain/kotlin/NumpadLayout.kt` - Pages, rows and keys of the number pad
- `android/shared/src/commonMain/kotlin/GamerWheel.kt` - Pages, fields and directions of the phrase wheel in gamer mode
- `android/shared/src/commonMain/kotlin/GamerPhrases.kt` - Default phrases in each language, and the stored text with the changes of the user
- `android/shared/src/commonMain/kotlin/EmojiCatalogPayload.kt` - Shared Unicode/CLDR emoji payload bridge used by Android and iOS
- `android/shared/src/commonMain/kotlin/WordPredictionEngine.kt` - Trie, bigrams, autocorrect
- `android/shared/src/commonMain/kotlin/PrivacyTexts.kt` - What both apps and the iOS keyboard say about privacy
- `android/shared/src/commonMain/kotlin/Suggestion.kt` - A suggestion with its type
- `android/shared/src/commonMain/kotlin/words/` - The words and next words of each language except English
- `android/shared/src/commonMain/kotlin/WordBlocklist.kt` - How a blocked word is normalized
- `android/shared/src/commonMain/kotlin/WordText.kt` - What counts as one word
- `android/shared/src/commonMain/kotlin/PracticeLessons.kt` - The quickstart steps and the practice lessons of both apps
- `android/shared/src/commonMain/kotlin/LessonSettings.kt` - The settings of an open lesson, and how the user's settings come back
- `android/shared/src/commonMain/kotlin/LearnedProfile.kt` - The learned words and word pairs of one language, and their stored text
- `android/shared/src/commonMain/kotlin/LearnedWords.kt` - What the Learned Words screen does with the stored text
- `android/shared/src/commonMain/kotlin/LearnedWordsFile.kt` - The JSON file of the export and the import
- `android/shared/src/commonMain/kotlin/JsonText.kt` - JSON helpers for the learned words file and the custom layouts
- `android/shared/src/commonMain/kotlin/ColorPalettes.kt` - 7 color palettes: the standard one, 4 for colorblind mode, Pastel, and custom (ColorPaletteType, ColorEntry)
- `android/shared/src/commonMain/kotlin/CustomPalette.kt` - The stored text of the custom palette, the names of its slots with 8 and 6 sections, and the rules for a hex text and for R, G and B
- `android/shared/src/commonMain/kotlin/CustomLayout.kt` - Custom layout data model, manager, storage interface
- `android/shared/src/commonMain/kotlin/CustomLayoutSerializer.kt` - JSON serialization for custom layouts
- `android/shared/src/commonMain/resources/emoji_data.json` - Vendored Unicode/CLDR-derived emoji plus emoticons dataset

### Android Source Files
- `android/app/src/main/java/com/vatoo/erick/MyInputMethodService.kt` - IME service (top bar, emoji panel, number pad, phrase wheel, suggestions, controller, theming)
- `android/app/src/main/java/com/vatoo/erick/FieldPrivacy.kt` - Which fields are passwords or private, with tests in `FieldPrivacyTest.kt`
- `android/app/src/main/java/com/vatoo/erick/DialAreaLayout.kt` - Area below the top bar; applies the keyboard height setting to the dials, the emoji panel, the number pad and the phrase wheel, and the dial size to the space around the dials
- `android/app/src/main/java/com/vatoo/erick/LivePreviewView.kt`, `android/app/src/main/java/com/vatoo/erick/TopBarTexts.kt` - The live preview, and the text sizes of the suggestions and the block question
- `android/app/src/main/java/com/vatoo/erick/SuggestionText.kt` - How a suggestion looks, and what a screen reader says for it
- `android/app/src/main/java/com/vatoo/erick/KeyboardStyle.kt` - What the stored preferences mean for the drawing (theme, font, palette, layout)
- `android/app/src/main/java/com/vatoo/erick/EmojiPanelView.kt` - Shared-catalog-backed emoji grid, tabs, tone picker, and bottom bar
- `android/app/src/main/java/com/vatoo/erick/NumpadPanelView.kt` - The number pad, drawn from `NumpadLayout`
- `android/app/src/main/java/com/vatoo/erick/GamerWheelView.kt`, `android/app/src/main/java/com/vatoo/erick/GamerWheelGeometry.kt` - The phrase wheel of gamer mode, and the shape of its fields and labels
- `android/app/src/main/java/com/vatoo/erick/GamerInput.kt` - The first finger, held controller buttons, and the hidden keyboard in gamer mode
- `android/app/src/main/java/com/vatoo/erick/GamerPhrasesScreen.kt` - The phrase editor in settings
- `android/app/src/main/java/com/vatoo/erick/KeyboardBackgroundView.kt` - Draws the photo and its overlay behind the keyboard
- `android/app/src/main/java/com/vatoo/erick/KeyboardSurfaces.kt` - Colors of the surfaces and of the overlay
- `android/app/src/main/java/com/vatoo/erick/BackgroundImageStore.kt` - The stored copies of the photo
- `android/app/src/main/java/com/vatoo/erick/BackgroundImageSection.kt` - The photo picker and the background image settings
- `android/app/src/main/java/com/vatoo/erick/EmoticonsAdapter.kt` - Android adapter for the emoticons grid
- `android/app/src/main/java/com/vatoo/erick/JoystickView.kt` - Canvas-based touch input with radial dials
- `android/app/src/main/java/com/vatoo/erick/ErickApplication.kt` - Gives leftover lesson settings back when the process starts
- `android/app/src/main/java/com/vatoo/erick/MainActivity.kt` - Onboarding/setup flow
- `android/app/src/main/java/com/vatoo/erick/SettingsActivity.kt` - Settings host activity
- `android/app/src/main/java/com/vatoo/erick/SettingsScreen.kt` - Jetpack Compose settings (CollapsibleSection accordion)
- `android/app/src/main/java/com/vatoo/erick/SetupWizardDialog.kt` - Draws the setup wizard, and reads and stores its settings
- `android/app/src/main/java/com/vatoo/erick/HapticSettings.kt` - Rows with the vibration strength for each action type
- `android/app/src/main/java/com/vatoo/erick/HapticPlayer.kt` - Plays a haptic pattern on the phone or a controller
- `android/app/src/main/java/com/vatoo/erick/BlockedWordsScreen.kt` - The list of blocked words in settings
- `android/app/src/main/java/com/vatoo/erick/LearnedWordsScreen.kt` - The learned words in settings, with export and import
- `android/app/src/main/java/com/vatoo/erick/LearnedWordsFiles.kt` - Writes the exported file and reads the imported one
- `android/app/src/main/java/com/vatoo/erick/PredictionProfileStore.kt` - The stored text of the learned words, for the keyboard and the screen
- `android/app/src/main/java/com/vatoo/erick/TextAndDialSizeScreen.kt`, `android/app/src/main/java/com/vatoo/erick/KeyboardPreviewView.kt` - The Text and Dial Size screen and its keyboard preview
- `android/app/src/main/java/com/vatoo/erick/SettingsViewModel.kt` - Settings MVVM state holder
- `android/app/src/main/java/com/vatoo/erick/PreferencesManager.kt` - DataStore preferences, recent emoji storage, and AndroidCustomLayoutStorage
- `android/app/src/main/java/com/vatoo/erick/TypedContentStore.kt` - The store that the cloud backup leaves out, for the blocked words and the recent emojis
- `android/app/src/main/java/com/vatoo/erick/RecentEmojisProviderImpl.kt` - Android recent-emoji persistence bridge
- `android/app/src/main/java/com/vatoo/erick/LayoutPreferences.kt` - Legacy layout preference wrapper

### iOS Source Files
- `ios/ERICK/ErickKeyBoard/KeyboardViewController.swift` - Keyboard extension entry point (KeyboardViewModel, KeyboardContainerView, EmojiPanelView)
- `ios/ERICK/ErickKeyBoard/KeyboardContainerView.swift` - SwiftUI top bar, floating mode badge, and joystick, emoji panel, number pad or phrase wheel swap
- `ios/ERICK/ErickKeyBoard/WeakKeyboardDelegate.swift` - The weak link from the state machine to the keyboard
- `ios/ERICK/ErickKeyBoard/KeyboardViewModel.swift` - Extension view state including current keyboard mode and recent emojis
- `ios/ERICK/ErickKeyBoard/JoystickView.swift` - SwiftUI joystick (WheelDirection, WheelMode)
- `ios/ERICK/ErickKeyBoard/KeyboardDialRow.swift` - Both dials and the space around them, also for the preview in the host app
- `ios/ERICK/ErickKeyBoard/KeyboardTopBarViews.swift` - The live preview, the suggestion bar and the block question
- `ios/ERICK/ErickKeyBoard/KeyboardFonts.swift` - Measures texts and the outline of labels
- `ios/ERICK/ERICK/TextAndDialSizeView.swift` - The Text and Dial Size screen of the host app
- `ios/ERICK/ErickKeyBoard/EmojiPanelView.swift` - SwiftUI emoji grid with tabs, tone picker, and bottom bar
- `ios/ERICK/ErickKeyBoard/NumpadPanelView.swift` - The number pad, drawn from `NumpadLayout`
- `ios/ERICK/ErickKeyBoard/GamerWheelView.swift` - The phrase wheel of gamer mode
- `ios/ERICK/ERICK/GamerPhrasesView.swift` - The phrase editor of the host app
- `ios/ERICK/ErickKeyBoard/EmojiCellView.swift` - SwiftUI cell view for one emoji or emoticon entry
- `ios/ERICK/ErickKeyBoard/EmojiCatalog.swift` - Shared-payload loader and category lookup for iOS emoji mode
- `ios/ERICK/ErickKeyBoard/RecentEmojisStore.swift` - App Group-backed recent emoji persistence helper
- `ios/ERICK/ErickKeyBoard/BlockedWordsStore.swift`, `ios/ERICK/ERICK/BlockedWordsStore.swift` - App Group-backed list of blocked words, one copy per target
- `ios/ERICK/ErickKeyBoard/BlockedWordsView.swift`, `ios/ERICK/ERICK/BlockedWordsView.swift` - The blocked words screens of the keyboard and the host app
- `ios/ERICK/ErickKeyBoard/BackgroundImageStore.swift`, `ios/ERICK/ERICK/BackgroundImageStore.swift` - App Group-backed photo behind the keyboard, one copy per target
- `ios/ERICK/ErickKeyBoard/BackgroundImageSection.swift`, `ios/ERICK/ERICK/BackgroundImageSection.swift` - The background image settings of the keyboard and the host app
- `ios/ERICK/ErickKeyBoard/SaveOnReleaseSlider.swift`, `ios/ERICK/ERICK/SaveOnReleaseSlider.swift` - A slider that saves when the user lets go, one copy per target
- `ios/ERICK/ERICK/BackgroundPhotoImporter.swift` - Makes the stored copies of the photo (host app only)
- `ios/ERICK/ErickKeyBoard/SettingsView.swift` - Extension settings (CollapsibleSettingsSection). The editors for custom layouts and for the custom palette are in the host app only
- `ios/ERICK/ErickKeyBoard/SetupWizardView.swift` - The setup wizard, one file for the extension and the host app
- `ios/ERICK/ErickKeyBoard/HapticSettingsView.swift` - Rows with the vibration strength for each action type
- `ios/ERICK/ErickKeyBoard/SettingsObserver.swift` - Tells the open keyboard that a stored setting changed
- `ios/ERICK/ErickKeyBoard/HapticPlayer.swift` - Plays a haptic pattern on the phone
- `ios/ERICK/ErickKeyBoard/IOSCustomLayoutStorage.swift` - App Group-based custom layout persistence
- `ios/ERICK/ERICK/ContentView.swift` - Host app onboarding (StepCard, ControllerStatusCard)
- `ios/ERICK/ERICK/SettingsView.swift` - Host app settings
- `ios/ERICK/ERICK/CustomPaletteEditorView.swift` - The editor for the custom palette of the host app
- `ios/ERICK/ERICK/LearnedWordsView.swift` - The learned words in the host app settings, with export and import
- `ios/ERICK/ERICK/LearnedWordsStore.swift` - The stored text of the learned words in the App Group, and the files of the export and the import
- `ios/ERICK/ERICK/LearningContent.swift` - The stored progress and the stored lesson settings
- `ios/ERICK/ERICK/ERICKApp.swift` - SwiftUI app entry point
- `ios/ERICK/ERICK/ControllerBridge.swift` - GameController ↔ App Group bridge for extension
- `ios/ERICK/ERICK/IOSCustomLayoutStorage.swift` - Custom layout storage (host app target)
- `ios/ERICK/SharedKeyboard.xcframework/` - KMP compiled framework

### Resource Files
- `android/app/src/main/res/xml/method.xml` - IME metadata
- `android/app/src/main/res/xml/file_paths.xml` - The one folder that the share sheet can read
- `android/app/src/main/res/layout/keyboard_simple.xml` - Keyboard XML layout (joystick + preview + suggestions)
- `android/app/src/main/res/drawable/erick_logo.png` - App logo
- `android/app/src/main/res/values/strings.xml` - String resources
- `android/app/src/main/assets/OpenDyslexic-Regular.otf` - Dyslexia-friendly font

## Troubleshooting & Common Issues

### Issue: Shared module not compiling
**Solution**: Ensure Kotlin Multiplatform plugin is installed and Android Studio is updated.

### Issue: IME not showing in system settings
**Solution**: Check AndroidManifest.xml has proper IME service declaration with intent filter.

### Issue: DataStore not persisting
**Solution**: Verify DataStore context is application context, not activity context.

### Issue: JoystickView not responding
**Solution**: Check touch event handling in onTouchEvent() and ensure view is clickable/focusable.

---

**Document Maintained By**: Vatsal Unadkat 
**For Questions**: See [GitHub Issues](https://github.com/vatsalunadkat/ERICKeyboard/issues)
