# Contributing to ERICK

Thank you for helping.
This page is the path a change takes from an idea to a merged pull request.
It is the same path for everyone, with or without an AI assistant, so every pull request arrives in the same shape and is checked the same way.

The rules themselves are not on this page.
They live in [`AGENTS.md`](AGENTS.md), which people and AI tools both read, and in the short review list in [`REVIEW.md`](REVIEW.md).

## Before you start

1. **Set up the platform you will touch:** [Android setup](android/README.md), [iOS setup](ios/README.md).
   The shared typing logic and its tests need only the Android setup.
2. **Find the ticket or the issue.**
   Planned work has a ticket file in [`docs/documentation/Jira/`](docs/documentation/Jira/) named `ERICK-<number>.md`.
   A bug or an idea without a ticket starts as a GitHub issue, so it can be discussed before code exists.
3. **Read [`AGENTS.md`](AGENTS.md).**
   Ten minutes there saves a round of review: it has the map of which file owns what, the rules that must not break, and the commands that check a change.
4. **Optional: the GitHub CLI** ([`gh`](https://cli.github.com/)), signed in with `gh auth login`.
   The skills use it to read issues and to open pull requests; everything it does can also be done on github.com.

## The path of a change

1. **Branch from the current `main`.**
   Without write access, fork the repository first and open the pull request from your fork against `main`.
   In a clone of your fork, add this repository as `upstream` once, and use `upstream/main` wherever this page or a skill says `origin/main`:
   ```
   git remote add upstream https://github.com/vatsalunadkat/ERICKeyboard.git
   git fetch upstream
   gh repo set-default vatsalunadkat/ERICKeyboard
   ```
   The last line is for the GitHub CLI: it makes `gh` read issues from, and open pull requests against, this repository.
   Name the branch `ERICK-<number>-<a-few-words>` with a ticket, or `<kind>/<a-few-words>` without one, for example `fix/controller-dead-zone`.
2. **Think it through for both platforms first.**
   ERICK is one keyboard on Android and iOS.
   A change a user can see is made on Android, in the iOS host app and in the iOS keyboard extension in the same pull request, and behaviour starts in the shared module (`android/shared/`), not in a platform file.
3. **Write the test first when shared behaviour changes.**
   Add it in `android/shared/src/commonTest/kotlin/` and watch it fail before you change the code.
4. **Make the smallest correct change**, in the file that owns the behaviour, in the style of the code around it.
   Leave unrelated code as it is.
5. **Run the checks.**
   From `android/`:
   ```
   ./gradlew :shared:testAndroidHostTest
   ./gradlew :app:testDebugUnitTest
   ./gradlew assembleDebug
   ```
   From the repo root:
   ```
   python3 scripts/check_ai_docs.py --check
   ```
   On Windows, write `python` or `py` in place of `python3`, and in PowerShell or cmd `.\gradlew.bat` in place of `./gradlew`; in Git Bash `./gradlew` works as written.
   CI runs these four commands on every pull request.
   For iOS, rebuild the shared framework and build the `ERICK` project in Xcode; "Validation Commands" in `AGENTS.md` has the commands. When a pull request changes a file on the `paths` list of `.github/workflows/ios.yml`, such as one in `ios/` or `android/shared/`, CI also runs the shared tests on the iOS simulator (`./gradlew :shared:iosSimulatorArm64Test`) and builds the iOS app with the framework in your branch. It does not rebuild the framework, so a framework that you forgot to rebuild fails the build only when the Swift code needs something that is missing from it, and otherwise passes.
6. **Update the docs your change makes wrong.**
   The table "Documentation And Diagram Update Matrix" in `AGENTS.md` says which file follows which kind of change.
7. **Review your own branch** against [`REVIEW.md`](REVIEW.md), then open the pull request.
   The template asks for what changed, the platform table, how you checked it, and the docs you updated.
8. **The maintainer reviews and merges** with a squash merge, and gives the commit on `main` the pull request's title: `[ERICK-<number>] What changed`.
   Title the pull request that way; its commits keep their own subjects.

## What every pull request needs

[`REVIEW.md`](REVIEW.md) is the list a review goes through, so go through it yourself first.
On top of it:

- The pull request does one thing. A refactor, a dependency bump or a rebuilt framework that the change does not need is its own pull request.
- The checks above are green, and what you could not run is named, not passed over.
- A change a user can see comes with screenshots or a recording from Android and iOS.
- Every section of the pull request template is filled in.

## Working with an AI assistant

The repository is set up so an assistant follows the same path.

| Tool | What it reads here |
|---|---|
| Claude Code | `CLAUDE.md` (which imports `AGENTS.md`), the skills in `.claude/skills/`, the agents in `.claude/agents/`, the edit guards in `.claude/settings.json` |
| GitHub Copilot | `AGENTS.md` or the generated `.github/copilot-instructions.md`, depending on the surface, the skills in `.claude/skills/`, and `REVIEW.md` in code review on GitHub.com |
| Cursor and Codex | `AGENTS.md` and the nested `AGENTS.md` files |

Start Claude Code in the repository's root folder: the edit guards in `.claude/settings.json` load only from the folder it is started in.

In Claude Code, the path above is three commands:

| Command | What it does |
|---|---|
| `/erick-start-work ERICK-123` | Reads the ticket and the code, thinks the change through for both platforms, asks what the code cannot answer, shows a one-page summary to approve, then builds |
| `/erick-pair-review` | Two reviewers on two models read the branch blind; every real finding is fixed and re-checked; the result is a findings table |
| `/erick-pr-description` | Writes the title and the body from the template, opens the pull request and watches its checks |

Helpers along the way: `/erick-run-tests` (the checks, the way CI runs them), `/erick-platform-parity` (a setting or a feature on both platforms), `/erick-website-page` (a new page on the website), `/erick-release` (the version bump).
The agents are `erick-implementer`, for large mechanical parts that are fully spelled out, and the two reviewers, which can only read.

Every skill and agent name starts with `erick-`, so none of them is hidden by, or hides, a skill or an agent of the same name in your own Claude Code setup.

You answer for what you submit.
Read the whole diff yourself before you open the pull request, and never paste in a result you did not see.

## Changing the rules or the AI setup

- Shared rules change in `AGENTS.md` only. Then run `python3 scripts/check_ai_docs.py --write`, which regenerates the copies; CI fails while a copy differs.
- A skill or an agent changes in `.claude/`. Keep each one about ERICK: a general coding habit belongs to the tool, not to this repository.
- The two reviewers are one text: change `.claude/agents/erick-reviewer-sonnet.md`, then run the same script with `--write`, which regenerates `erick-reviewer-opus.md`.
- Add a dated follow-up section to `docs/documentation/Jira/ERICK-141.md`, the ticket that records the AI setup.

## Questions

Ask on the ticket or the issue before you build, not in the pull request after.
A short question early is always welcome.
