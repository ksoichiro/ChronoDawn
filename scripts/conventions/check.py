#!/usr/bin/env python3
"""Checks the AGENTS.md rules for GitHub Actions workflows and Groovy build files.

Run by the Gradle task validateRepoConventions (part of validateAll) and by the
Merge tier workflow, so a pull request that changes only .github/ is checked
too. Only the standard library is used, because a CI step runs this before any
dependency is installed.
"""

import argparse
import os
import re
import sys
from pathlib import Path

USES_RE = re.compile(r"^(\s*)(-\s+)?uses:\s*(\S+)(.*)$")
PINNED_RE = re.compile(r"^[^@\s]+@[0-9a-f]{40}$")
VERSION_COMMENT_RE = re.compile(r"^\s*#\s*\S")
RUNS_ON_RE = re.compile(r"^\s*(?:-\s+)?runs-on:\s*(\S.*?)\s*(?:#.*)?$")
# A fixed image has a version number. Floating labels end in -latest, and an
# expression or a custom label cannot be checked from the text.
FIXED_IMAGE_RE = re.compile(r"^(ubuntu|macos|windows)-\d+(\.\d+)?(-arm|-intel|-xlarge)?$")
# Groovy DSL: `url 'https://...'` is the deprecated method-call form. Gradle 9
# warns and Gradle 10 removes it, so the property assignment is required.
GROOVY_URL_RE = re.compile(r"(?<![\w.])url\s+['\"]")

# Artifacts must not carry Mojang's property (client/server JARs, mappings) or
# a player's world data. The patterns match the `path:` of upload-artifact.
ARTIFACT_PATTERNS = [
    (re.compile(r"\.jar\b", re.I), "a JAR file"),
    (re.compile(r"mappings?", re.I), "Minecraft mappings"),
    (re.compile(r"(^|[/\s'\"])run(/|\s|$|['\"])"), "the run/ directory (game files and worlds)"),
    (re.compile(r"world", re.I), "world data"),
    (re.compile(r"saves", re.I), "world data (saves)"),
    (re.compile(r"\.minecraft|\.mca\b", re.I), "Minecraft game or region files"),
]

SKIP_DIRS = {".git", ".gradle", "build", "node_modules", "run", ".worktrees", ".venv"}


def _indent(line):
    return len(line) - len(line.lstrip(" "))


def check_workflow(rel, text):
    errors = []
    lines = text.splitlines()
    for i, line in enumerate(lines):
        stripped = line.strip()
        if stripped.startswith("#"):
            continue
        m = USES_RE.match(line)
        if m:
            target, rest = m.group(3).strip("'\""), m.group(4)
            if not target.startswith("./"):
                if not PINNED_RE.match(target):
                    errors.append(
                        f"{rel}:{i + 1}: `uses: {target}` is not pinned to a full commit SHA. "
                        "Run `pinact run -u` to pin it with the version as a trailing comment")
                elif not VERSION_COMMENT_RE.match(rest):
                    errors.append(
                        f"{rel}:{i + 1}: `uses: {target}` has no trailing version comment. "
                        "Add `# vX.Y.Z` after the SHA (`pinact run -u` does it)")
                if "upload-artifact" in target.split("@")[0]:
                    errors.extend(_check_artifact(rel, lines, i, _indent(line) - (2 if m.group(2) else 0)))
        r = RUNS_ON_RE.match(line)
        if r and not FIXED_IMAGE_RE.match(r.group(1).strip("'\"")):
            errors.append(
                f"{rel}:{i + 1}: `runs-on: {r.group(1)}` is not a fixed image. "
                "Use `ubuntu-24.04`, never a `-latest` label")
    return errors


def _check_artifact(rel, lines, uses_index, step_indent):
    """Checks the `path:` of one upload-artifact step (the step ends at the next list item)."""
    errors = []
    end = len(lines)
    for j in range(uses_index + 1, len(lines)):
        if lines[j].strip() and _indent(lines[j]) <= step_indent and lines[j].lstrip().startswith("-"):
            end = j
            break
        if lines[j].strip() and _indent(lines[j]) < step_indent:
            end = j
            break
    for j in range(uses_index, end):
        pm = re.match(r"^(\s*)path:\s*(.*)$", lines[j])
        if not pm:
            continue
        value = [pm.group(2)]
        for k in range(j + 1, end):
            if lines[k].strip() and _indent(lines[k]) <= len(pm.group(1)):
                break
            value.append(lines[k])
        joined = "\n".join(value)
        for pattern, what in ARTIFACT_PATTERNS:
            if pattern.search(joined):
                errors.append(
                    f"{rel}:{j + 1}: upload-artifact `path` matches {what}. "
                    "Never save Minecraft JARs, mappings or world data as CI artifacts")
    return errors


def check_gradle(rel, text):
    errors = []
    for i, line in enumerate(text.splitlines()):
        if line.strip().startswith("//"):
            continue
        if GROOVY_URL_RE.search(line):
            errors.append(
                f"{rel}:{i + 1}: use `url = '...'` instead of `url '...'` "
                "(Gradle 9 deprecates the method-call form and Gradle 10 removes it)")
    return errors


def check_repo(root):
    root = Path(root)
    errors = []
    workflows = root / ".github" / "workflows"
    if workflows.is_dir():
        for f in sorted(list(workflows.glob("*.yml")) + list(workflows.glob("*.yaml"))):
            errors.extend(check_workflow(f.relative_to(root).as_posix(), f.read_text(encoding="utf-8")))
    for dirpath, dirnames, filenames in os.walk(root):
        rel_dir = Path(dirpath).relative_to(root).as_posix()
        # gradle/shared is a separate repository, so its files cannot be fixed here.
        dirnames[:] = [d for d in dirnames if d not in SKIP_DIRS and f"{rel_dir}/{d}".lstrip("./") != "gradle/shared"]
        for name in filenames:
            if name.endswith(".gradle"):
                f = Path(dirpath) / name
                errors.extend(check_gradle(f.relative_to(root).as_posix(), f.read_text(encoding="utf-8")))
    return errors


def main(argv=None):
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--repo", default=".", help="repository root")
    args = parser.parse_args(argv)
    errors = check_repo(args.repo)
    for e in errors:
        print(f"ERROR: {e}", file=sys.stderr)
    if errors:
        print(f"Repository convention check failed with {len(errors)} error(s)", file=sys.stderr)
        return 1
    print("Repository convention check passed")
    return 0


if __name__ == "__main__":
    sys.exit(main())
