---
name: erick-pair-review
description: >-
  Review an ERICK branch before its pull request: two reviewers on two models (erick-reviewer-sonnet and erick-reviewer-opus) read the same requirement and the same diff, blind to each other and to this session.
  You rule on every finding, fix the real ones, and have the same reviewers re-check the fix.
  Use when a branch is implementation-complete, when asked to review a branch, and before /erick-pr-description. Returns the findings table for the pull request body.
---

# Pair review

Two reviewers read the same requirement and the same full diff, blind to each other and to this session.
You rule on every finding, fix, and have the same reviewers re-check the fix.
The output is the findings table that goes in the pull request body; it always exists.

This skill needs Claude Code, because it starts the two subagents in `.claude/agents/`.
In another tool, check your own diff against `REVIEW.md`, write `Reviewer = self` in the table, and say so in the pull request: the maintainer's review still follows.
When your plan has only one of the two models, run the reviewer you have and write `not run: <model> is not available` as a line under the table.

## Levels

- **pair**, the default: both reviewers.
- **single**, only for an easy fix as `/erick-start-work` defines it (no behaviour a user can see changes, no shared logic): `erick-reviewer-opus` alone, through the same steps, and every row's Reviewer is `opus-single`.

## Inputs

- **The scratch folder:** `.review/<branch>/`, where `<branch>` is the branch's name (`git branch --show-current`) with every `/` written as `-`.
  `.review/` is in `.gitignore`, and one folder per branch keeps an earlier task's files out of this review.
- **The requirement:** the ticket file (`docs/documentation/Jira/ERICK-<n>.md`), the summary `/erick-start-work` saved in the scratch folder as `requirement.md`, or both.
  With neither, write what was asked as a short text block, in the requester's words where possible, and pass that.
- **The base:** `origin/main`; run `git fetch origin` first, so it is current.
  In a fork the base is `upstream/main`, set up as step 1 of `CONTRIBUTING.md` shows: run `git fetch upstream` as well, and write `upstream/main` in place of `origin/main`.

## Steps

1. **Split first.**
   A dependency bump, a rebuilt `SharedKeyboard.xcframework` or a refactor that the change does not need goes into its own pull request before the review, not after.
2. **Save the diff where the reviewers can read it.**
   The reviewers have no shell, so they cannot run git themselves.
   ```
   mkdir -p .review/<branch>
   git diff --output=.review/<branch>/branch.diff origin/main...HEAD
   ```
   Commit your work first: the diff holds only what is committed.
3. **Start both reviewers in one message**, so they run at the same time: `erick-reviewer-sonnet` and `erick-reviewer-opus`.
   Give each the same prompt and nothing else: the path of the diff file, and the requirement (its path or its text).
   Do not add your view of the change, what worries you, or what you already fixed: the reviewers must be blind to the session.
4. **Merge the rows.**
   A finding both reviewers raised becomes one row with `Reviewer = both`; keep the higher severity.
   Drop a `none` row when the other reviewer found something, and number the rows from 1.
   Keep a reviewer's `Pre-existing:` prefix at the start of the finding.
5. **Rule on every row yourself.**
   Read the cited code and confirm or refute the finding before acting on it; a reviewer can be wrong.
   Fill the Disposition column:
   - `real`: a defect the branch brings, or a gap against the requirement;
   - `pre-existing`: a real defect in code the branch does not change;
   - `wrong`: no defect, because the reviewer misread the code or the requirement; when an unclear sentence in a comment or a doc caused the misreading, fix that sentence too;
   - `intended`: the behaviour the requirement or the maintainer chose.

   Every real finding, Minor included, is fixed in this branch, and so is a pre-existing one, unless it is too large or unrelated to sit here: then it gets its own pull request, and the row says `Fixed: in #<n>`.
   A real finding is one instance of its class: search the branch and the code it touches for the same mistake, starting with a search that finds the instance you know, fix every instance, and give the count (`Fixed: <how> (3 instances)`).
   Fill the Resolution column with one of:
   - `Fixed: <how>` once the fix is committed; a fix that changes behaviour also names the test that proves it, one you saw fail before the fix, and a fix with no behaviour change says so;
   - `Accepted: <why>` only for a `wrong` or `intended` row, saying why it is not a defect;
   - `Open: <why>` for anything not settled. Only the maintainer decides that a real defect stays.

   Read each reviewer's closing `Could not verify:` line too: run what it names yourself (the reviewers cannot run tests or builds), or say in the pull request what stayed unchecked and why.
6. **Fix**, tests first for a behaviour change, and run the checks with `/erick-run-tests`.
   Note the commit the fixes start from (`git rev-parse HEAD`) before the first fix commit.
7. **Re-check.**
   Save the fix diff: `git diff --output=.review/<branch>/fix.diff <commit before the fixes>..HEAD`.
   Send each reviewer its own rows, with your dispositions and resolutions, and the path of the fix diff: continue the same agent when your tool can message it, otherwise start the same agent type again.
   Ask for every row back with its last cell set to `resolved` or `not resolved: <why>`, and for new rows only for defects the fix diff itself brings.
   Rule on new rows as in step 5 and fix the real ones.
   Stop after two re-check passes, or sooner once a pass comes back clean.
   Commits made after the last pass get one final read by `erick-reviewer-opus` alone, on the diff of those commits; what is still open after that goes to the maintainer as `Open`.
   Your own reading never stands in for a reviewer.
8. **Return the table** with its header:

```
| # | Reviewer | Severity | Finding | Disposition | Resolution |
|---|---|---|---|---|---|
| 1 | sonnet | Important | <finding, file:line> | real | Fixed: <how>; test `<test file>::<test>` (failed without the fix) |
```

With no findings from either reviewer, the table is one row: `| - | both | none | - | - | - |`; at the single level, `| - | opus-single | none | - | - | - |`.
Never write a bare `|` inside a cell: it splits the cell when GitHub renders the table.
`/erick-pr-description` puts the table in the pull request body unchanged.
