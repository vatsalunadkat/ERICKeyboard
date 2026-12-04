---
name: erick-pr-description
description: >-
  Use when an ERICK branch is ready to become a pull request, and when an open pull request's description needs updating after new commits.
  Writes the title and the body from `.github/PULL_REQUEST_TEMPLATE.md` (what changed in plain words, the platform table, the proof, the docs, the review findings), opens the pull request and watches its checks. It never merges.
argument-hint: "[pull request number, when updating one]"
---

# PR description

An ERICK pull request has two readers.
The maintainer wants to see in a minute what changed, on which platforms, and how it was checked.
Whoever comes back later wants to know why something is the way it is.
The body answers both, and it never asks the reader to decide something the author could have settled.

## The steps

1. **Look at the change set**, not at your memory of it:
   ```
   git fetch origin
   git log --oneline origin/main..HEAD
   git diff --stat origin/main...HEAD
   ```
   In a fork the base is `upstream/main`, set up as step 1 of `CONTRIBUTING.md` shows: run `git fetch upstream` as well, and write `upstream/main` in place of `origin/main`.
2. **Settle the open points.**
   A question for the maintainer is asked before the pull request opens, in chat or on the ticket.
   What stays open goes under "Notes for the maintainer" as a statement: what you did, and what you would do differently if they prefer it.
3. **Run the checks** with `/erick-run-tests`, on the commit you will push.
   Copy each runner's own summary line; never write "tests pass" from memory.
4. **Review** with `/erick-pair-review` when it has not run on this commit yet.
5. **Screenshots or a recording** for every change a user can see: the same screen on Android and on iOS, in the state that changed.
   Name the device or simulator and its screen size.
   What could not be checked on a device is said plainly, with the reason.
6. **Draft the title and the body** (below), then push and open the pull request:
   ```
   git push -u origin HEAD
   gh pr create --base main --title "<title>" --body-file <the draft>
   ```
   Without the GitHub CLI: push, hand the person the draft as a file, and ask them to open the pull request on github.com against `main` with that title and text. Say that the checks are theirs to watch.
7. **Watch the checks**: `gh pr checks <n> --watch`.
   A red check is yours to fix, also when your change did not cause it.
8. **Stop there.**
   The maintainer merges with a squash merge and gives the commit on `main` the pull request's title.

## The title

- With a ticket: `[ERICK-<n>] <what changed>`, the form every merge on `main` has. Several tickets: `[ERICK-<n>][ERICK-<m>] ...`.
- Without one: `<scope>: <what changed>`, for example `research: bump vite to fix two Dependabot alerts`.
- It says what changed, not what you did: "Add a dead-zone setting for controllers", not "Work on controller settings".

## The body

Fill every section of `.github/PULL_REQUEST_TEMPLATE.md`, and delete its comment lines.

- **What this does:** two to five sentences or bullets in plain words, no file names. Link the ticket file (`docs/documentation/Jira/ERICK-<n>.md`) and close an issue with `Closes #<n>` when there is one.
- **Platforms:** the four-row table. Each row says what changed, or `no change` and why. A user-visible change with a `no change` row for one platform needs the blocker written out.
- **How it was checked:** each command with its summary line, then what was checked by hand and on which device. For a setting: its key string and default on both platforms.
- **Docs:** each file updated because of the "Documentation And Diagram Update Matrix" in `AGENTS.md`, or `none needed` and why.
- **Review findings:** the table `/erick-pair-review` returned, unchanged. When no review ran, say why in one line.
- **Notes for the maintainer:** decisions made on the way that the ticket did not settle, each with its reason; what was assumed; what was left for a follow-up. `None.` when there are none.

From `.review/<branch>/requirement.md` (where `<branch>` is the branch's name (`git branch --show-current`) with every `/` written as `-`), when `/erick-start-work` saved one, take the decisions and the acceptance criteria: every criterion is either shown as met under "How it was checked" or named as not met.

## Later updates

1. Start from the live body, never from the local draft: `gh pr view <n> --json body --jq .body`.
2. Change what the new commits made untrue: the platform table, the proof lines, the findings table after a re-check.
3. Write it: `gh pr edit <n> --body-file <the draft>`.
4. Say in one line what changed.
