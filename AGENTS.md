# ERICK AI Agent Guide

## Purpose

This file is the single source of the shared rules for every coding agent in this repository. Codex and Cursor read it directly, Claude Code imports it from `CLAUDE.md`, and GitHub Copilot reads it directly or through the generated `.github/copilot-instructions.md`. Change a shared rule here and nowhere else.

## Tool Surfaces

- `AGENTS.md` - the single source of the shared rules; read directly by Codex, Cursor, GitHub Copilot's cloud agent, Copilot code review on GitHub.com, and Copilot Chat in VS Code
- `CLAUDE.md` - Claude Code root instructions; it imports `AGENTS.md` instead of repeating it
- `.github/copilot-instructions.md` - generated from this file by `scripts/check_ai_docs.py`; Copilot Chat on GitHub.com and in JetBrains IDEs (Android Studio), Xcode, Visual Studio, and Eclipse, and Copilot code review in VS Code, Visual Studio, JetBrains IDEs, and Xcode, read this file and not `AGENTS.md`, so it carries the core sections word for word
- `.cursor/rules/erick-ai-first.mdc` - a short always-on pointer to this file; Cursor reads `AGENTS.md` and the nested files itself
- `.github/instructions/*.instructions.md` - optional GitHub Copilot path-specific instructions; none exist today
- `.github/workflows/ci.yml` - runs the shared tests, the Android app tests, the Android debug build, and the instruction-file sync check on every pull request
- `.github/workflows/ios.yml` - runs the shared tests on the iOS simulator and builds the iOS app, when a file on the `paths` list of the workflow changed
- `.github/workflows/copilot-setup-steps.yml` - installs Java, restores the Gradle cache, and builds once for GitHub Copilot's cloud agent
- `.claude/skills/` - the project's skills for Claude Code: `erick-start-work`, `erick-run-tests`, `erick-platform-parity`, `erick-pair-review`, `erick-pr-description`, `erick-website-page`, and `erick-release`; GitHub's documentation also lists this folder as a project skills location for Copilot's agent features
- `.claude/agents/` - Claude Code subagents: `erick-implementer`, `erick-reviewer-sonnet`, and `erick-reviewer-opus`, which `scripts/check_ai_docs.py` generates from `erick-reviewer-sonnet`
- `.claude/settings.json` - Claude Code edit guards for the generated files; they load only when Claude Code is started in the repository's root folder
- `REVIEW.md` - what every review checks; the reviewer agents read it, and so does Copilot code review on GitHub.com
- `CONTRIBUTING.md` and `.github/PULL_REQUEST_TEMPLATE.md` - the path of a change, for people and for the skills above
- `android/AGENTS.md` and `android/CLAUDE.md` - Android-specific instructions
- `ios/AGENTS.md` and `ios/CLAUDE.md` - iOS-specific instructions
- `docs/AGENTS.md` and `docs/CLAUDE.md` - docs and website subtree instructions
- `docs/documentation/Research/AGENTS.md` and `docs/documentation/Research/CLAUDE.md` - research and Python workflow instructions

## Minimal Workflow

1. Read this file and the smallest set of local code, tests, and canonical docs that govern the task.
2. Identify the owning code path before editing; do not start from a wrapper if a nearby owner decides the behavior.
3. Make the smallest correct change.
4. Run the narrowest validation that can falsify the change.
5. Update the tests, docs, and diagrams triggered by the change.
6. If the workflow allows git writes, commit and push small validated checkpoints on the current branch.
7. If a user-visible feature, setting, learning flow, or prediction behavior changes on Android, mirror it on iOS in the same pass unless the task is explicitly platform-specific or a concrete blocker is documented.

## Working Posture

### 1. Think Before Coding

- State assumptions explicitly. If multiple interpretations exist, surface them instead of picking silently.
- Start from the nearest owning abstraction, test, or call site before broad repo exploration.
- Push back when a simpler or safer approach exists.

### 2. Simplicity First

- Prefer the smallest behavior-preserving change that solves the request.
- Avoid speculative abstractions, configuration, or edge-case handling that the task does not require.
- If 200 lines can be 50 without losing clarity, simplify.

### 3. Surgical Changes

- Touch only the files and lines that directly serve the task.
- Match local style; do not refactor, reformat, or delete adjacent code unless the request requires it.
- Clean up only the unused code your own change creates.

### 4. Goal-Driven Execution

- Name one cheap discriminating check before the first edit.
- Validate with the narrowest relevant command, test, or diagnostic before widening scope.
- If behavior changes, update the closest tests and docs in the same pass.

## Read Order

1. `AGENTS.md`
2. The nested `AGENTS.md` of the subtree you edit (`android/`, `ios/`, `docs/`, or `docs/documentation/Research/`)
3. `PROJECT_PROMPT.md` or the repo-root `APP_CONTEXT.md` only if nearby code and this file are insufficient
4. The active ticket in `docs/documentation/Jira/` when the work references an `ERICK-###` item

## Read-First Checklist

- Behavior, gestures, controller input, or dial geometry: read the owning shared file in `android/shared/src/commonMain/kotlin/`, the nearest shared tests, and the relevant user-facing docs before editing.
- Android UI, IME, Compose, or controller-diagnostics layout work: read `android/AGENTS.md` first.
- iOS host app, keyboard extension, SwiftUI, or controller-layout work: read `ios/AGENTS.md` first.
- Settings, onboarding, practice, or diagnostics flows: read the nearest Android or iOS screen/controller plus the matching ticket or guide.
- Architecture, module ownership, or file-splitting work: read the repo-root `APP_CONTEXT.md` first.
- Docs, website, diagrams, or release notes: read `docs/AGENTS.md` first.
- Research, optimizer, analysis scripts, or corpus-processing work: read `docs/documentation/Research/AGENTS.md` first.
- If code and docs disagree, verify shipped behavior in code and tests, then update docs to match the shipped behavior.

## Project In Brief

- ERICK is a dual-joystick keyboard for Android and iOS. Users type by combining a left and a right directional swipe into a character chord, by touch or with a physical game controller.
- Two dial modes coexist, and `DialSectionMode` defaults to `EIGHT_SECTION`:
  - 8-section: 8 directions per dial, 45° segments, 8 x 8 = 64 chord positions
  - 6-section: 6 directions per dial, 60° segments, 6 x 6 = 36 chord positions, two inner rings on the left dial instead of three, and a symbols layer
- Shared logic is authoritative: all input flows through `KeyboardStateMachine`, and `KeyboardActionDelegate` bridges it to each platform's UI.
- Preferences: Android uses DataStore through `PreferencesManager.kt`; iOS uses `@AppStorage` with the App Group.

## Authoritative Code Paths

- Shared typing and controller behavior lives in `android/shared/src/commonMain/kotlin/`.
  - `KeyboardContracts.kt` - enums (`Direction`, `KeyboardMode`, `DialSectionMode`, `InputAction`) and `KeyboardActionDelegate`
  - `KeyboardLogic.kt` - direction detection, chord maps, and single-swipe actions for both dial modes
  - `KeyboardStateMachine.kt` - chord firing, word buffer, suggestions, mode transitions, auto-capitalization, and accelerating backspace
  - `ControllerInputProcessor.kt` - controller stick normalization and direction resolution
  - `WordPredictionEngine.kt` - prediction ranking, dictionaries, and learning
  - `KeyboardLanguageProfiles.kt`, `PredictionProfileBundle.kt`, and `ErickAppTranslations.kt` - language profiles, profile bundling, and shared translations
  - `CustomLayout.kt`, `CustomLayoutSerializer.kt`, `ColorPalettes.kt`, and `CustomPalette.kt` - custom layouts and color palettes
- Android UI, host-app, and IME behavior lives in `android/app/src/main/java/com/vatoo/erick/`.
  - `MyInputMethodService.kt` - the IME service and the `KeyboardActionDelegate` bridge
  - `JoystickView.kt` - dial state and orchestration
  - `PreferencesManager.kt` - DataStore preferences
  - `MainActivity.kt` - the host app's entry screen
- iOS keyboard extension behavior lives in `ios/ERICK/ErickKeyBoard/`.
  - `KeyboardViewController.swift` - the `UIInputViewController` and delegate integration
  - `KeyboardViewModel.swift` and `KeyboardContainerView.swift` - visual state and the SwiftUI container
  - `JoystickView.swift` and `SettingsView.swift` - the dials and the extension's settings
- The iOS host app lives in `ios/ERICK/ERICK/`.
  - `ContentView.swift` - the host app's main screen
  - `SettingsView.swift` - host-app settings, stored in the App Group that the extension reads
  - `TypingGameView.swift`, `LearningHubViews.swift`, and `HelpView.swift` - practice and help
- Website and end-user docs live in `docs/`.

## Critical Invariants

- Start behavior changes in the shared module unless the change is purely platform UI.
- User-visible Android and iOS behavior should stay aligned. If one platform receives a new feature, settings change, learning flow update, or predictor behavior adjustment, implement the same product behavior on the other platform in the same task unless the user explicitly scopes the work to one platform or a concrete blocker is called out.
- The 6-section utility wheel is rotated `-30°` from the older draft design.
- Current 6-section single-swipe actions are:
  - `NE` = Shift
  - `SE` = Space
  - `S` = Period
  - `SW` = Enter
  - `NW` = Backspace
  - `N` = Symbols toggle
- The 8-section and 6-section modes must continue to coexist. Do not regress 8-section behavior while editing 6-section logic.
- Custom layouts are currently disabled in 6-section mode. Do not re-enable them accidentally.
- The ERICK apps (the Android app, the iOS host app, and the keyboard extension) run offline and keep every keystroke on the device, as the README promises. Do not add a network call, a permission, or an entitlement to them, and do not log typed text or keep it anywhere new, unless the task asks for exactly that. The public website under `docs/` is not the keyboard: its pages keep the Google tag they already carry.

## High-Risk Or High-Value Edit Surfaces

- Android settings are split: start in `MainSettingsContent.kt`, `CustomPaletteEditorScreen.kt`, `CustomLayoutListScreen.kt`, or `CustomLayoutEditorScreen.kt` before editing the `SettingsScreen.kt` or `SettingsActivity.kt` wrappers.
- Android host learning flows live in `MainScreenContent.kt`, `PracticeHubActivity.kt`, and `HelpActivity.kt`.
- Android controller diagnostics live in `ControllerDiagnosticsActivity.kt` and must reuse shared `ControllerInputProcessor.kt`.
- `android/app/src/main/java/com/vatoo/erick/JoystickView.kt` owns dial state and orchestration, but drawing helpers live in `JoystickDrawingUtils.kt`, `JoystickCharacterRenderer.kt`, `JoystickSectionRenderer.kt`, and `JoystickRightDialRenderer.kt`.
- `ios/ERICK/ErickKeyBoard/KeyboardViewController.swift` still owns controller and delegate integration, while visual state and container UI live in `KeyboardViewModel.swift` and `KeyboardContainerView.swift`.
- `ios/ERICK/ErickKeyBoard/SettingsView.swift` is slimmer after ERICK-141. The custom palette editor (`CustomPaletteEditorView.swift`) and the custom layout editor are in the host app only: a keyboard cannot type into its own text fields.

## Feature Map

Features that shipped after the ERICK-141 hardening pass, with the files that own them:

- Emoji panel (ERICK-161): `KeyboardMode.EMOJI` and `InputAction.TOGGLE_EMOJI` in `KeyboardContracts.kt`, and `toggleEmojiPanel` in `KeyboardStateMachine.kt`; Android `EmojiPanelView.kt` and `RecentEmojisProviderImpl.kt`; iOS `EmojiPanelView.swift`, `EmojiCatalog.swift`, and `EmojiCellView.swift`. `EmojiCatalogPayload.kt` holds the whole emoji catalog as one string of about 240 KB: search it instead of reading it in full, and change it only when the emoji data itself changes.
- Auto-capitalization (ERICK-163): the rule and its state live in `KeyboardStateMachine.kt` (`setAutoCapitalizationEnabled`, `refreshAutoCapitalization`), with tests in `KeyboardStateMachineTest.kt`. The `auto_capitalization` setting is stored by Android `PreferencesManager.kt` and by the iOS `SettingsView.swift` files through the App Group, and applied in `MyInputMethodService.kt` and `KeyboardViewController.swift`.

## Documentation Drift Risks

- The repo-root `APP_CONTEXT.md` is canonical. `docs/documentation/APP_CONTEXT.md` is a mirrored copy for docs navigation; update the root file, then run `python3 scripts/check_ai_docs.py --write` to copy it. CI fails while the two differ.
- `PROJECT_PROMPT.md`, `docs/documentation/User_Guide.md`, and ticket docs can drift from shipped behavior. If you change gestures, mappings, onboarding flows, or controller behavior, update the relevant docs in the same pass.
- Shared AI workflow rules live in this file only. `.github/copilot-instructions.md` is generated from it: after changing a section it carries, run `python3 scripts/check_ai_docs.py --write`. CI fails while they differ. `CLAUDE.md`, `.cursor/rules/erick-ai-first.mdc`, and `CURSOR.md` only point here, so they need no edit. `REVIEW.md` and `CONTRIBUTING.md` point here for the rules too: a rule belongs in this file, not in them.
- `.claude/agents/erick-reviewer-opus.md` is generated from `.claude/agents/erick-reviewer-sonnet.md` by the same script. Change the Sonnet file, then run it with `--write`.

## Documentation And Diagram Update Matrix

- Architecture, ownership, module moves, or major flow changes: update `APP_CONTEXT.md`, then sync `docs/documentation/APP_CONTEXT.md` with `python3 scripts/check_ai_docs.py --write`, and update `ERICK_architecture.drawio` when the diagram would otherwise lie.
- Dial geometry, gesture mappings, preview ordering, or layout rules: update `docs/documentation/User_Guide.md`, the relevant Jira ticket, and `docs/documentation/joystick_wireframe.drawio` when geometry or labeled controls changed.
- Public feature descriptions, install flow, availability, or store messaging: update `README.md` and the affected website pages under `docs/`.
- Release-note-worthy user-visible changes: update `CHANGELOG.md`.
- If a `.drawio` source changes and a checked-in export exists beside it, refresh the export when possible or explicitly note the export gap.
- Do not update legacy or research docs unless the task actually changes them.

## Git Workflow For Autonomous Agents

- Stay on the current branch unless the user explicitly asks for branch creation. Approving the summary that `/erick-start-work` shows, which names the branch, is such a request.
- If commit and push are allowed in the workflow, prefer frequent small validated commits at natural checkpoints instead of one large opaque diff.
- Use commit subjects in the form `scope: outcome` when possible.
- Add a detailed commit body that states why the change was made, the important implementation notes, and how it was validated.
- Do not force-push, rewrite history, or commit unrelated changes unless explicitly asked.
- If the environment or user does not allow autonomous git writes, leave the work in a commit-ready state and report the recommended commit message.

## Generated Or Derived Artifacts

- Avoid editing `android/**/build/` outputs.
- Avoid editing `ios/ERICK/SharedKeyboard.xcframework/` by hand.
- Avoid touching `android/app/release/baselineProfiles/*.dm` unless the task is explicitly about regenerating release artifacts.
- Never edit by hand what `scripts/check_ai_docs.py --write` generates: `.github/copilot-instructions.md`, `docs/documentation/APP_CONTEXT.md`, and `.claude/agents/erick-reviewer-opus.md`.

## Validation Commands

Run Gradle from `android/`: `./gradlew <task>` on macOS, Linux, and in Git Bash on Windows; `.\gradlew.bat <task>` in PowerShell or cmd. Where a command starts with `python3`, write `python` or `py` on Windows.

- Android shared tests: `./gradlew :shared:testAndroidHostTest`
- Android app tests: `./gradlew :app:testDebugUnitTest`
- Shared tests on the iOS simulator (Mac with Xcode): `./gradlew :shared:iosSimulatorArm64Test`
- Android app build: `./gradlew assembleDebug`
- Rebuild the iOS shared framework: `./gradlew assembleSharedKeyboardXCFramework`
- iOS app and extension: build the `ERICK` Xcode project after refreshing `SharedKeyboard.xcframework`
- AI instruction files and the mirrored `APP_CONTEXT.md`: `python3 scripts/check_ai_docs.py --check` from the repo root

Every pull request runs the shared tests, the Android app tests, the Android debug build, and the sync check in `.github/workflows/ci.yml`. A pull request that changes `ios/`, `android/shared/`, a Gradle file that the shared tests read, or `.github/workflows/ios.yml` also runs the shared tests on the iOS simulator and builds the iOS app. Markdown files do not count, and the `paths` list of that workflow is the exact set. That build uses the checked-in `SharedKeyboard.xcframework` and does not rebuild it, so an old framework fails it only when the Swift code needs something that is missing from it.

If the machine does not have Java, Xcode, or the required SDKs configured, use editor diagnostics and call out the validation gap explicitly.

For docs-only work, validate by rereading the changed markdown, HTML, and diagram-related notes for consistency, mirrored-doc sync, and link/path accuracy.

## Current Repo-Level Gaps

- Automated coverage is still thin outside the shared logic, controller processing, and state-machine tests.
- Several UI files are still large enough that lower-context agents should route through the owning extracted surface before editing.
- AI-facing docs previously drifted from the shipped 6-section mapping. Preserve the corrected mapping above.

## Planning Tickets

- `docs/documentation/Jira/ERICK-141.md` records the AI-first repository hardening plan and its dated follow-ups; changes to the agent setup get a new dated follow-up section there.
- Feature work starts from the `ERICK-###` ticket the task names. When a ticket's status and the code disagree, the code and its tests are the truth: fix the ticket.
