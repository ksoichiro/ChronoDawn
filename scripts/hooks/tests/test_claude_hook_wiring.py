import json
import os
import re
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

from scripts.hooks import claude_version_sync_hint as hint

HINT_SCRIPT = Path(hint.__file__)
REPO_ROOT = HINT_SCRIPT.parents[2]
INNER = "main/java/com/chronodawn/Example.java"
LOCK_KEY = "common/*/src/" + INNER


def hooks_for(event):
    config = json.loads((REPO_ROOT / ".claude" / "settings.json").read_text(encoding="utf-8"))
    return config["hooks"][event]


def commands_for(event, tool):
    """Commands of every command hook whose group matcher selects the tool, as Claude Code applies it."""
    commands = []
    for group in hooks_for(event):
        matcher = group.get("matcher", "")
        # An empty or "*" matcher selects every tool.
        if matcher not in ("", "*") and not re.fullmatch(matcher, tool):
            continue
        commands += [h["command"] for h in group["hooks"] if h.get("type") == "command"]
    return commands


def runs_script(command, name):
    """True when the command runs the script with python3, not merely mentions its path."""
    return f'python3 "$CLAUDE_PROJECT_DIR/scripts/hooks/{name}"' in command


class SettingsWiringTest(unittest.TestCase):
    """A hook script that settings.json never calls guards nothing."""

    def test_pr_gate_runs_for_bash(self):
        commands = commands_for("PreToolUse", "Bash")
        self.assertTrue(any(runs_script(c, "claude_pr_gate.py") for c in commands), commands)

    def test_version_sync_hint_runs_for_edit_and_write(self):
        for tool in ("Edit", "Write", "MultiEdit"):
            commands = commands_for("PostToolUse", tool)
            self.assertTrue(
                any(runs_script(c, "claude_version_sync_hint.py") for c in commands),
                (tool, commands),
            )

    def test_wired_scripts_exist(self):
        self.assertTrue((REPO_ROOT / "scripts/hooks/claude_pr_gate.py").is_file())
        self.assertTrue(HINT_SCRIPT.is_file())


class VersionSyncHintTest(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.root = Path(self.tmp.name)

    def tearDown(self):
        self.tmp.cleanup()

    def write(self, rel, text):
        path = self.root / rel
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(text, encoding="utf-8")
        return path

    def write_lock(self, line):
        self.write("gradle/version-sync.lock", "# header\n" + line + "\n")

    def run_hook(self, stdin):
        env = dict(os.environ, CLAUDE_PROJECT_DIR=str(self.root))
        return subprocess.run(
            [sys.executable, str(HINT_SCRIPT)],
            input=stdin, env=env, cwd=self.root, capture_output=True, text=True,
        )

    def edit(self, path):
        return self.run_hook(json.dumps({"tool_input": {"file_path": str(path)}}))

    def test_file_outside_version_modules_prints_nothing(self):
        self.write_lock(f"{LOCK_KEY} = 1.21.1,1.21.2")
        other = self.write("docs/readme.md", "x\n")
        result = self.edit(other)
        self.assertEqual((result.returncode, result.stdout), (0, ""))

    def test_invalid_json_prints_nothing(self):
        result = self.run_hook("not json")
        self.assertEqual((result.returncode, result.stdout), (0, ""))

    def test_missing_file_path_prints_nothing(self):
        result = self.run_hook(json.dumps({"tool_input": {}}))
        self.assertEqual((result.returncode, result.stdout), (0, ""))

    def test_edit_that_diverges_from_identical_copy_prints_hint(self):
        self.write_lock(f"{LOCK_KEY} = 1.21.1,1.21.2,1.21.4")
        edited = self.write(f"common/1.21.1/src/{INNER}", "new\n")
        self.write(f"common/1.21.2/src/{INNER}", "old\n")
        self.write(f"common/1.21.4/src/{INNER}", "new\n")
        result = self.edit(edited)
        self.assertEqual(result.returncode, 0)
        context = json.loads(result.stdout)["hookSpecificOutput"]["additionalContext"]
        self.assertIn("now differ: 1.21.2.", context)
        self.assertNotIn("now differ: 1.21.2, 1.21.4", context)

    def test_edit_in_ranged_root_prints_hint(self):
        self.write_lock(f"{LOCK_KEY} = 26.2,shared-26.3+")
        edited = self.write(f"common/shared-26.3+/src/{INNER}", "new\n")
        self.write(f"common/26.2/src/{INNER}", "old\n")
        result = self.edit(edited)
        self.assertEqual(result.returncode, 0)
        context = json.loads(result.stdout)["hookSpecificOutput"]["additionalContext"]
        self.assertIn("now differ: 26.2.", context)

    def test_edit_in_bounded_ranged_root_prints_hint(self):
        self.write_lock(f"{LOCK_KEY} = 1.21.5,shared-1.21.6-1.21.10")
        edited = self.write(f"common/shared-1.21.6-1.21.10/src/{INNER}", "new\n")
        self.write(f"common/1.21.5/src/{INNER}", "old\n")
        result = self.edit(edited)
        self.assertEqual(result.returncode, 0)
        context = json.loads(result.stdout)["hookSpecificOutput"]["additionalContext"]
        self.assertIn("now differ: 1.21.5.", context)

    def test_missing_sibling_copy_counts_as_differing(self):
        self.write_lock(f"{LOCK_KEY} = 1.21.1,1.21.2")
        edited = self.write(f"common/1.21.1/src/{INNER}", "new\n")
        result = self.edit(edited)
        context = json.loads(result.stdout)["hookSpecificOutput"]["additionalContext"]
        self.assertIn("now differ: 1.21.2.", context)

    def test_edit_that_keeps_copies_identical_prints_nothing(self):
        self.write_lock(f"{LOCK_KEY} = 1.21.1,1.21.2")
        edited = self.write(f"common/1.21.1/src/{INNER}", "same\n")
        self.write(f"common/1.21.2/src/{INNER}", "same\n")
        result = self.edit(edited)
        self.assertEqual((result.returncode, result.stdout), (0, ""))

    def test_version_alone_in_its_group_prints_nothing(self):
        self.write_lock(f"{LOCK_KEY} = 1.21.1 | 1.21.2")
        edited = self.write(f"common/1.21.1/src/{INNER}", "new\n")
        self.write(f"common/1.21.2/src/{INNER}", "old\n")
        result = self.edit(edited)
        self.assertEqual((result.returncode, result.stdout), (0, ""))

    def test_file_not_in_lock_prints_nothing(self):
        self.write_lock("common/*/src/main/java/Other.java = 1.21.1,1.21.2")
        edited = self.write(f"common/1.21.1/src/{INNER}", "new\n")
        self.write(f"common/1.21.2/src/{INNER}", "old\n")
        result = self.edit(edited)
        self.assertEqual((result.returncode, result.stdout), (0, ""))


if __name__ == "__main__":
    unittest.main()
