# Review guide

What a reviewer, human or AI, checks in an ERICK pull request.
The shared rules are in `AGENTS.md`; this is the short list for review time.

## Always check

1. **Both platforms.** A user-visible change on Android has its iOS half in the same pull request, in the host app and the keyboard extension, or the description names the blocker. A setting has the same key string and the same default on both.
2. **Shared first.** Typing, chord, controller and prediction behaviour changes in `android/shared/src/commonMain/kotlin/`, not in a platform file, and has a test in `android/shared/src/commonTest/kotlin/`.
3. **The 6-section wheel.** Single swipes stay `NE` Shift, `SE` Space, `S` Period, `SW` Enter, `NW` Backspace, `N` Symbols toggle. An edit to 6-section logic leaves 8-section behaviour as it was. Custom layouts stay off in 6-section mode.
4. **Generated files.** No hand edits under `android/**/build/`, `ios/ERICK/SharedKeyboard.xcframework/` or `android/app/release/baselineProfiles/`. `.github/copilot-instructions.md`, `docs/documentation/APP_CONTEXT.md` and `.claude/agents/erick-reviewer-opus.md` change only through `python3 scripts/check_ai_docs.py --write`.
5. **Docs that would now be wrong.** A gesture, mapping or settings change updates `docs/documentation/User_Guide.md`. An architecture change updates `APP_CONTEXT.md`. A new website page is in the deploy workflow's copy step and in both sitemaps.
6. **Small screens.** A layout change says which phone sizes it was checked on. In the keyboard extension nothing may clip in the available keyboard height.
7. **Privacy.** ERICK promises to run offline and to keep every keystroke on the device. A change to the Android app, the iOS host app or the keyboard extension that logs typed text, keeps it somewhere new, sends anything off the device or adds a permission or an entitlement is flagged, unless the ticket asks for exactly that. The website under `docs/` is not the keyboard: the Google tag its pages already carry is not a finding.

## Do not flag

- The style of code the pull request does not touch.
- The size of `EmojiCatalogPayload.kt`: it is the emoji catalog as data.
- A missing UI test: the repo has none. Ask what was checked by hand instead.
