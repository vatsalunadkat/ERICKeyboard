<a name="readme-top"></a>

<div align="center">
  <h3 align="center">Ergonomic Radial Inclusive Controller Keyboard (ERICK)</h3>
  <p align="center"><strong>Current Version: v2.2.0</strong></p>

  <p align="center">
    An accessibility-first keyboard and assistive technology project for Android and iOS that replaces tiny keys with two large directional controls.
    <br />
    Type with touch or a physical game controller, use it as a lower-effort virtual keyboard, learn with guided quickstart and practice lessons, switch across 10 supported keyboard languages, and get offline learned word prediction. ERICK sends nothing that you type to anybody.
    <br />
    <br />
    <a href="https://play.google.com/store/apps/details?id=com.vatoo.erick"><img src="https://img.shields.io/badge/Google_Play-v2.2.0-34A853?logo=google-play&logoColor=white" alt="Get ERICK v2.2.0 on Google Play" /></a>
    <a href="#availability"><img src="https://img.shields.io/badge/iOS_App_Store-Coming_Soon-0A84FF?logo=apple&logoColor=white" alt="iOS App Store release coming soon" /></a>
    <br />
    <br />
    <a href="https://vatsalunadkat.github.io/ERICKeyboard/"><strong>Website</strong></a>
    Â·
    <a href="APP_CONTEXT.md"><strong>View Architecture & App Context</strong></a>
    ·
    <a href="docs/documentation/User_Guide.md"><strong>User Guide</strong></a>
    ·
    <a href="docs/documentation/Research/README.md"><strong>Research</strong></a>
    ·
    <a href="AGENTS.md"><strong>AI Agent Guide</strong></a>
    ·
    <a href="CHANGELOG.md"><strong>Changelog</strong></a>
    <br />
    <br />
    <a href="https://github.com/vatsalunadkat/ERICKeyboard/issues">Report Bug</a>
    ·
    <a href="https://github.com/vatsalunadkat/ERICKeyboard/issues">Request Feature</a>
  </p>
</div>

## About The Project
<div align="center">
  <img src="docs/documentation/logo/ERICK_feature_graphic_black.png" alt="ERICK Feature Graphic" width="700" />
</div>

ERICK is an accessibility-first keyboard. Instead of asking the user to hit rows of small keys, it uses two large directional controls. Moving the left and right controls together creates a character "chord." The same system works with on-screen touch controls or with physical gaming controllers such as DualShock, Xbox, and 8BitDo pads.

ERICK is designed first for people who struggle with standard touch keyboards, especially users with motor limitations, repetitive strain issues, or situations where precise tapping is uncomfortable. At the same time, it can also help many everyday users by making typing more predictable on small screens, enabling controller-based typing or gamepad typing on TVs and consoles, and supporting lower-visual-demand typing.

The default Logical layout uses a clear A-Z arrangement to make learning easier for new users and for people who prefer a simple, easy-to-follow pattern. An Efficiency layout is also included for users who want faster typing after practice. ERICK also includes guided quickstart flows, reusable practice lessons and quote practice, controller diagnostics and tuning on Android, offline learned word prediction, live previews, left-handed mode, dyslexia-friendly fonts, colorblind-safe palettes, haptic and controller rumble feedback, theme support, and custom layouts.

Everything runs fully offline. ERICK requests no internet permission, sends no typing data, and learns your words only on your device, making it a privacy-focused keyboard as well as an accessibility keyboard.

## Why ERICK Matters

ERICK is built around the idea that accessibility should improve the product for everyone, not only for a small group of users.

- Large touch targets can help people with limited dexterity, but they also reduce mistakes on small screens.
- Controller support can help users who cannot rely on touch, but it also makes sense for couches, TVs, and gaming setups.
- Predictive text can reduce effort for users with fatigue or motor limitations, while also speeding up everyday typing.
- Offline privacy protects vulnerable users and gives privacy-conscious users a keyboard they can actually trust.

## Key Use Cases

- Accessible typing for people with motor disabilities, limited finger dexterity, or repetitive strain injuries
- Controller-based typing on gaming consoles, smart TVs, and set-top boxes
- Low-visual-demand or eyes-free typing
- Typing while commuting or multitasking
- Privacy-preserving alternative to data-collecting commercial keyboards

### Built With

[![Android](https://img.shields.io/badge/Android-3DDC84?logo=android&logoColor=white)](#) [![iOS](https://img.shields.io/badge/iOS-000000?logo=ios&logoColor=white)](#) [![Kotlin](https://img.shields.io/badge/Kotlin-%237F52FF.svg?logo=kotlin&logoColor=white)](#) [![Swift](https://img.shields.io/badge/Swift-F05138?logo=swift&logoColor=white)](#) [![Kotlin Multiplatform](https://img.shields.io/badge/KMP-7F52FF?logo=kotlin&logoColor=white)](#) [![SwiftUI](https://img.shields.io/badge/SwiftUI-0D96F6?logo=swift&logoColor=white)](#) [![DataStore](https://img.shields.io/badge/DataStore-3DDC84?logo=android&logoColor=white)](#)

## Availability

- Android: v2.2.0 is available on [Google Play](https://play.google.com/store/apps/details?id=com.vatoo.erick).
- iOS: App Store release coming soon. Source builds remain available from the Xcode project under `ios/`.
- Website: [vatsalunadkat.github.io/ERICKeyboard](https://vatsalunadkat.github.io/ERICKeyboard/)

## Features

### Current Implementation

- [x] Cross-platform keyboard support on Android and iOS with touch and physical controller input
- [x] Dual-dial chorded typing with 8-section and optional 6-section modes, live previews, and utility swipes
- [x] Three input modes: Quick Type, Steady Type, and One-Handed
- [x] Three layout modes: Logical, Efficiency, and Custom, plus a custom layout creator
- [x] Emoji keyboard mode with shared Unicode/CLDR category tabs, long-press skin tones, 32-item recents, and a built-in emoticons category
- [x] Number pad mode with large keys, a second page of symbols, and the same accelerating backspace as the dials
- [x] Gamer mode with a wheel of ready-made phrases that you can edit: two flicks type a phrase, with one finger or one controller stick
- [x] Shared keyboard-language profiles and localized app UI for English, Spanish, Portuguese, French, German, Italian, Norwegian Bokmal, Danish, Swedish, and Finnish
- [x] Offline typing assistance with autocorrect, next-word suggestions, and per-language learned prediction profiles that you can view, edit, export, and import
- [x] Guided learning flows including Quickstart, Practice Hub lessons, and quote practice
- [x] Controller-focused features including Android diagnostics, controller tuning, and supported controller rumble
- [x] Accessibility and personalization options including left-handed mode, colorblind-safe palettes, custom colors, theme support, a photo behind the keyboard, and OpenDyslexic
- [x] Typing polish such as haptic feedback, typing sounds, shift and Caps Lock indicators, accelerating backspace, and offline-first privacy

### Future Directions

- [ ] Non-English Efficiency layouts and broader language or script expansion
- [ ] iOS App Store release packaging and parity validation
- [ ] Improved Word Prediction and User Dictionaries
- [ ] Typing analytics and improvement tracking

## Project Structure

```text
ERICK/
├── android/                     Android implementation
│   ├── app/                     Android app module
│   ├── shared/                  Kotlin Multiplatform shared module
│   └── README.md                Android setup guide
├── ios/                         iOS implementation
│   ├── ERICK/                   Xcode project
│   └── README.md                iOS setup guide
├── docs/                        Website and documentation
│   ├── documentation/
│   │   ├── APP_CONTEXT.md      Mirrored architecture copy for docs navigation
│   │   ├── User_Guide.md
│   │   ├── Jira/
│   │   └── Research/
│   ├── index.html
│   ├── accessibility.html
│   ├── who-benefits.html
│   ├── releases.html
│   ├── privacy-policy.html
│   ├── robots.txt
│   └── sitemap.xml
├── APP_CONTEXT.md               Canonical architecture doc
├── CHANGELOG.md
├── PROJECT_PROMPT.md
└── README.md
```

## Project Artifacts

### Higher-Quality MP4 Previews

Use these direct clips when the GIF previews look too compressed in GitHub.

- [Quick Type](docs/documentation/demo%20files/0.7.4-beta_quick_type_input_mode.mp4)
- [Steady Type](docs/documentation/demo%20files/0.7.4-beta_steady_type_input_mode.mp4)
- [One-Handed](docs/documentation/demo%20files/0.7.4-beta_one_handed_input_mode_using_finger_to_type.mp4)
- [Controller typing](docs/documentation/demo%20files/v1.0_android_controller.mp4)
- [Alternative controller typing](docs/documentation/demo%20files/v1.2_controller_using_fists.mp4)
- [Quote practice](docs/documentation/demo%20files/v0.5.1-alpha_quotes_game.mp4)

### Input Modes
<p>
  <img src="docs/documentation/demo%20files/0.7.4-beta_quick_type_input_mode.gif" height="360" alt="Quick Type input mode demo" />
  <img src="docs/documentation/demo%20files/0.7.4-beta_steady_type_input_mode.gif" height="360" alt="Steady Type input mode demo" />
  <img src="docs/documentation/demo%20files/0.7.4-beta_one_handed_input_mode_using_finger_to_type.gif" height="360" alt="One-Handed input mode demo" />
</p>

### Controller And Accessibility
<p>
  <img src="docs/documentation/demo%20files/v1.0_android_controller.gif" height="360" alt="Android controller typing demo" />
  <img src="docs/documentation/demo%20files/v1.2_controller_using_fists.gif" height="360" alt="Alternative controller typing demo" />
  <img src="docs/documentation/demo%20files/v1.2_six_dial_mode.png" height="360" alt="6-section dial mode screenshot" />
</p>

### Practice
<p>
  <img src="docs/documentation/demo%20files/v0.5.1-alpha_quotes_game.gif" height="360" alt="Quote practice game demo" />
</p>

## Documentation

| Document | Description |
| --- | --- |
| [AGENTS.md](AGENTS.md) | Short AI-first workflow, validation commands, and hotspot guide |
| [APP_CONTEXT.md](APP_CONTEXT.md) | Canonical architecture, class diagrams, sequence diagrams, and component docs |
| [User Guide](docs/documentation/User_Guide.md) | End-user guide for typing, settings, accessibility, and troubleshooting |
| [Research](docs/documentation/Research/README.md) | Research notes, layout optimization, and academic references |
| [CHANGELOG.md](CHANGELOG.md) | Version history and release notes |
| [Sprint Archives](docs/documentation/Jira/) | Jira ticket archives |

## AI Tooling

ERICK keeps one source of shared agent rules, `AGENTS.md`, and a thin file per tool that points to it or is generated from it. These were cross-checked against the tools' documented instruction surfaces on 2026-12-04.

| Tool | Files ERICK maintains | Notes |
| --- | --- | --- |
| GitHub Copilot | `AGENTS.md` and the nested `AGENTS.md` files, `.github/copilot-instructions.md`, `.github/workflows/copilot-setup-steps.yml` | Copilot's cloud agent, Copilot code review on GitHub.com, and Copilot Chat in VS Code read `AGENTS.md`. Copilot Chat on GitHub.com and in JetBrains IDEs (Android Studio), Xcode, Visual Studio, and Eclipse, and Copilot code review in VS Code, Visual Studio, JetBrains IDEs, and Xcode, read `.github/copilot-instructions.md` and not `AGENTS.md`, so that file is generated from `AGENTS.md` by `scripts/check_ai_docs.py`. The setup-steps workflow installs Java and builds once for Copilot's cloud agent. |
| Claude Code | `CLAUDE.md` and the nested `CLAUDE.md` files, `.claude/skills/`, `.claude/agents/`, `.claude/settings.json` | Claude Code reads `CLAUDE.md`, not `AGENTS.md` directly, so each `CLAUDE.md` imports the `AGENTS.md` beside it. The skills are the project's workflow as commands, the agents are an implementer and two read-only reviewers, and the settings file blocks hand edits to generated files when Claude Code is started in the repository's root folder. |
| Cursor | `AGENTS.md` and the nested `AGENTS.md` files, `.cursor/rules/erick-ai-first.mdc` | Cursor reads `AGENTS.md` in the root and in subdirectories. The project rule is a short always-on pointer to it. |
| Codex | `AGENTS.md` and the nested `AGENTS.md` files | Codex layers `AGENTS.md` files from the repo root down to the current working directory, with nearer files taking precedence. |

Important scoped files for lower-context or weaker models:

- `android/AGENTS.md` and `android/CLAUDE.md` for Android UI, IME, and screen-size guidance
- `ios/AGENTS.md` and `ios/CLAUDE.md` for iOS keyboard-extension and host-app layout guidance
- `docs/AGENTS.md` and `docs/CLAUDE.md` for website responsiveness, mirrored docs, and diagram updates
- `docs/documentation/Research/AGENTS.md` and `docs/documentation/Research/CLAUDE.md` for Python research scripts and reproducible research workflow

When you update a shared AI workflow rule, change `AGENTS.md` only, then run `python3 scripts/check_ai_docs.py --write` (on Windows, `python` or `py` in place of `python3`) to regenerate `.github/copilot-instructions.md` and the mirrored `docs/documentation/APP_CONTEXT.md`. The same command regenerates `.claude/agents/erick-reviewer-opus.md` from `erick-reviewer-sonnet.md`. Every pull request runs the same script with `--check`, next to the shared tests, the Android app tests and the Android debug build, in `.github/workflows/ci.yml`. A change to a file on the `paths` list of `.github/workflows/ios.yml` also runs that workflow on a Mac.

## Contributing

[`CONTRIBUTING.md`](CONTRIBUTING.md) is the path a change takes from an idea to a merged pull request, with or without an AI assistant. [`REVIEW.md`](REVIEW.md) is the list every review goes through. A new pull request starts from [the template](.github/PULL_REQUEST_TEMPLATE.md), which asks each one for the same sections.

Set up the platform you will work on first:

- [Android setup](android/README.md)
- [iOS setup](ios/README.md)

## Contributors

<p>
  <a href="https://github.com/bisensamiksha"><img src="https://github.com/bisensamiksha.png?size=64" width="48" height="48" alt="Samiksha Bisen" /></a>
  <a href="https://github.com/xingxingyxx"><img src="https://github.com/xingxingyxx.png?size=64" width="48" height="48" alt="xingxingyxx" /></a>
  <a href="https://github.com/aditursynn"><img src="https://github.com/aditursynn.png?size=64" width="48" height="48" alt="Adilet Tursynn" /></a>
  <a href="https://github.com/agpaneri-98"><img src="https://github.com/agpaneri-98.png?size=64" width="48" height="48" alt="Angeliki Paneri" /></a>
  <a href="https://github.com/nazgulengvall"><img src="https://github.com/nazgulengvall.png?size=64" width="48" height="48" alt="Nazgul Engvall" /></a>
  <a href="https://github.com/VilgotM"><img src="https://github.com/VilgotM.png?size=64" width="48" height="48" alt="VilgotM" /></a>
  <a href="https://github.com/connect2taimoormalik"><img src="https://github.com/connect2taimoormalik.png?size=64" width="48" height="48" alt="VilgotM" /></a>
</p>

Samiksha Bisen (Android and iOS), Xingxing Yang (Kotlin Multiplatform and controller support), Adilet Tursynn (Research), Angeliki Paneri (UI/UX Design), Nazgul Engvall (Android settings), and Vilgot M (Android UI and polish), Taimoor Malik (Android, Kotlin Multiplatform).

## License

This project is **source available**, not open source. It is free for personal, educational, and accessibility use. Commercial use and modified redistribution require written permission. See [LICENSE](LICENSE) for full terms.

## Contact

Vatsal Paresh Unadkat  
LinkedIn: [https://www.linkedin.com/in/vatsalunadkat/](https://www.linkedin.com/in/vatsalunadkat/)  
Project Link: [https://github.com/vatsalunadkat/ERICKeyboard](https://github.com/vatsalunadkat/ERICKeyboard)

<p align="right">(<a href="#readme-top">back to top</a>)</p>
