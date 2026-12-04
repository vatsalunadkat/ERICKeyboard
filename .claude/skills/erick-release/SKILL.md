---
name: erick-release
description: >-
  Prepare an ERICK release in a pull request: bump the version on both platforms, write the changelog and the release notes page, and list what is left for the owner.
  Use when asked to prepare, cut or bump a release or a version. It never tags, uploads to a store or publishes.
---

# Release

A release is prepared in a pull request and published by the owner.
This skill stops before the tag: the `v<version>` tag, the GitHub release, and the Play Store and App Store uploads are the owner's steps.

## 1. Version numbers

| Where | What |
|---|---|
| `android/app/build.gradle.kts` | `versionName` to the new version, `versionCode` up by one |
| `ios/ERICK/ERICK.xcodeproj/project.pbxproj` | every `MARKETING_VERSION` to the new version, every `CURRENT_PROJECT_VERSION` up by one |

Afterwards `grep -o "MARKETING_VERSION = [^;]*\|CURRENT_PROJECT_VERSION = [^;]*" ios/ERICK/ERICK.xcodeproj/project.pbxproj | sort | uniq -c` shows one value for each name.

## 2. Release notes

- `CHANGELOG.md`: a new `## [v<version>] - Current` section at the top, with the user-visible changes since the last tag (`git log v<last version>..HEAD --oneline`). The section that said `Current` gets its release date instead.
- `docs/releases.html`: the same notes for the website.
- Check every line against the code. A feature that exists on one platform only is announced for that platform only.

## 3. Places that name the current version

`grep -rln "<old version>" --include='*.md' --include='*.html' --include='*.drawio' . | grep -v "docs/documentation/Research\|docs/v1"` lists them.
Change the ones that state the current version or availability, such as the README, `PROJECT_PROMPT.md`, `APP_CONTEXT.md` (then `python3 scripts/check_ai_docs.py --write`), the user guide, the site's pages and the architecture diagram `ERICK_architecture.drawio`.
Leave history as it is: older changelog sections and tickets.

## 4. Checks

Run the `erick-run-tests` skill.
Do not hand-edit `android/app/release/baselineProfiles/` or `ios/ERICK/SharedKeyboard.xcframework/`; the second follows the `erick-platform-parity` skill.

## 5. Hand over

End the pull request description with the owner's list: the tag to create (`v<version>`, the form of the existing tags), the store uploads, and anything you could not check, such as a build on a real device.
