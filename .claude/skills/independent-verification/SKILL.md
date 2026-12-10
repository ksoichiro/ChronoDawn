---
name: independent-verification
description: Use after implementing a change and before opening its pull request in Chrono Dawn. Runs the independent verification of docs/merge_policy.md - a fresh subagent that only sees the diff, the task text and the tier tries to break the change, only reproduced findings count, and the result goes into the PR body's Verification section.
---

# Independent verification

`docs/merge_policy.md` ("Independent verification") is the policy. This skill
is the procedure. Run it once the change is committed and before
`gh pr create`. Run it again after a push that changes behavior.

## 1. Fix the inputs

The reviewer gets exactly three things. Nothing from this conversation.

1. **Diff.** Write it to a git-ignored path in the checkout, not `$TMPDIR`
   (the sandbox resolves `$TMPDIR` differently per command):
   ```bash
   mkdir -p build/verification
   git diff "$(git merge-base origin/main HEAD)" HEAD > build/verification/diff.patch
   ```
   For a pull request on another branch (a stacked PR), use `origin/<base>`
   instead of `origin/main` and record the name for the PR gate with
   `echo <base> > build/verification/base`. Delete that file otherwise.
2. **Task text.** The requirement as the owner wrote it (the task body and
   any comment that changed the requirement). Copy it verbatim, do not
   summarize it and do not add how you solved it.
3. **Tier.** The output of the classifier, raised by hand only when the
   content calls for it (see "Classifying a diff by its files"):
   ```bash
   python3 scripts/merge_tier/classify.py
   ```

Do not pass your own test results, your reasoning, the files you think are
risky, or a list of things you already checked. Handing the reviewer your
hypothesis makes it confirm the hypothesis.

## 2. Dispatch the reviewer

Start a fresh reviewer without this conversation, using the main agent's model.
In Claude Code, use the Agent tool with the default general-purpose agent and
do not use `fork`. In Codex, use `collaboration.spawn_agent` with
`fork_turns="none"`, omit model and reasoning-effort overrides, and wait for
the result. Fill the template below and send it as the prompt.

If a fresh reviewer is unavailable, or Codex's `auto-review` mode denies the
spawn (it judges an uncommitted diff leaving the session as a risk, and fuda
cannot change that judgment), do not retry with another command that sends the
diff to an outside model (`codex review`, `claude -p`, `gh pr review`). Codex
has no documented way to get an independent reviewer past that check, so use
the owner-started reviewer instead:

1. Finish section 1 (`diff.patch`, task text, tier) and write the filled
   template to `build/verification/prompt.md`.
2. Tell the owner the review is needed and ask them to start the independent
   review from the Agent tab of the fuda task (an Ask chat, run by another
   agent that reads the diff). Do not push or open the PR meanwhile.
3. When the owner pastes the answer, save it verbatim to
   `build/verification/review.md` after `diff.patch` was written, so the file
   is newer. It must keep the `Commands run:` list. If the answer lacks it,
   ask the owner for a re-run instead of adding commands yourself.
4. In the PR body (section 4), name the reviewer as "fuda Ask chat reviewer,
   diff + task + tier only", not as a subagent.

Report the verification as not run only when the owner declines the review.

```text
You are reviewing a change to Chrono Dawn, a multi-loader, multi-version
Minecraft mod, in the checkout at <absolute path of this checkout>. Your job
is to break it, not to approve it.

Task (as written by the owner):
<task text>

Merge tier: <tier> (definitions in docs/merge_policy.md)

The diff is in build/verification/diff.patch. It is already committed on the
current branch, so the checkout contains it.

Do this:
1. Read the diff, AGENTS.md, CLAUDE.md, docs/merge_policy.md and the rows of
   docs/bug_prevention.md that match the touched files.
2. Look for ways the change fails: edge cases, the other loader (Fabric,
   NeoForge, Forge on 1.20.1), the other Minecraft versions, existing worlds
   and packs, and the bug classes from docs/bug_prevention.md.
3. When the change copies or keeps a formula or logic that mirrors vanilla
   (an item property, a model predicate, an angle, a random wobble, a render
   transform), compare it with the vanilla equivalent in the Minecraft
   sources or jar of each affected version. Check signs, offsets such as a
   90 degree turn, units (degrees, radians, 0..1 fractions) and per-tick
   rates. A formula that compiles and matches the old code can still differ
   from vanilla.
4. Try to reproduce each suspicion by running something: a build, a unit
   test, a validator, a GameTest, a scenario, a small script. Follow
   the verification-commands skill for commands, parallel-verification limits and the sandbox.
   Do not edit tracked files. Scratch files go under build/verification/.
5. When the change alters something visible or a behavior (rendering, a
   needle or animation, movement, worldgen, a game rule), run it: a unit
   test that evaluates the output values, or a scenario from
   docs/scenario_check.md. Reading the code, matching JSON files and a
   passing build do not count as verifying it. If you could not run it,
   list it under "Not run" with the reason.
6. Report only reproduced findings. A suspicion you could not reproduce is
   dropped, not reported.

Answer in this form, in English:

Commands run:
- `<command>`: <result in a few words>

Reproduced findings:
1. <what fails> - reproduced with `<command>`: <the failing output, log line
   or test name>

Not run:
- <visible or behavioral change you could not run, and why>

If nothing reproduced, write "No reproduced findings" under the heading and
keep the list of commands, so the reader can see what was tried.
```

Save the reviewer's answer verbatim to `build/verification/review.md`. The
PR gate (`pr-gate` skill) denies `git push` and `gh pr create` until that
file exists, is newer than `diff.patch`, and `diff.patch` equals the branch
diff. Section 3 says what to do after a fix commit.

## 3. Handle the findings

- A finding without a command and its output is not a finding. Drop it, even
  if it sounds right.
- Treat each "Not run" item as unverified. Cover it with a unit test or a
  scenario yourself, or list it in the PR body as a manual check with the
  reason a scenario cannot cover it.
- Fix each reproduced finding, then re-run the reviewer's command and confirm
  it passes now.
- If you do not fix one, write the reason in the PR body. Do not drop it
  silently.
- A fix that changes behavior means a new diff. Run the classifier again, and
  run the reviewer again when the fix is more than a one-line correction.
  For a one-line correction, write `diff.patch` again and append to
  `review.md` the command you re-ran and its result, so the gate sees the
  report as current.

## 4. Record it in the PR body

Add this section to the pull request body. Keep `Merge tier:` on its own
line: the `Merge tier` CI check reads it and fails when it is lower than the
diff's tier.

```markdown
## Verification

Merge tier: <A|B|C|D>

Independent reviewer (fresh subagent, same model, diff + task + tier only):
- `<command>`: <result>
- `<command>`: <result>

Reproduced findings:
1. <finding>. Fixed in <commit>, `<command>` passes now.
2. <finding>. Not fixed: <reason>.

Manual checks (not coverable by a unit test or scenario):
- <check>: <why a scenario cannot cover it>
```

Save the section in a git-ignored file in the checkout (such as
`build/pr-body.md`) with one command, then pass it with
`gh pr create --body-file build/pr-body.md` in the next. The PR gate reads
only that or a literal `--body '<text>'`, and denies `--body "$(cat ...)"`,
heredocs, stdin and variables (`pr-gate` skill, "Known limits").

Write "No reproduced findings." when the list is empty, and keep the command
list. Omit "Manual checks" when there are none. A tier A pull request may be auto-merged only with this section present
and no open finding (see "Auto-merge" in `docs/merge_policy.md`).
