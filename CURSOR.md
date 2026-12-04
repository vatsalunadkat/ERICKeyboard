# Using ERICK with Cursor

Cursor reads `AGENTS.md` at the repo root and the nested `AGENTS.md` files on its own, and it loads the project rule `.cursor/rules/erick-ai-first.mdc` on every request. That rule is a short pointer to `AGENTS.md`, which holds every shared rule for this repository.

When working in the documentation subtree, `docs/AGENTS.md` adds docs-specific rules. Treat `docs/v1/` as legacy website content unless the task explicitly mentions it.

Cursor does not read this file; it is a note for people. To change how Cursor behaves in ERICK, edit `AGENTS.md`.
