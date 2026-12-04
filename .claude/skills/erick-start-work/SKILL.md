---
name: erick-start-work
description: >-
  Use at the start of every piece of ERICK work, when someone gives a ticket (ERICK-123), pastes an issue, or describes a change and wants it built.
  Reads the ticket and the code it touches, thinks the change through for both platforms, asks only what the code cannot answer, and shows a one-page summary to approve before a branch or any code exists. Then it builds, reviews and opens the pull request.
argument-hint: "[ERICK-123 or a description of the change]"
---

# Start work

Every piece of work starts the same way, whoever picks it up, so every pull request arrives in the same shape.
You raise what a maintainer would otherwise have to ask for, and settle it before anything is written.

**Nothing is written before the summary is approved or skipped**: no branch and no code; an easy fix, which has no summary, creates its branch in step 3.
You wait for the person at the easy-fix offer (step 3), at each question (step 5) and at the summary (step 6).
After the summary's approval, run through without stopping: the build, the tests, the docs and the review, until `/erick-pr-description` has opened the pull request.

## 1. Read the task

- A ticket key: read `docs/documentation/Jira/ERICK-<n>.md`. When that file does not exist, say so and ask for the ticket's text; never make up what a ticket says.
- A GitHub issue: `gh issue view <n>`; without the GitHub CLI, ask for the issue's text.
- Neither: the work as described in chat.

Say the task back in two or three sentences, with what done looks like as you read it.

## 2. Read the code and the open work

Answer from the repository before asking anyone.

- **The owning code.** `AGENTS.md` has the read-first checklist, the per-file map ("Authoritative Code Paths") and the feature map; read the row for this area, then the files it names and their nearest tests.
- **The nested rules** of each folder the change will touch: `android/AGENTS.md`, `ios/AGENTS.md`, `docs/AGENTS.md`, `docs/documentation/Research/AGENTS.md`.
- **Every open pull request and the files it changes:** `gh pr list --state open --json number,title,headRefName,files`. Name each one that changes the same files. Without the GitHub CLI, say in the summary that the open pull requests were not checked.
- **When the ticket and the code disagree,** the code and its tests are the truth: say what differs, and plan to correct the ticket.

## 3. Pick the size

An **easy fix** changes no behaviour a user can see and no shared logic: a typo, a doc or website text correction, a dependency bump, a comment.
When the work fits, ask one line that names the branch: "Easy fix. Skip the summary and go straight to a pull request from `<branch>`?"
On yes: create the branch as in step 7, make the change, run `/erick-run-tests`, run `/erick-pair-review` at its single level (one reviewer), and go to `/erick-pr-description`.
On no, or when unsure, go on.

## 4. Think it through

Six topics, each answered from the code first.
A topic with nothing to ask is not raised with the person; it still gets its one line in the summary.

- **Both platforms.** What changes in the shared module (`android/shared/src/commonMain/kotlin/`), on Android, in the iOS host app and in the iOS keyboard extension. Behaviour starts in the shared module unless it is purely platform UI. A change that reaches one platform only needs a reason the summary states. `/erick-platform-parity` has the steps for a setting or a feature.
- **Both dial modes.** Whether the change touches the 8-section or the 6-section mode, and how the other one stays as it is. The fixed 6-section mapping and the rule about custom layouts are under "Critical Invariants" in `AGENTS.md`.
- **Stored settings.** A new or changed setting has one key string and one default, the same on Android and iOS. Say what happens to the value a person already has on their device.
- **Privacy.** A keyboard sees everything typed. The README promises that ERICK needs no internet permission and keeps every keystroke on the device: name any new permission, any new place typed text is kept, and anything written to a log.
- **Languages and small screens.** New text a user sees needs every app language. A layout change needs to fit the keyboard's height on the smallest phone, with left-handed mode and each color palette.
- **Docs.** Which rows of the "Documentation And Diagram Update Matrix" in `AGENTS.md` this change triggers.

## 5. Ask only what the code cannot answer

One short question at a time, in plain words, each with your recommendation and why.
Never ask what the code, the tickets or the open pull requests answer; say what you checked when a fact shapes a question.
"skip" takes your recommendation for every open question, and the summary marks each as assumed.

## 6. The one-page summary

Show it in chat:

- **The title** and **the branch**: `ERICK-<n>-<a-few-words>` with a ticket (`ERICK-139-six-dial-mode`), `<kind>/<a-few-words>` without one (`fix/controller-dead-zone`).
- **What and why:** two or three sentences, no file names or code.
- **Platforms:** one line each for shared, Android, iOS host app and iOS keyboard extension: what changes, or "no change" and why.
- **What we decided:** the table `| # | Decision | Why |`, one plain line per decision.
- **Acceptance criteria:** `- [ ]` lines, each checkable by someone who did not write the code.
- **Tests:** the shared tests to add or change, and what will be checked by hand on a device or simulator, since the apps have no UI tests.
- **Thought through:** one line per topic of step 4.

Then ask: `Approve, edit, or skip?`
Approve: go on. Edit: change it and show it again. Skip: go on with the summary as drafted, and the pull request says it was not approved.

## 7. The branch

```
git fetch origin
git status --short
```

The status must be empty; ask before touching anyone's changes.
When you are already on a branch made for this work, stay on it.
Otherwise:

```
git switch -c <branch> origin/main
```

In a fork the base is `upstream/main`, set up as step 1 of `CONTRIBUTING.md` shows: run `git fetch upstream` as well, and write `upstream/main` in place of `origin/main`.
Save the approved summary as `.review/<branch>/requirement.md`, where `<branch>` is the branch's name (`git branch --show-current`) with every `/` written as `-`: `.review/` is in `.gitignore`, the reviewers read the file as the requirement, and `/erick-pr-description` builds the pull request from it.

## 8. Build

1. **Tests first for shared behaviour.** Add or change the test in `android/shared/src/commonTest/kotlin/`, and see it fail for the expected reason before the code changes.
2. **Make the change**, the smallest correct one, in the owning file. Hand a part to the `erick-implementer` agent only when it is large and mechanical and you can spell it out in full: the files, the signatures, the code for every choice, the tests and their expected result. Re-run one command its status block cites before accepting its work.
3. **Run the checks** with `/erick-run-tests`. What cannot be run on this machine (no Xcode, no device) is named in the pull request, never passed over.
4. **Update the docs** the matrix triggers, and the ticket: its status, and anything in it the work proved wrong.
5. **Commit** in small validated steps, subject `scope: outcome`, with a body that says why and how it was checked.
6. **Review** with `/erick-pair-review`, then open the pull request with `/erick-pr-description`.

A decision that changes during the build is written into `.review/<branch>/requirement.md` in the same step, so the reviewers and the pull request see the current one.
