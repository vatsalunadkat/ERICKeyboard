---
name: erick-platform-parity
description: >-
  Ship a user-visible change on Android and iOS together: shared logic first, then each platform's setting, wiring and strings, then the docs.
  Use when adding or changing a feature, a setting, a learning flow or prediction behaviour, and before a pull request that touches only one platform.
---

# Platform parity

`AGENTS.md` requires a user-visible change to land on both platforms in the same task, unless the task is scoped to one platform or a concrete blocker is written down.
Auto-capitalization (ERICK-163, pull request 71) is the model: each step below names the file it touched.

## Steps

1. **Shared logic and its test.** Behaviour goes in `android/shared/src/commonMain/kotlin/`, its test in `android/shared/src/commonTest/kotlin/`.
   The model: the rule in `KeyboardStateMachine.kt` (`setAutoCapitalizationEnabled`, `refreshAutoCapitalization`), its tests in `KeyboardStateMachineTest.kt`.
2. **Android setting.** A key, a flow and a setter in `PreferencesManager.kt`, the control in `MainSettingsContent.kt`, and `MyInputMethodService.kt` collects the flow and passes it to the state machine.
3. **iOS setting.** The same key string and the same default, as `@AppStorage` on the App Group store, in both `ios/ERICK/ERICK/SettingsView.swift` (the host app) and `ios/ERICK/ErickKeyBoard/SettingsView.swift` (the keyboard extension). `KeyboardViewController.swift` reads it and passes it to the state machine.
4. **Strings.** Text shown on both platforms goes through the shared `ErickAppTranslations.kt`, which each platform reads through its `AppLanguageSupport` file.
5. **The iOS framework.** Xcode links the checked-in `ios/ERICK/SharedKeyboard.xcframework/`. When the shared module's public API changed, rebuild it on a Mac with `./gradlew assembleSharedKeyboardXCFramework` from `android/`. The task builds a debug and a release framework, and the checked-in one is the release build: `android/shared/build/XCFrameworks/release/SharedKeyboard.xcframework`. Replace the checked-in folder with a copy of it in the same pull request, and never edit a file in it by hand. When Claude Code refuses the copy because of the edit guard, the person does the copy. Without a Mac, say that the framework is stale and what must be rebuilt.
6. **Docs.** `docs/documentation/User_Guide.md` for the behaviour, `APP_CONTEXT.md` for the architecture (then `python3 scripts/check_ai_docs.py --write`), the ticket in `docs/documentation/Jira/`, and `CHANGELOG.md` when users will notice.

## The table for the pull request

One row per part you changed. A row with one side empty needs its blocker written beside it.

| Part | Android | iOS | Must be the same |
|---|---|---|---|
| Setting key and default | `PreferencesManager.kt` | both `SettingsView.swift` files | key string, default |
| Applied in | `MyInputMethodService.kt` | `KeyboardViewController.swift` | behaviour |
| Shown as | `MainSettingsContent.kt` | both `SettingsView.swift` files | label, place in settings |
