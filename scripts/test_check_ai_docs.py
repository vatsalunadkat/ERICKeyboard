"""Tests for check_ai_docs.py: `python3 -m unittest discover -s scripts -p 'test_*.py'`."""
import contextlib
import io
import tempfile
import unittest
from pathlib import Path

import check_ai_docs as docs

AGENTS = (
    "# Guide\n\nIntro.\n\n"
    + "".join(f"## {name}\n\n- rule of {name}\n\n" for name in docs.SECTIONS)
    + "## Not Copied\n\n- stays out\n"
)
REVIEWER = (
    "---\nname: erick-reviewer-sonnet\ndescription: Read-only reviewer (Sonnet, high effort)\nmodel: sonnet\n---\n\n"
    "You review.\n\n| 1 | sonnet | Important | <finding> | | |\n"
)


class CheckAiDocs(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.root = Path(self.tmp.name)
        (self.root / ".github").mkdir()
        (self.root / "docs" / "documentation").mkdir(parents=True)
        (self.root / "AGENTS.md").write_text(AGENTS, encoding="utf-8")
        (self.root / "APP_CONTEXT.md").write_text("# Context\n", encoding="utf-8")
        (self.root / ".claude" / "agents").mkdir(parents=True)
        (self.root / docs.REVIEWER).write_text(REVIEWER, encoding="utf-8")

    def tearDown(self):
        self.tmp.cleanup()

    def run_main(self, flag):
        with contextlib.redirect_stdout(io.StringIO()), contextlib.redirect_stderr(io.StringIO()):
            return docs.main([flag, "--root", str(self.root)])

    def test_write_then_check_passes(self):
        self.assertEqual(self.run_main("--check"), 1)  # nothing generated yet
        self.assertEqual(self.run_main("--write"), 0)
        self.assertEqual(self.run_main("--check"), 0)
        copilot = (self.root / docs.COPILOT).read_text(encoding="utf-8")
        for name in docs.SECTIONS:
            self.assertIn(f"## {name}\n\n- rule of {name}\n", copilot)
        self.assertNotIn("Not Copied", copilot)
        mirror = (self.root / "docs" / "documentation" / "APP_CONTEXT.md").read_text(encoding="utf-8")
        self.assertEqual(mirror, "# Context\n")

    def test_a_changed_rule_fails_the_check(self):
        self.run_main("--write")
        agents = self.root / "AGENTS.md"
        changed = agents.read_text(encoding="utf-8").replace("rule of Critical Invariants", "a new rule")
        agents.write_text(changed, encoding="utf-8")
        self.assertEqual(self.run_main("--check"), 1)

    def test_a_hand_edited_copy_fails_the_check(self):
        self.run_main("--write")
        with (self.root / docs.COPILOT).open("a", encoding="utf-8") as fh:
            fh.write("- an extra rule\n")
        self.assertEqual(self.run_main("--check"), 1)

    def test_a_stale_mirror_fails_the_check(self):
        self.run_main("--write")
        (self.root / "APP_CONTEXT.md").write_text("# Context\n\nNew section.\n", encoding="utf-8")
        self.assertEqual(self.run_main("--check"), 1)

    def test_a_missing_section_is_an_error(self):
        (self.root / "AGENTS.md").write_text("# Guide\n\n## Minimal Workflow\n\n- one\n", encoding="utf-8")
        self.assertEqual(self.run_main("--check"), 2)
        self.assertEqual(self.run_main("--write"), 2)

    def test_a_section_named_twice_is_an_error(self):
        with (self.root / "AGENTS.md").open("a", encoding="utf-8") as fh:
            fh.write("\n## Critical Invariants\n\n- a second copy\n")
        self.assertEqual(self.run_main("--check"), 2)

    def test_a_heading_inside_a_code_fence_stays_in_its_section(self):
        agents = self.root / "AGENTS.md"
        fenced = "- rule of Critical Invariants\n\n```\n## Not Copied\n```\n\n- after the fence\n"
        changed = agents.read_text(encoding="utf-8").replace("- rule of Critical Invariants\n", fenced, 1)
        agents.write_text(changed, encoding="utf-8")
        self.assertEqual(self.run_main("--write"), 0)
        copilot = (self.root / docs.COPILOT).read_text(encoding="utf-8")
        self.assertIn(fenced, copilot)
        self.assertNotIn("- stays out", copilot)

    def test_the_opus_reviewer_is_the_sonnet_reviewer_on_another_model(self):
        self.assertEqual(self.run_main("--write"), 0)
        opus = (self.root / docs.REVIEWER_COPY).read_text(encoding="utf-8")
        self.assertEqual(opus, REVIEWER.replace("sonnet", "opus").replace("Sonnet", "Opus"))
        self.assertIn("name: erick-reviewer-opus\n", opus)
        self.assertIn("model: opus\n", opus)
        self.assertNotIn("sonnet", opus.lower())

    def test_a_changed_reviewer_fails_the_check_until_the_copy_is_written(self):
        self.run_main("--write")
        with (self.root / docs.REVIEWER).open("a", encoding="utf-8") as fh:
            fh.write("One more rule.\n")
        self.assertEqual(self.run_main("--check"), 1)
        self.assertEqual(self.run_main("--write"), 0)
        self.assertEqual(self.run_main("--check"), 0)
        self.assertIn("One more rule.\n", (self.root / docs.REVIEWER_COPY).read_text(encoding="utf-8"))

    def test_a_missing_reviewer_is_an_error(self):
        (self.root / docs.REVIEWER).unlink()
        self.assertEqual(self.run_main("--check"), 2)


if __name__ == "__main__":
    unittest.main()
