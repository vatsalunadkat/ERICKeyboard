#!/usr/bin/env python3
"""Keep the files that are copies of another file equal to their source.

Copilot Chat on GitHub.com and in JetBrains IDEs (Android Studio), Xcode, Visual Studio and Eclipse reads
`.github/copilot-instructions.md` and not `AGENTS.md`, so the sections those surfaces need are copied there word for word. `docs/documentation/APP_CONTEXT.md`
mirrors the repo-root `APP_CONTEXT.md` for the docs site. `.claude/agents/erick-reviewer-opus.md` is the Sonnet reviewer's
text on another model, so the two reviewers of a pair review cannot drift apart.

    python3 scripts/check_ai_docs.py --write   regenerate every copy from its source
    python3 scripts/check_ai_docs.py --check   exit 1 and name each copy that differs (what CI runs)

On Windows, write `python` or `py` in place of `python3`.
"""
from __future__ import annotations

import argparse
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
AGENTS = "AGENTS.md"
COPILOT = ".github/copilot-instructions.md"
MIRRORS = (("APP_CONTEXT.md", "docs/documentation/APP_CONTEXT.md"),)
# The reviewer agent names its model only in its name, description, `model:` line and example rows.
REVIEWER = ".claude/agents/erick-reviewer-sonnet.md"
REVIEWER_COPY = ".claude/agents/erick-reviewer-opus.md"

# The `## ` sections of AGENTS.md that the Copilot file carries, in this order.
SECTIONS = (
    "Minimal Workflow",
    "Working Posture",
    "Project In Brief",
    "Authoritative Code Paths",
    "Critical Invariants",
    "High-Risk Or High-Value Edit Surfaces",
    "Feature Map",
    "Documentation And Diagram Update Matrix",
    "Generated Or Derived Artifacts",
    "Validation Commands",
)

HEADER = """# ERICK Keyboard - Copilot Instructions

<!-- Generated from AGENTS.md by scripts/check_ai_docs.py. Do not edit by hand:
     change AGENTS.md, then run `python3 scripts/check_ai_docs.py --write`
     (on Windows, `python` or `py` in place of `python3`). -->

- Read `AGENTS.md` at the repo root first when your Copilot surface can open files. The sections below are copied from it word for word, for the surfaces that read only this file.
- When you edit under `android/`, `ios/`, `docs/` or `docs/documentation/Research/`, also read that folder's `AGENTS.md`.
- When the task names an `ERICK-###` ticket, read its file in `docs/documentation/Jira/`.
"""


def sections(text: str) -> dict[str, str]:
    """Each `## ` heading of `text` mapped to its block: the heading line down to the line before the next one."""
    found: dict[str, list[str]] = {}
    current: list[str] | None = None
    fenced = False
    for line in text.splitlines():
        if line.startswith("```"):
            fenced = not fenced
        if line.startswith("## ") and not fenced:
            name = line[3:].strip()
            if name in found:
                raise ValueError(f"{AGENTS} has the section twice: {name}")
            current = found[name] = []
        if current is not None:
            current.append(line)
    return {name: "\n".join(lines).rstrip() + "\n" for name, lines in found.items()}


def render(agents_text: str) -> str:
    """The Copilot file for `agents_text`; raises ValueError naming any section AGENTS.md no longer has."""
    blocks = sections(agents_text)
    missing = [name for name in SECTIONS if name not in blocks]
    if missing:
        raise ValueError(f"{AGENTS} has no section: {', '.join(missing)}")
    return HEADER + "\n" + "\n".join(blocks[name] for name in SECTIONS)


def expected(root: Path) -> dict[str, str]:
    """Every copy's path mapped to the text it must hold."""
    out = {COPILOT: render((root / AGENTS).read_text(encoding="utf-8"))}
    for source, mirror in MIRRORS:
        out[mirror] = (root / source).read_text(encoding="utf-8")
    reviewer = (root / REVIEWER).read_text(encoding="utf-8")
    out[REVIEWER_COPY] = reviewer.replace("sonnet", "opus").replace("Sonnet", "Opus")
    return out


def stale(root: Path, wanted: dict[str, str]) -> list[str]:
    """The copies under `root` that are missing or differ from the text in `wanted`."""
    out = []
    for path, text in wanted.items():
        target = root / path
        if not target.is_file() or target.read_text(encoding="utf-8") != text:
            out.append(path)
    return out


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description="Keep the generated copies (Copilot file, APP_CONTEXT mirror, Opus reviewer) equal to their source.")
    mode = parser.add_mutually_exclusive_group(required=True)
    mode.add_argument("--check", action="store_true", help="fail when a copy differs from its source")
    mode.add_argument("--write", action="store_true", help="regenerate the copies")
    parser.add_argument("--root", type=Path, default=ROOT, help=argparse.SUPPRESS)
    args = parser.parse_args(argv)
    try:
        wanted = expected(args.root)
        differing = stale(args.root, wanted)
        if args.write:
            for path in differing:
                (args.root / path).write_text(wanted[path], encoding="utf-8")
                print(f"wrote {path}")
            return 0
    except (OSError, ValueError) as error:
        print(f"check_ai_docs: {error}", file=sys.stderr)
        return 2
    for path in differing:
        print(f"{path} differs from its source: run scripts/check_ai_docs.py with --write", file=sys.stderr)
    return 1 if differing else 0


if __name__ == "__main__":
    sys.exit(main())
