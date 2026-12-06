#!/usr/bin/env python3
"""Claude Code PreToolUse hook for Bash: the gate before `git push` and `gh pr create`.

AGENTS.md asks for a test or a scenario with every visible or behavioral
change, and for the independent verification of docs/merge_policy.md before a
pull request. Written instructions alone were skipped, so this hook checks the
branch mechanically and denies the command with the reason when:

1. Files that change something visible or a behavior are in the diff, but no
   unit test, GameTest or scenario is, and no commit carries a
   `Test-Exemption:` trailer.
2. The independent verification has not run on the current diff: the
   build/verification/diff.patch it reviewed differs from the branch diff, or
   the reviewer's report (build/verification/review.md) is missing or older.
3. `gh pr create` gets a body without a `## Verification` section and a
   `Merge tier:` line.

The reviewer itself is a subagent that only the main agent can start (Agent
tool), so the hook cannot launch it. Denying the command with an instruction
to run the independent-verification skill is how the review gets started.

A command that sets CHRONODAWN_PR_GATE_SKIP="<reason>" passes untouched. The
reason stays in the transcript for the owner to read.

The procedure for agents is in .claude/skills/pr-gate/SKILL.md. Internal
errors fail open (exit 0 without a decision), so a broken gate never blocks
work, it only stops guarding. A command that mentions git or gh but that the
gate cannot parse (an unclosed quote) fails closed: it is denied with a pointer
to CHRONODAWN_PR_GATE_SKIP. A `<<` whose delimiter line never follows is not
a heredoc, so the text after it is still checked.
"""
import json
import os
import re
import shlex
import subprocess
import sys
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[2]
if str(REPO_ROOT) not in sys.path:
    sys.path.insert(0, str(REPO_ROOT))

from scripts.merge_tier.classify import check_verification as check_ci_verification, declared_tiers, glob_to_regex  # noqa: E402

SKIP_VAR = "CHRONODAWN_PR_GATE_SKIP"
EXEMPTION_TRAILER = "Test-Exemption"
MIN_REASON_LENGTH = 20
VERIFICATION_DIR = Path("build") / "verification"
PROTECTED_BRANCHES = {"main", "master"}


def _compile(patterns):
    return [glob_to_regex(p) for p in patterns]


# A changed file in one of these counts as a test or scenario for check 1.
TEST_PATTERNS = _compile([
    "**/src/test/**",
    "**/src/gametest/**",
    "common/gametest/**",
    "**/java/**/gametest/**",
    "scripts/scenario_check/scenarios/**",
])
# Files whose change is visible in game or alters a behavior.
BEHAVIOR_PATTERNS = _compile([
    "**/*.java",
    "**/resources/assets/**",
    "**/resources/data/**",
    "**/*.bbmodel",
    "**/*mixins*.json",
    "**/*.accesswidener",
])
# Never behavioral: translations change text only, which the lang validators
# cover, and package-info.java holds annotations for tools. Loader metadata
# (fabric.mod.json, META-INF, pack.mcmeta) is outside BEHAVIOR_PATTERNS because
# prodSmokeTest, not a unit test or scenario, is what checks it.
NON_BEHAVIOR_PATTERNS = _compile([
    "**/assets/*/lang/**",
    "**/package-info.java",
])

# A Java comment, or a string or char literal, which must be kept whole so that
# `"//"` inside a string is not taken for a comment.
_JAVA_COMMENT_OR_LITERAL = re.compile(
    r'//[^\n]*|/\*.*?\*/|"""(?:\\.|[^\\])*?"""|"(?:\\.|[^"\\\n])*"|\'(?:\\.|[^\'\\\n])*\'',
    re.DOTALL,
)
_BODY_FROM_CAT = re.compile(r"^\$\(\s*cat\s+(['\"]?)([^'\"\s()]+)\1\s*\)$")


def _matches(regexes, path):
    return any(r.match(path) for r in regexes)


# --- Command parsing ---------------------------------------------------------

_ENV_ASSIGN = re.compile(r"^([A-Za-z_][A-Za-z0-9_]*)=(.*)\Z", re.DOTALL)
_SHELLS = ("bash", "sh", "zsh")
# Global options of git and gh that take a separate value before the subcommand.
_GIT_OPTIONS_WITH_VALUE = ("-C", "-c", "--git-dir", "--work-tree", "--namespace", "--config-env")
_GH_OPTIONS_WITH_VALUE = ("-R", "--repo")
# `<<` or `<<-` with an optionally quoted delimiter. A here-string (`<<<`) is not one.
_HEREDOC = re.compile(r"(?<!<)<<(?!<)-?\s*(['\"]?)([A-Za-z_][A-Za-z0-9_]*)\1")
_OPERATOR_CHARS = "();<>|&\n"
# git push options that take a separate value, so the value is not a remote or refspec.
_PUSH_OPTIONS_WITH_VALUE = ("-o", "--push-option", "--repo", "--receive-pack", "--exec")


# `let` starts a command: at the line start, after an operator, a compound-command keyword, a wrapper
# word or environment assignments.
_LET_START = re.compile(
    r"(?:^|[;&|(){!`]|\b(?:then|do|else|elif|if|while|until|time|builtin|command|exec)\b)"
    r"(?:\s*(?:[A-Za-z_][A-Za-z0-9_]*=(?:\"[^\"]*\"|'[^']*'|\S)*|\d*[<>]+&?\S*))*\s*(let)\s"
)


def _in_quote(line, index):
    """True when `index` sits inside an unclosed quote, so `let` there is text and not a command."""
    quote, ansi, opened, i = None, False, 0, 0
    while i < index:
        c = line[i]
        if c == "\\" and (quote != "'" or ansi):
            i += 2
            continue
        if quote:
            if c == quote:
                quote = None
        elif c in "'\"":
            quote, ansi, opened = c, c == "'" and line[i - 1:i] == "$", i
        i += 1
    # A command substitution inside double quotes (`"$(let x=1<<n)"`) runs its own commands.
    if quote == '"' and re.search(r"\$\(|`", line[opened:index]):
        return False
    return quote is not None


def _span_end(line, start, open_char, close_char, stops):
    """Index after the span that begins at `start`, or None when it never closes.

    Quotes hide every character. `open_char` and `close_char` nest. Unquoted `stops` end a span
    that has no closer (`let` arguments) at that character.
    """
    depth, quote, ansi, i = 0, None, False, start
    while i < len(line):
        c = line[i]
        if c == "\\" and (quote != "'" or ansi):
            i += 2  # an escaped character is never a quote, bracket or stop; `$'..'` allows `\'`
            continue
        if quote:
            if c == quote:
                quote = None
        elif c in "'\"":
            quote, ansi = c, c == "'" and line[i - 1:i] == "$"
        elif c == open_char:
            depth += 1
        elif c == close_char:
            depth -= 1
            if depth < 0 or (close_char == "]" and depth == 0):
                return i + 1 if close_char == "]" else i
        elif depth == 0 and c in stops:
            return i
        i += 1
    return len(line) if stops else None


def _blank_let_and_bracket(line):
    """Blank `$[...]` and the arguments of `let`, where `<<` is a left shift."""
    chars = list(line)
    for m in re.finditer(r"\$\[", line):
        end = _span_end(line, m.start() + 1, "[", "]", "")
        if end is not None:
            chars[m.start():end] = " " * (end - m.start())
    line = "".join(chars)
    for m in _LET_START.finditer(line):
        if _in_quote(line, m.start(1)):
            continue
        # Unquoted `;&|` and `>` end the arguments, and so does a `)` that closes an outer group.
        end = _span_end(line, m.end(1), "(", ")", ";&|>")
        line = line[:m.end(1)] + " " * (end - m.end(1)) + line[end:]
    return line


def _blank_arithmetic(line):
    """Blank out arithmetic spans, where `<<` is a left shift and not a heredoc.

    A `((...))` span is arithmetic only when the paren opened second closes right before the one opened
    first. `((cat <<EOF) | (cat))` is nested subshells, so its heredoc stays visible.
    `$[...]` and the arguments of `let` are arithmetic too.
    """
    out, i = [], 0
    while i < len(line):
        if line.startswith("((", i):
            depth, j = 0, i + 1
            while j < len(line):
                if line[j] == "(":
                    depth += 1
                elif line[j] == ")":
                    depth -= 1
                    if depth == 0:
                        break
                j += 1
            if depth == 0 and line.startswith(")", j + 1):
                out.append(" " * (j + 2 - i))
                i = j + 2
                continue
        out.append(line[i])
        i += 1
    return _blank_let_and_bracket("".join(out))


def strip_heredocs(command, expanded=None):
    """Drop heredoc bodies while preserving quoted and arithmetic shift operators.

    The lines of every heredoc with an unquoted delimiter are appended to `expanded` when it is given,
    because the shell runs the substitutions in such a body.
    """
    out, pending, bodies, quoted = [], [], [], []
    quote = None
    substitutions = []
    for line in command.split("\n"):
        if pending:
            if line.strip() == pending[0]:
                pending.pop(0)
                body = bodies.pop(0)
                if not quoted.pop(0) and expanded is not None:
                    expanded.extend(body)
            else:
                bodies[0].append(line)
            continue
        out.append(line)
        masked = _blank_arithmetic(line)
        i = 0
        while i < len(line):
            c = line[i]
            if quote is None and c == "#" and (i == 0 or line[i - 1] in " \t;|&()"):
                break
            if c == "\\" and quote != "'":
                i += 2
                continue
            if quote != "'" and line.startswith("$(", i):
                substitutions.append(quote)
                quote = None
                i += 2
                continue
            if quote is None and c == ")" and substitutions:
                quote = substitutions.pop()
            elif c in "'\"":
                if quote == c:
                    quote = None
                elif quote is None:
                    quote = c
            elif quote is None and masked.startswith("<<", i):
                match = _HEREDOC.match(line, i)
                if match:
                    pending.append(match.group(2))
                    quoted.append(bool(match.group(1)))
                    bodies.append([])
                    i = match.end()
                    continue
            i += 1
    return "\n".join(out + [line for body in bodies for line in body])


class UnparseableCommand(Exception):
    """The command cannot be split into words, so the gate cannot tell what it runs."""


def _shell_tokens(text):
    """Split like a shell: quotes group words, and operators such as `;`, `&&` or `2>&1` are their own tokens."""
    lexer = shlex.shlex(text, posix=True, punctuation_chars=_OPERATOR_CHARS)
    lexer.whitespace = " \t\r"
    lexer.whitespace_split = True
    try:
        return list(lexer)
    except ValueError as e:
        raise UnparseableCommand(str(e)) from e


def _is_operator(token):
    return bool(token) and all(c in _OPERATOR_CHARS for c in token)


def _simple_commands(tokens):
    """Group tokens into simple commands, dropping redirections and their targets."""
    commands, current, i = [], [], 0
    while i < len(tokens):
        token = tokens[i]
        if _is_operator(token) and ("<" in token or ">" in token):
            # `2>&1`: drop the file descriptor number before the operator and the target after it.
            descriptor = None
            if current and current[-1].isdigit():
                descriptor = current.pop()
            if token == "<" and descriptor in (None, "0") and i + 1 < len(tokens):
                current.append("\x00stdin=" + tokens[i + 1])
            elif "<" in token and descriptor in (None, "0"):
                current.append("\x00stdin=")
            i += 2
            continue
        if _is_operator(token):
            if current:
                commands.append(current)
            current = []
        else:
            current.append(token)
        i += 1
    if current:
        commands.append(current)
    return commands


def _join(base, path):
    return path if base is None else os.path.join(base, path)


def _match_git_push(tokens, j):
    """(args, git_dir) when tokens[j] starts `git [options] push`, else None."""
    i, git_dir = j + 1, None
    while i < len(tokens) and tokens[i].startswith("-"):
        if tokens[i] in _GIT_OPTIONS_WITH_VALUE and i + 1 < len(tokens):
            if tokens[i] in ("-C", "--work-tree"):
                git_dir = _join(git_dir, tokens[i + 1])
            elif tokens[i] == "--git-dir":
                git_dir = _join(git_dir, os.path.join(tokens[i + 1], os.pardir))
            i += 2
        elif tokens[i].startswith(("--work-tree=", "--git-dir=")):
            name, _, value = tokens[i].partition("=")
            git_dir = _join(git_dir, value if name == "--work-tree" else os.path.join(value, os.pardir))
            i += 1
        else:
            i += 1
    if i < len(tokens) and tokens[i] == "push":
        return tokens[i + 1:], git_dir
    return None


def _match_gh_pr_create(tokens, j):
    """The args when tokens[j] starts `gh [options] pr create`, else None."""
    i = j + 1
    while i < len(tokens) and tokens[i].startswith("-"):
        i += 2 if tokens[i] in _GH_OPTIONS_WITH_VALUE else 1
    # `gh pr new` is an alias of `gh pr create`.
    if len(tokens) > i + 1 and tokens[i] == "pr" and tokens[i + 1] in ("create", "new"):
        return tokens[i + 2:]
    return None


# A command substitution or process substitution anywhere in the command. The tokenizer cuts words at
# `(`, so spellings such as `--head=$(...)`, `X="$(...)" gh` or `2>$(...)` cannot be told apart per argument.
_SUBSTITUTION = re.compile(r"\$\(|`|<\(|>\(")
# The body's own `$(cat file)` or `$(cat <<'EOF' ... )` (the heredoc text is already stripped).
_OWN_BODY_SUBSTITUTION = re.compile(r"\$\(\s*cat\s+(?:<<-?\s*(['\"]?)\w+\1|['\"]?[^\s()'\"]+['\"]?)\s*\)")
# A substitution inside a heredoc body whose delimiter is not quoted. A backslash-escaped one is text.
_HEREDOC_SUBSTITUTION = re.compile(r"(?<!\\)(?:\\\\)*(?:\$\((?!\()|`)")
# `gh` followed by a substitution and then `pr create`, as in `gh --repo=$(...) pr create`.
_GH_SUBSTITUTION_BEFORE_PR = re.compile(
    r"(?:^|[\s;&|(){!])(?:\S*/)?gh\s[^\n;&|]*?(?:\$\(|`|<\(|>\()[\s\S]*?\bpr\s+(?:create|new)\b")


_SKIP_ASSIGNMENT = re.compile(SKIP_VAR + r"=(?:\"([^\"]*)\"|'([^']*)'|(\S+))")


def find_commands(command, base_dir=None):
    """Return [(kind, args, git_dir, skip)] for each `git push` ("push") and `gh pr create` ("pr").

    git and gh are looked for anywhere in a simple command, not only as its
    first word, so wrappers (`timeout 600 git push`), keywords (`then git push`)
    and braces do not hide them. A false match only means the gate checks a
    branch that would pass anyway. git_dir is relative to the hook's cwd and
    follows a preceding `cd`. skip is the CHRONODAWN_PR_GATE_SKIP value
    assigned in front of that command, or None.
    """
    found = []
    cd_dir = base_dir
    expanded = []
    stripped = strip_heredocs(command, expanded)
    for tokens in _simple_commands(_shell_tokens(stripped)):
        redirects = [t for t in tokens if t.startswith("\x00stdin=")]
        tokens = [t for t in tokens if not t.startswith("\x00stdin=")]
        if not tokens:
            continue
        if tokens[0] in ("cd", "pushd") and len(tokens) > 1:
            cd_dir = _join(cd_dir, tokens[1])
            continue
        skip = None
        for j, token in enumerate(tokens):
            m = _ENV_ASSIGN.match(token)
            if m and m.group(1) == SKIP_VAR:
                skip = m.group(2).strip()
                continue
            inner = None
            token = os.path.basename(token)  # /usr/bin/git is git
            if token == "eval" and j + 1 < len(tokens):
                inner = " ".join(tokens[j + 1:])
            elif token in _SHELLS:
                flags = [k for k in range(j + 1, len(tokens) - 1) if tokens[k].startswith("-")
                         and not tokens[k].startswith("--") and "c" in tokens[k]]
                if flags:
                    inner = tokens[flags[0] + 1]
            if inner is not None:
                for k, a, d, s in find_commands(inner, cd_dir):
                    inherited = redirects if k == "pr" and not any(t.startswith("\x00stdin=") for t in a) else []
                    if inherited and d != cd_dir:
                        inherited = ["\x00stdin="]
                    if k == "pr" and len(_simple_commands(_shell_tokens(strip_heredocs(inner)))) != 1:
                        a = a + ["\x00stdin="]
                    found.append((k, a + inherited, d, s if s is not None else skip))
                break
            if token == "git":
                match = _match_git_push(tokens, j)
                if match:
                    args, git_dir = match
                    git_dir = git_dir if git_dir and os.path.isabs(git_dir) else (
                        _join(cd_dir, git_dir) if git_dir else cd_dir)
                    found.append(("push", args, git_dir, skip))
                    break
            if token == "gh":
                args = _match_gh_pr_create(tokens, j)
                if args is not None:
                    # Substitutions outside the body can change the file before gh reads it.
                    # The shell also runs substitutions in a heredoc body whose delimiter is not quoted.
                    other = _OWN_BODY_SUBSTITUTION.sub("", stripped)
                    prefix = ["$("] if _SUBSTITUTION.search(other) or _HEREDOC_SUBSTITUTION.search(
                        "\n".join(expanded)) else []
                    found.append(("pr", args + redirects + prefix, cd_dir, skip))
                    break
    # `gh --repo=$(...) pr create`: the tokenizer cuts the command at `(`, so `pr create` lands in another
    # simple command and the loop above never sees it. Treat it as a `gh pr create` with a substitution.
    # Quotes, backslashes and line continuations are removed first, as the shell does
    # (`gh -R $(...) "pr" cr""eate`). Anything may follow the substitution, because it can hold `;` or `|`.
    joined = re.sub(r"\\\n", "", stripped)
    if _GH_SUBSTITUTION_BEFORE_PR.search(re.sub(r"[\"'\\]", "", joined)):
        # The skip reason keeps its quotes, so read it from `joined`: only the assignments in front of
        # the first `gh` and after the last operator before it belong to that command.
        gh = re.search(r"(?:^|[\s;&|(){!])(?:\S*/)?gh\s", joined)
        before = re.split(r"[;&|(\n]", joined[:gh.start()] if gh else "")[-1]
        assigned = _SKIP_ASSIGNMENT.findall(before)
        skip = "".join(assigned[-1]).strip() if assigned else None
        found.append(("pr", ["$("], cd_dir, skip))
    return found


# --- Git ---------------------------------------------------------------------

def git(root, *args, check=True):
    proc = subprocess.run(["git", *args], cwd=root, capture_output=True)
    if check and proc.returncode != 0:
        raise RuntimeError(f"git {' '.join(args)}: {proc.stderr.decode(errors='replace').strip()}")
    return proc


def git_text(root, *args):
    return git(root, *args).stdout.decode("utf-8", errors="replace").strip()


def resolve_base(root, base_branch):
    for candidate in (f"origin/{base_branch}", base_branch):
        if git(root, "rev-parse", "--verify", "--quiet", candidate + "^{commit}", check=False).returncode == 0:
            return candidate
    raise RuntimeError(f"base branch {base_branch} not found")


def changed_files(root, merge_base, head):
    out = git(root, "diff", "--name-status", "--no-renames", "-z", merge_base, head).stdout.decode()
    fields = [f for f in out.split("\0") if f]
    return [(status[0], path) for status, path in zip(fields[0::2], fields[1::2])]


def java_code(text):
    """Java source with comments removed and whitespace outside literals collapsed, so only code is compared."""
    parts, last = [], 0
    for m in _JAVA_COMMENT_OR_LITERAL.finditer(text):
        parts.append(" ".join(text[last:m.start()].split()))
        # String and char literals stay byte for byte: their text can reach the player.
        parts.append(m.group(0) if m.group(0)[0] in "\"'" else "")
        last = m.end()
    parts.append(" ".join(text[last:].split()))
    return " ".join(p for p in parts if p)


def java_change_is_trivial(root, merge_base, head, path):
    """True when only comments and whitespace differ. Imports and commented-out code count as code."""
    def read(rev):
        proc = git(root, "show", f"{rev}:{path}", check=False)
        return proc.stdout.decode("utf-8", errors="replace") if proc.returncode == 0 else None
    base, new = read(merge_base), read(head)
    return base is not None and new is not None and java_code(base) == java_code(new)


# --- Checks ------------------------------------------------------------------

def exempted(root, merge_base, head, path):
    """True when the last commit in the range that touched path has a Test-Exemption line.

    The line counts anywhere in the message, not only in git's trailer block,
    because a Co-Authored-By paragraph after it would otherwise hide it.
    """
    message = git_text(root, "log", "-1", "--format=%B", f"{merge_base}..{head}", "--", path)
    values = re.findall(r"^" + re.escape(EXEMPTION_TRAILER) + r":[ \t]*(.*)$", message, re.MULTILINE | re.IGNORECASE)
    return any(len(v.strip()) >= MIN_REASON_LENGTH for v in values)


def check_tests(root, merge_base, head):
    """Check 1. Returns a problem message or None."""
    changes = changed_files(root, merge_base, head)
    if any(status != "D" and _matches(TEST_PATTERNS, path) for status, path in changes):
        return None
    behavioral = []
    for status, path in changes:
        if _matches(TEST_PATTERNS, path) or _matches(NON_BEHAVIOR_PATTERNS, path):
            continue
        if not _matches(BEHAVIOR_PATTERNS, path):
            continue
        if path.endswith(".java") and status == "M" and java_change_is_trivial(root, merge_base, head, path):
            continue
        behavioral.append(path)
    if not behavioral:
        return None
    # An exemption covers the files of its own commit only, and only while no
    # later commit changes them again, so it cannot excuse a later untested edit.
    behavioral = [p for p in behavioral if not exempted(root, merge_base, head, p)]
    if not behavioral:
        return None
    shown = "\n".join(f"  - {p}" for p in behavioral[:10])
    more = f"\n  ... and {len(behavioral) - 10} more" if len(behavioral) > 10 else ""
    return (
        "These files change something visible or a behavior, but the branch adds or changes no unit test, "
        "GameTest or scenario (scripts/scenario_check/scenarios/*.json):\n"
        f"{shown}{more}\n"
        "Add a test or scenario that runs the change (AGENTS.md, Verification Reporting). When an existing "
        "test or scenario already covers it, or the change cannot alter what a player sees or does, add a "
        f"trailer `{EXEMPTION_TRAILER}: <reason>` to the last commit that changes these files, naming the "
        "covering test or scenario or explaining why. \"Could not check in game\" is not a reason: write a "
        "scenario instead."
    )


def recorded_base(root):
    """The base branch the reviewer's diff was taken against (build/verification/base), or main."""
    try:
        return (Path(root) / VERIFICATION_DIR / "base").read_text(encoding="utf-8").strip() or "main"
    except OSError:
        return "main"


def check_verification(root, merge_base, head, base_branch="main"):
    """Check 2. Returns a problem message or None."""
    vdir = Path(root) / VERIFICATION_DIR
    patch = vdir / "diff.patch"
    review = vdir / "review.md"
    current = git(root, "diff", merge_base, head).stdout
    how = (
        "Run the independent-verification skill (.claude/skills/independent-verification/SKILL.md): write "
        f"{VERIFICATION_DIR}/diff.patch against {base_branch} (and the base name to {VERIFICATION_DIR}/base "
        "when it is not main), dispatch the fresh reviewer subagent, and save its report verbatim "
        f"to {VERIFICATION_DIR}/review.md. The reviewer compares vanilla-derived logic with vanilla and runs "
        "the change."
    )
    if not patch.exists():
        return f"The independent verification has not run on this checkout ({patch.relative_to(root)} is missing). {how}"
    if patch.read_bytes() != current:
        return (
            f"{patch.relative_to(root)} differs from the branch diff, so the reviewer saw an older change. "
            f"Run the reviewer again on the new diff. {how}"
        )
    if not review.exists():
        return f"The reviewer's report is missing ({review.relative_to(root)}). {how}"
    if review.stat().st_mtime < patch.stat().st_mtime:
        return f"{review.relative_to(root)} is older than diff.patch, so it reviewed an earlier diff. {how}"
    text = review.read_text(encoding="utf-8", errors="replace")
    if "Commands run:" not in text:
        return (
            f"{review.relative_to(root)} does not look like the reviewer's report: it has no \"Commands run:\" "
            f"list. Save the reviewer's answer verbatim. {how}"
        )
    return None


_VERIFICATION_HEADING = re.compile(r"^##\s+Verification\s*$", re.MULTILINE)


def pr_body(args, cwd, command):
    """The body gh pr create will send, as far as the hook can know it before the command runs."""
    for i, arg in enumerate(args):
        name, _, inline = arg.partition("=")
        if name not in ("--body-file", "-F", "--body", "-b"):
            continue
        value = inline if inline or "=" in arg else (args[i + 1] if i + 1 < len(args) else "")
        # A substitution in another argument (`--title "$(cp invalid.md body.md)"`) runs before gh reads
        # the body and can rewrite the file or stdin the hook is about to inspect. The body cannot be
        # known then, so return the command text, which fails the check unless it carries the body itself.
        skipped = {i} if inline or "=" in arg else {i, i + 1}
        if any(re.search(r"\$\(|`|<\(|>\(", other) for j, other in enumerate(args) if j not in skipped):
            return command
        if name in ("--body", "-b"):
            m = _BODY_FROM_CAT.match(value.strip())
            if not m:
                literal = re.search(r"(?:^|\s)(?:--body|-b)(?:=|\s+)'" + re.escape(value) + r"'(?=\s|[;|&<>)]|$)", command)
                # `$1`, `$?`, `$@` and `$$` are special and positional parameters the shell expands too.
                expands = re.compile(r"(?<!\\)(?:\\\\)*(?:\$(?:[A-Za-z_][A-Za-z0-9_]*|\{|[0-9?@$*#!-])|`)")
                # shlex already turned `\\` into `\` in value, so an escaped backslash before a
                # parameter (`\\$1`, which the shell expands) looks protected there. Read the raw command too.
                if not literal and (expands.search(value) or ("\\" in value and expands.search(command))):
                    return ""
                # Inline text. A `$(...)` in it is expanded only by the shell, so
                # also search the command, which holds a heredoc it reads.
                return value + "\n" + command if "$(" in value else value
            value = m.group(2)
        from_stdin = value == "-"
        if from_stdin:
            if ">" in command or len(_simple_commands(_shell_tokens(strip_heredocs(command)))) != 1:
                return ""
            redirects = [a.removeprefix("\x00stdin=") for a in args if a.startswith("\x00stdin=")]
            if len(redirects) != 1 or re.search(r"[$`*?\[\]]", redirects[0]):
                return ""
            value = redirects[0]
        if not value:
            return command
        # A file the same command writes first (`cat > body.md <<EOF ...; gh pr create
        # --body-file body.md`) does not exist yet, but its heredoc is in the command.
        if re.search(r">\s*['\"]?" + re.escape(value) + r"['\"]?(?=\s|[;|&)]|$)", command):
            return "" if from_stdin else command
        path = Path(value) if os.path.isabs(value) else Path(cwd) / value
        try:
            return path.read_text(encoding="utf-8")
        except OSError:
            return ""
    return command


def check_pr_body(body):
    """Check 3. Returns a problem message or None."""
    problems = []
    if not _VERIFICATION_HEADING.search(body):
        problems.append("a `## Verification` section")
    if not declared_tiers(body):
        problems.append("a `Merge tier:` line")
    body_problems = check_ci_verification([], body)
    if problems:
        body_problems.insert(0, f"The pull request body lacks {' and '.join(problems)}. Pass the body with "
                             "--body or --body-file and fill it as the independent-verification skill describes. "
                             "For variable or unreadable bodies, pass a file directly with --body-file <path>.")
    return " ".join(body_problems) or None


# --- Entry -------------------------------------------------------------------

def option_value(args, *names):
    for i, arg in enumerate(args):
        if arg in names and i + 1 < len(args):
            return args[i + 1]
        for name in names:
            if name.startswith("--") and arg.startswith(name + "="):
                return arg.split("=", 1)[1]
    return None


def push_heads(root, args):
    """The local revisions a push sends for review. Empty when it sends no branch to review."""
    if any(a in ("--delete", "-d", "--dry-run", "-n", "--help", "-h") for a in args):
        return []
    positional, i = [], 0
    while i < len(args):
        if args[i] in _PUSH_OPTIONS_WITH_VALUE:
            i += 2
            continue
        if not args[i].startswith("-"):
            positional.append(args[i])
        i += 1
    if any(a in ("--all", "--branches", "--mirror") for a in args):
        # Every local branch goes out. Each one that is not protected needs the checks.
        branches = git_text(root, "for-each-ref", "--format=%(refname:short)", "refs/heads/").splitlines()
        return [b for b in branches if b and b not in PROTECTED_BRANCHES]
    current = git(root, "symbolic-ref", "--quiet", "--short", "HEAD", check=False).stdout.decode().strip()
    refspecs = positional[1:]
    if not refspecs:
        # `git push --tags` without a refspec sends tags only.
        if "--tags" in args or current in PROTECTED_BRANCHES or not current:
            return []
        return ["HEAD"]
    heads = []
    for refspec in refspecs:
        if "$" in refspec or "`" in refspec:
            # Expanded only by the shell. Check the current branch, the likely value.
            if current and current not in PROTECTED_BRANCHES:
                heads.append("HEAD")
            continue
        src, _, dst = refspec.lstrip("+").partition(":")
        if not src or src.startswith("refs/tags/"):
            continue
        if "*" in src:
            pattern = src if src.startswith("refs/") else f"refs/heads/{src}"
            branches = git_text(root, "for-each-ref", "--format=%(refname:short)", pattern).splitlines()
            heads += [b for b in branches if b and b not in PROTECTED_BRANCHES]
            continue
        # Pushing the local main after a fast-forward merge is the merge itself.
        # A feature branch pushed to main (`HEAD:main`) is still checked.
        if src.removeprefix("refs/heads/") in PROTECTED_BRANCHES:
            continue
        if src == "HEAD" and current in PROTECTED_BRANCHES:
            continue
        if git(root, "rev-parse", "--verify", "--quiet", src + "^{commit}", check=False).returncode != 0:
            continue
        heads.append(src)
    return heads


def pr_head(root, args):
    """The revision `gh pr create` opens the pull request for: --head when given, else HEAD."""
    head = option_value(args, "--head", "-H")
    if not head:
        return "HEAD"
    head = head.split(":", 1)[-1]
    for candidate in (head, f"origin/{head}"):
        if git(root, "rev-parse", "--verify", "--quiet", candidate + "^{commit}", check=False).returncode == 0:
            return candidate
    return "HEAD"


def evaluate(command, cwd):
    """Return the deny message for a Bash command, or None to let it run."""
    try:
        found = find_commands(command)
    except UnparseableCommand as e:
        # Only a command that could run git or gh matters. Others pass, as before.
        if not re.search(r"\b(git|gh)\b", command) or re.search(SKIP_VAR + r"=[\"']?[^\"'\n]{10,}", command):
            return None
        return (
            f"The PR gate (scripts/hooks/claude_pr_gate.py) cannot parse this command ({e}), so it cannot tell "
            f"whether it runs `git push` or `gh pr create`. Simplify the command (close every quote), or prefix "
            f"it with {SKIP_VAR}=\"<reason>\" when the owner asked for it."
        )
    problems = []
    for kind, args, git_dir, skip in found:
        if skip is not None:
            if len(skip) < 10:
                problems.append(
                    f"{SKIP_VAR} needs a reason of at least 10 characters that tells the owner why the gate is skipped.")
            continue
        where = os.path.join(cwd, git_dir) if git_dir else cwd
        top = git(where, "rev-parse", "--show-toplevel", check=False)
        if top.returncode != 0:
            continue
        root = top.stdout.decode().strip()
        # Only this repository is gated, not gradle/shared or any other clone.
        if not (Path(root) / "scripts" / "merge_tier" / "classify.py").exists():
            continue
        if "--help" in args or "-h" in args:
            continue
        if kind == "push":
            heads = push_heads(root, args)
            base_branch = recorded_base(root)
        else:
            heads = [pr_head(root, args)]
            base_branch = option_value(args, "--base", "-B") or "main"
        base = resolve_base(root, base_branch) if heads else None
        reviewable = False
        for head in heads:
            merge_base = git_text(root, "merge-base", base, head)
            if merge_base == git_text(root, "rev-parse", head):
                continue
            reviewable = True
            for problem in (check_tests(root, merge_base, head),
                            check_verification(root, merge_base, head, base_branch)):
                if problem:
                    problems.append(problem)
        if kind == "pr" and reviewable:
            problem = check_pr_body(pr_body(args, where, command))
            if problem:
                problems.append(problem)
    if not problems:
        return None
    unique = list(dict.fromkeys(problems))
    lines = ["The PR gate (scripts/hooks/claude_pr_gate.py, .claude/skills/pr-gate/SKILL.md) stopped this command:"]
    lines += [f"{i}. {p}" for i, p in enumerate(unique, 1)]
    lines.append(
        f"Only for a push that is not on its way to a pull request, or when the owner asked for it, prefix the "
        f"command with {SKIP_VAR}=\"<reason>\"."
    )
    return "\n".join(lines)


def main():
    try:
        payload = json.load(sys.stdin)
    except ValueError:
        return 0
    if payload.get("tool_name") != "Bash":
        return 0
    command = (payload.get("tool_input") or {}).get("command") or ""
    cwd = payload.get("cwd") or os.getcwd()
    try:
        message = evaluate(command, cwd)
    except (RuntimeError, OSError) as e:
        print(f"claude_pr_gate: skipped after an error: {e}", file=sys.stderr)
        return 0
    if message:
        print(json.dumps({"hookSpecificOutput": {
            "hookEventName": "PreToolUse",
            "permissionDecision": "deny",
            "permissionDecisionReason": message,
        }}))
    return 0


if __name__ == "__main__":
    sys.exit(main())
