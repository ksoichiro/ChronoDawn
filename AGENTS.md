# AGENTS.md

This file gives AI coding agents the project-specific context needed to work on
Chrono Dawn. It is the single source for shared agent instructions: `CLAUDE.md`
imports it with `@AGENTS.md` and adds only Claude Code specifics. Change shared
rules here, not in `CLAUDE.md`. Keep it short, because Claude Code loads it in
every session.

## Project Overview

Chrono Dawn is a multi-loader Minecraft mod built with Architectury. It supports
Fabric and NeoForge, plus Forge on Minecraft 1.20.1, from one codebase. Most
gameplay logic lives in common modules and loader-specific code stays small.

- Language: Java 17 for Minecraft 1.20.1, Java 21 for 1.21.x, Java 25 for 26.x
- Build: Gradle Groovy DSL (Architectury Loom, Gradle wrapper), Shadow plugin
  bundles the common module into each loader JAR
- Mappings: Mojang mappings, not Yarn
- License: LGPL-3.0
- Supported versions, hotfix mappings and the default target: `gradle.properties`
  (`supported_mc_versions`, `hotfix_mc_versions`). The default development
  target is Minecraft 26.3
- Java, loader and dependency versions per target: `props/<version>.properties`.
  Read them instead of keeping a copy of the versions here
- Modpack/LTS target: Minecraft 1.21.1 on both Fabric and NeoForge

Reference docs:

- `README.md`: user-facing overview and build examples
- `docs/developer_guide.md`: architecture and development details
- `docs/release_process.md`: versioning, changelog, verification, and release
  procedure
- `CONTRIBUTING.md`: coding standards and contribution process

## Repository Layout

```text
common/
  shared/             Shared source included by versioned modules
  shared-1.21.1+/     Shared resources for 1.21.1+
  shared-1.21.2+/     Shared resources for 1.21.2+
  shared-1.21.5+/     Shared resources for 1.21.5+
  shared-1.21.2-1.21.4/ Sources, resources and tests that 1.21.2 through 1.21.4 share
  shared-1.21.6-1.21.10/ Sources and resources that 1.21.6 to 1.21.10 share
  shared-26.1.2-26.2/ Sources, resources and tests that 26.1.2 and 26.2 share
  shared-26.3+/       Sources and resources that 26.3 and later share
  shared-26.4+/       Sources and resources that 26.4 and 26.4.1 share
  gametest/           Shared GameTest sources
  <version>/          Version-specific common module
fabric/
  base/               Shared Fabric code
  base-1.21.5+/       Shared GameTest registration for 1.21.5+
  base-1.21.2-1.21.4/ Fabric code that 1.21.2 through 1.21.4 share
  base-1.21.6-1.21.10/ Fabric code that 1.21.6 to 1.21.10 share
  base-26.1.2-26.2/   Fabric code that 26.1.2 and 26.2 share
  base-26.3+/         Fabric code that 26.3 and later share
  base-26.4+/         Fabric code that 26.4 and 26.4.1 share
  <version>/          Version-specific Fabric module
forge/
  base/               Shared Forge code
  1.20.1/             Forge 1.20.1 module
neoforge/
  base/               Shared NeoForge code
  base-1.21.2-1.21.4/ NeoForge code that 1.21.2 through 1.21.4 share
  base-1.21.6-1.21.10/ NeoForge code that 1.21.6 to 1.21.10 share
  base-26.1.2-26.2/   NeoForge code that 26.1.2 and 26.2 share
  base-26.3+/         NeoForge code that 26.3 and later share
  base-26.4+/         NeoForge code that 26.4 and 26.4.1 share
  <version>/          Version-specific NeoForge modules (1.21.1 and newer)
gradle/shared/        Git submodule with shared Gradle scripts
props/                Version-specific dependency properties
scripts/              Project utility scripts
docs/                 Player/developer/release documentation
```

`shared*`, `gametest` and every `base*` are source directories, not Gradle
subprojects. `shared-26.3+`, `shared-26.4+`, `shared-1.21.2-1.21.4`,
`shared-1.21.6-1.21.10`, `shared-26.1.2-26.2` and the matching `base-*` directories hold only
byte-identical files. A name ending in `+` covers every version from the one
named, `<min>-<max>` covers that range only. When a version in the range needs
to change one, move it back into every version module of the range
(`validateVersionSync` tracks these directories like a version). Minecraft 1.21.3 is a hotfix release that reuses the 1.21.2
modules; do not add separate `common/1.21.3`, `fabric/1.21.3`, or
`neoforge/1.21.3` modules unless the build model changes.

## Project Skills

Skills are in `.claude/skills/<name>/SKILL.md`. `.agents/skills` is a symlink to
`.claude/skills`, which is where Codex looks, so there is one copy. Read the
matching skill before the work:

- `verification-commands`: build, clean, run, test, validate and release commands, TLA+ model checking, `prodSmokeTest`, `upgradeTest`, `scenarioCheck`, `checkAll`, parallel verification limits, CI notes
- `multiversion-support`: era-specific API differences between Minecraft versions
- `mixin-guide`: adding and verifying Mixins
- `doc-maintenance`: which docs to update for versions, content, dependencies and releases
- `license-compliance`: LGPL-3.0 rules for dependencies and assets
- `scenario-check`: adding or editing `scripts/scenario_check/scenarios/*.json`
- `independent-verification`: required before a PR (`docs/merge_policy.md`)
- `pr-gate`: when the hook denies `git push` or `gh pr create`, and before pushing a branch for a PR

The directory holds more skills (mobs, terrain, worldgen, textures, versioning
and others). Pick one by its `description` when the task matches. Some skills
mention the Claude Code sandbox or hooks. Codex has its own sandbox, so apply
the intent (network, JVM forks and local ports need an unrestricted run) and
not the exact tool names.

## Working Rules

- Preserve existing user changes. Check `git status --short` before editing and
  avoid reverting unrelated files.
- Prefer existing patterns in nearby version modules before introducing new
  abstractions.
- zsh: do not use the reserved `path` variable (it controls command lookup).
  Write `${t}` when a colon follows, as in `":${t}:test"`, since `$t:` reads
  the next letter as a modifier. Pass `rg` results with `rg -0` and `xargs -0`.
- In a multi-step shell command, stop at the first failure: join the steps with
  `&&` or end each with `|| exit 1`, not `set -e`. Prefer `git -C <dir>` to
  `cd <dir>`, so a failed step cannot leave the rest running in another checkout.
- Put common gameplay behavior in `common/` where possible. Use `fabric/`,
  `forge/`, or `neoforge/` only for loader APIs, entry points, events, or
  platform bridges.
- Use Mojang class names such as `Level`, `BlockPos`, and `Registry`; do not use
  Yarn names.
- Build files are Groovy DSL: assign properties with `=` (`url = '...'`). Checked by `validateRepoConventions`.
- Keep documentation consistent when changing versions, dependencies, features,
  commands, metadata, or release behavior. Update related files such as
  `README.md`, `docs/player_guide.md`, `docs/developer_guide.md`,
  `docs/curseforge_description.md`, `docs/modrinth_description.md`,
  `gradle.properties`, and loader metadata as needed.
- Add player-visible fixes to `CHANGELOG.md` under `Unreleased` before reporting
  completion, even when the release version stays unchanged.
- Research that affects future implementation should be written to an
  appropriate file under `docs/`, and linked from follow-up tasks when
  applicable.
- Seed-dependent portal inconsistencies: follow
  `docs/portal-floating-investigation-1.21.1.md`.
- GitHub Actions pinning and the ban on saving Minecraft files as CI artifacts
  are in the `verification-commands` skill and are checked by `validateRepoConventions`.

## Support Priority

CurseForge data (2026-09-22): 1.21.1 files hold about 95% of cumulative
downloads and NeoForge about 2:1 over Fabric, driven by a few modpacks. Details
are in `.claude/tasks.local.md` when that local file is present.

- Treat 1.21.1 as the modpack/LTS regression target while keeping 26.3 as the
  default development target. Do not drop or deprioritize it because newer
  Minecraft versions exist.
- Verify pack-facing changes on both 1.21.1 loaders: NeoForge covers Tensura and
  MineColonies usage, Fabric covers Fantasy MC usage.
- Prioritize optional compatibility, configuration, quest-author support, and
  safe upgrades over generic content growth when the work serves modpacks.
- Re-derive priorities from current pack manifests and download data. This is
  not a permanent ranking.

## Coding Standards

- Java indentation: 4 spaces.
- JSON indentation: 2 spaces.
- Line length: 120 characters soft limit.
- Encoding: UTF-8.
- Line endings: LF.
- Comments should be in English and explain non-obvious reasons, not obvious
  mechanics.
- Registry IDs and resource names should follow existing lowercase naming
  conventions.

## Technology Choices

- Keep the existing technology and mechanism as far as possible. Extend what
  the project already uses before adding something new.
- Ask the owner before adding a language, tool, framework, runtime dependency,
  script or CI service, and say what it replaces or why the existing stack
  cannot do it.
- Keep what a contributor must set up locally small. The normal build,
  `validateAll` and the pre-commit hook need only Java and Gradle (Groovy
  DSL), so write new checks there. Python is already used by asset and
  structure scripts, the merge tier and PR gate tooling, and the
  `upgradeTest` and `scenarioCheck` tasks. Do not widen that use, and do not
  add another language or tool beside it.

## Common Commands

Run `git submodule update --init` after a clone and inside every new git
worktree before any `./gradlew` command. Each Gradle invocation selects one
target version (`-Ptarget_mc_version=<version>`, task names use `1_21_1`).

```bash
./gradlew build<version>                  # e.g. build26_3, build1_21_1
./gradlew :common-<version>:test -Ptarget_mc_version=<version>
./gradlew validateAll                     # file-only validations, also the pre-commit hook
./gradlew checkAll                        # full verification, before a PR
```

The `verification-commands` skill lists every command (run, GameTest,
`prodSmokeTest`, `upgradeTest`, `scenarioCheck`, TLA+, release), the
parallel-run limits and the disk-space rules. `upgradeTest` and `scenarioCheck`
open a game window and run outside the sandbox.

## Multi-Version Notes

- 1.20.1 supports Fabric and Forge. NeoForge starts at 1.21.1.
- When adding a feature, inspect the nearest existing implementation across
  versioned modules and copy only the version-specific differences that are
  actually required.
- If an API differs between Minecraft versions, prefer the existing
  compatibility layer (`compat/` package) or platform helper pattern over
  scattering conditionals.
- Version-specific API and data differences (`pack.mcmeta`, `IntProvider`,
  `setupAnim`, biome climate tuning) are in the `multiversion-support` skill.
  `validateVersionSync` is described in `verification-commands`.

## Mixin Configuration

Loader-specific Mixin configs must not include a `refmap` property
(`validateMixinConfigs` checks it). After changing a Mixin or its config, run
the affected loader's `prodSmokeTest`. Details are in the `mixin-guide` skill.

## License and Dependencies

The project is LGPL-3.0. Before adding a dependency, verify license
compatibility and update `THIRD_PARTY_LICENSES.md`. Avoid proprietary or
non-commercial licenses such as CC-BY-NC. Rules are in the `license-compliance`
skill.

## Verification Reporting

When finishing a task, report what changed, which commands were run, which
were skipped and why, and any remaining risks or follow-up work. For changes
that are verifiable but not yet verified, provide the exact command and
expected success criteria.

Before a PR:

- A change to something visible or to a behavior (rendering, animation, item
  properties, movement, worldgen, game rules) needs a unit test or a scenario
  (`docs/scenario_check.md`) that runs it. A passing build or matching JSON
  does not show that it works. The Merge tier CI checks for this and for
  unverified-in-game statements (`docs/merge_policy.md` has the exception and
  manual-check reason formats).
- When you keep or copy a formula that mirrors vanilla, compare it with the
  vanilla equivalent of each affected Minecraft version first. Check signs,
  offsets, units and per-tick rates, not only that it compiles.
- When a change needs an in-game check, do not wait for the owner and do not
  write "not verified in game" in a PR first. Add or extend a scenario, run it
  on both 1.21.1 loaders (and both 26.3 loaders when 26.3 is affected), and
  attach `sheet.png` to the PR or task. List as manual checks only what a
  scenario cannot cover, with the reason, and continue.
- "No existing scenario covers it" is not such a reason. Write a scratch
  scenario in `build/scratch-scenarios/`, and for a bug fix run it before the
  fix (`FAIL`) and after it (`PASS`) ("Scratch scenarios" in
  `docs/scenario_check.md`). Only the limits listed there (a hold with no end condition such as
  drawing a bow, typing, more than one player,
  other Minecraft versions) go to a `Manual checks:` line.
- Run `checkAll` for all versions unless the impact is clearly confined to
  specific versions, and say so in the PR body.
- Run the independent verification: a fresh reviewer that sees only the diff,
  the task text and the tier. Its report goes to `build/verification/review.md`
  (procedure in `.claude/skills/independent-verification/SKILL.md`, which Codex
  reads as a plain file). `git push` and `gh pr create` are checked by
  `scripts/hooks/claude_pr_gate.py` (`.claude/skills/pr-gate/SKILL.md` lists
  the checks). Codex runs it from `.codex/hooks.json` once the owner trusts it
  in `/hooks`. Do not work around a denial.
- After creating a PR whose `Manual checks:` line leaves an in-game check for
  the owner, and before the final task comment, mark the fuda task with the
  `in-game-check` label. Screenshot review alone does not qualify. If label assignment
  is unavailable, state `in-game check pending` in the task comment and ask the owner to
  apply it. The owner removes the label after checking, unless closing the task.
  Agents do not remove it.
- Classify the diff with `python3 scripts/merge_tier/classify.py` and put a
  `Merge tier:` line in the PR body (`docs/merge_policy.md`). The `Merge tier`
  CI check fails when the declared tier is lower than the diff's.

