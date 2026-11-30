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

# `uses:` can also appear in flow style (`- { uses: x@v1 }`), so it is searched
# anywhere on the line, not only at the start.
USES_RE = re.compile(r"(?:^|[\s{,])uses:\s*['\"]?([^\s'\",}]+)['\"]?(.*)$")
PINNED_RE = re.compile(r"^[^@\s]+@[0-9a-f]{40}$")
VERSION_COMMENT_RE = re.compile(r"^[\s}]*#\s*\S")
RUNS_ON_RE = re.compile(r"(?:^|[\s{,])runs-on:\s*(.*?)\s*$")
# A floating label anywhere (matrix lists, flow style) is caught by the label itself.
LATEST_RE = re.compile(r"\b(?:ubuntu|macos|windows)-latest\b")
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

    def add(msg):
        if msg not in errors:
            errors.append(msg)

    lines = text.splitlines()
    for i, line in enumerate(lines):
        if line.strip().startswith("#"):
            continue
        code = line.split(" #", 1)[0]
        m = USES_RE.search(line)
        if m:
            target, rest = m.group(1), m.group(2)
            if not target.startswith("./"):
                if not PINNED_RE.match(target):
                    add(f"{rel}:{i + 1}: `uses: {target}` is not pinned to a full commit SHA. "
                        "Run `pinact run -u` to pin it with the version as a trailing comment")
                elif not VERSION_COMMENT_RE.match(rest):
                    add(f"{rel}:{i + 1}: `uses: {target}` has no trailing version comment. "
                        "Add `# vX.Y.Z` after the SHA (`pinact run -u` does it)")
                if "upload-artifact" in target.split("@")[0]:
                    # The step starts at its `-`, or at the key when `uses` is not first.
                    indent = line.index("-") if re.match(r"\s*-\s", line) else _indent(line)
                    for e in _check_artifact(rel, lines, i, indent):
                        add(e)
        r = RUNS_ON_RE.search(code)
        if r:
            labels = _runs_on_labels(lines, i, r.group(1))
            for label in labels:
                if not FIXED_IMAGE_RE.match(label):
                    add(f"{rel}:{i + 1}: `runs-on` value `{label}` is not a fixed image. "
                        "Use a versioned image such as `ubuntu-24.04`, not a `-latest` label or an expression")
        for lm in ([] if r and not r.group(1).startswith('[') and r.group(1) else LATEST_RE.finditer(code)):
            add(f"{rel}:{i + 1}: `{lm.group(0)}` is a floating runner label. Use `ubuntu-24.04`")
    return errors


def _runs_on_labels(lines, i, value):
    """Returns the runner labels of a `runs-on` key: inline, flow list, block list or block scalar."""
    value = value.strip().strip("'\"")
    if value.startswith("["):
        return [v.strip().strip("'\"") for v in value.strip("[]").split(",") if v.strip()]
    if value and not re.match(r"^[>|][+-]?$", value):
        return [value]
    labels = []
    base = _indent(lines[i])
    for k in range(i + 1, len(lines)):
        nxt = lines[k]
        if not nxt.strip() or nxt.strip().startswith("#"):
            continue
        if _indent(nxt) <= base:
            break
        labels.append(nxt.strip().lstrip("-").strip().split(" #", 1)[0].strip().strip("'\""))
    return [label for label in labels if label]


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
        # `path:` may sit in a flow mapping (`with: {path: x}`), so search the line.
        pm = re.search(r"(?:^|[\s{,])path:\s*(.*)$", lines[j])
        if not pm:
            continue
        value = [pm.group(1)]
        key_indent = _indent(lines[j])
        for k in range(j + 1, end):
            if lines[k].strip() and _indent(lines[k]) <= key_indent:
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
