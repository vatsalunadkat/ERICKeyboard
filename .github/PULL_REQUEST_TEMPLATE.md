<!-- Title: [ERICK-123] What changed   (without a ticket: scope: what changed) -->

## What this does

<!-- Two to five plain sentences. Link the ticket file, and write "Closes #n" for an issue. -->

## Platforms

<!-- What changed in each part, or "no change" and why. A change users can see needs Android and both iOS rows. -->

| Part | Change |
|---|---|
| Shared module (`android/shared`) | |
| Android app | |
| iOS host app | |
| iOS keyboard extension | |

## How it was checked

<!-- Each command with its own summary line, then what you checked by hand and on which device or simulator.
     Add screenshots or a recording for anything a user can see. -->

- [ ] `./gradlew :shared:testAndroidHostTest`
- [ ] `./gradlew :app:testDebugUnitTest`
- [ ] `./gradlew assembleDebug`
- [ ] `python3 scripts/check_ai_docs.py --check`
- [ ] Mac only: `./gradlew :shared:iosSimulatorArm64Test`
- [ ] iOS: the `ERICK` project builds in Xcode after `SharedKeyboard.xcframework` was refreshed, or the reason it was not built

## Docs

<!-- The files updated for this change ("Documentation And Diagram Update Matrix" in AGENTS.md), or "none needed" and why. -->

## Review findings

<!-- The table from /erick-pair-review, or one line saying why no review ran. -->

## Notes for the maintainer

<!-- Decisions the ticket did not settle, assumptions, and what is left for a follow-up. "None." when there are none. -->
