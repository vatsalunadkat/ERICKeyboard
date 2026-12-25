---
name: erick-run-tests
description: >-
  Run ERICK's checks the way CI does: the shared Kotlin tests, the Android app tests, the Android debug build and the instruction-file sync check.
  Use before a commit or a pull request, when a CI job failed, or when asked to run, narrow or explain the tests.
---

# Run tests

`.github/workflows/ci.yml` runs these on every pull request, and `.github/workflows/ios.yml` runs the shared tests on the iOS simulator and builds the `ERICK` scheme when a file on the `paths` list of that workflow changed. It does not rebuild the framework.
Run the ones your change can break, narrowest first, and report the runner's own summary line.

| You changed | Run from | Command |
|---|---|---|
| Shared Kotlin under `android/shared/` | `android/` | `./gradlew :shared:testAndroidHostTest` |
| Android app code or resources | `android/` | `./gradlew :app:testDebugUnitTest`, then `./gradlew assembleDebug` |
| Swift, or shared Kotlin that iOS uses (Mac with Xcode) | `android/` | `./gradlew :shared:iosSimulatorArm64Test`, then rebuild the framework and build the `ERICK` scheme |
| `AGENTS.md`, `APP_CONTEXT.md`, `.claude/agents/erick-reviewer-sonnet.md` or `scripts/` | the repo root | `python3 scripts/check_ai_docs.py --check`, then `python3 -m unittest discover -s scripts -p 'test_*.py'` |

On Windows, write `python` or `py` in place of `python3`, and in PowerShell or cmd `.\gradlew.bat` in place of `./gradlew`; in Git Bash `./gradlew` works as written.

## One test class

`./gradlew :shared:testAndroidHostTest --tests 'KeyboardStateMachineTest'`

The shared test classes live in `android/shared/src/commonTest/kotlin/`.
A new shared behaviour gets its test there, in the test class of the file it changes.

## What has no automated test

- Android views, the IME service and the Swift code under `ios/` have no automated tests. Plain functions of the Android app have theirs in `android/app/src/test/`. Say what you checked by hand and on which screen sizes, or say that you could not check.
- The iOS app builds only on a Mac with Xcode. CI builds it with the checked-in framework, so an old framework fails the build only when the Swift code needs something that is missing from it.

## When something is missing or fails

- No Java or Android SDK on the machine: do not install them unasked. Push the branch, let the pull request's CI run be the proof, and say so in the pull request.
- The sync check fails and names a file: run `python3 scripts/check_ai_docs.py --write` and commit the result. Never edit a generated copy by hand.
