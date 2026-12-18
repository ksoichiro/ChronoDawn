# Jade / WTHIT Integration Research

Research on whether Chrono Dawn can ship an optional Jade or WTHIT tooltip integration, which Minecraft versions and loaders it could cover, and whether it fits the LGPL-3.0 license. This document is **not** an implementation plan. No code was written.

Data was collected on 2026-12-18 from the Modrinth API (project metadata and version lists), the GitHub API and raw files of `Snownee/Jade` and `badasintended/wthit`, and this repository.

## Why

A player cannot tell why a Master Clock wall or boss room will not break. The protection state only shows up as a chat message after a break attempt, and the message does not name the boss. A CurseForge report from 2026-10-20 (0.8.0, 1.21.1, NeoForge) read this as a bug. See `docs/design/endgame_reward_shortage.md`.

## Current State in This Repository

- No Jade, WTHIT, JEI or EMI integration code exists. `docs/modpack-integration.md` mentions JEI and EMI only for `c:` tag recipes.
- `BlockBreakGuard.check` returns `ALLOWED`, `PERMANENTLY_PROTECTED` or `BOSS_ROOM_PROTECTED`. It checks `PermanentProtectionHandler` first and then `BlockProtectionHandler`.
- `BlockProtectionHandler.isProtected` returns true only for a `ServerLevel`. `PermanentProtectionHandler.isProtected` has no such guard, but it reads a static map that is filled by the server-side structure processor, so on a client it has no data (not verified that nothing fills it on the client). A client-side tooltip therefore needs server data sync (Jade `IServerDataProvider` or the WTHIT equivalent) for both.
- `BlockProtectionData` stores areas under a string key built from the structure's min position. It stores the bounding box and a defeated flag only. **It does not store which boss a room belongs to.** Showing a boss name needs either a new field in the saved data (a schema change for existing worlds) or a lookup of the structure at the position at display time.
- The optional-dependency precedent is CraftTweaker. `common/1.21.1/build.gradle` declares it `compileOnly`, and `common/crafttweaker/src/main/java/com/chronodawn/integration/crafttweaker/` is a separate source directory that is only loaded when CraftTweaker finds its plugin.

## Version and Loader Support

Latest published build per Minecraft version and loader (release or beta channel), from the Modrinth version lists. **Not every cell is a stable release.** Jade 1.21.1 (15.11.1 and 15.11.0) is beta, and the latest release channel build there is 15.10.6. Jade has no release build at all for 1.21.2 to 1.21.5. Jade NeoForge 1.21.6 to 1.21.8 and Jade Fabric 1.21.9 and 1.21.10 are beta. Every WTHIT NeoForge build is beta. Choose the `compileOnly` pin with this in mind. A dash means no build was listed for that loader. Chrono Dawn has no Forge target except 1.20.1 and no NeoForge target on 1.20.1, so only the cells that matter to this project are shown.

| Minecraft | Jade Fabric | Jade NeoForge / Forge | WTHIT Fabric | WTHIT NeoForge / Forge |
|---|---|---|---|---|
| 1.20.1 | 11.13.3 | Forge 11.13.4 | 8.22.0 | Forge 8.22.0 |
| 1.21.1 | 15.11.1 | NeoForge 15.11.0 | 12.11.0 | NeoForge 12.11.0 |
| 1.21.2 / 1.21.3 | 16.0.0 / 16.0.4 | 16.0.1 / 16.0.4 | 13.1.1 | 13.1.1 |
| 1.21.4 | 17.2.2 | 17.3.0 | 14.7.0 | 14.7.0 |
| 1.21.5 | 18.2.0 | 18.2.0 | 15.0.3 | 15.0.3 |
| 1.21.6 to 1.21.8 | 19.3.2 | 19.3.1 | 16.0.4 | 16.0.4 |
| 1.21.9 / 1.21.10 | 20.1.0 | 20.0.5 | 17.6.0 | 17.6.0 |
| 1.21.11 | 21.1.6 | 21.1.7 | 18.3.0 | 18.3.0 |
| 26.1.2 | 26.1.11 | 26.1.12 | 19.0.1 | 19.0.1 |
| 26.2 | 26.2.11 | 26.2.10 | 20.1.0 | 20.1.0 |
| 26.3 | 26.3.5 | 26.3.5 | 21.1.0 | 21.1.0 |
| 26.4 | 26.4.3 | 26.4.3 | 22.1.0 | **not listed** |

Findings:

- Jade and WTHIT both cover every Minecraft version Chrono Dawn supports on Fabric. Both cover NeoForge on every version except WTHIT 26.4 (no NeoForge build is listed yet).
- Jade's Modrinth listing tags the 1.20.1 Forge build with `neoforge` as well. Jade has no NeoForge build for 1.20.1 (it starts at 1.20.2). Treat that tag as a listing artifact.
- Jade keeps one GitHub branch per Minecraft version and loader (`1.21-neoforge`, `1.21-fabric`, `26.4-fabric` and so on). The mod version number changes with every Minecraft version, so the dependency version is per target.

## API Stability Across Versions (Jade)

Compared the plugin API between the `1.21-neoforge` branch (Minecraft 1.21.1) and the `26.4-fabric` branch:

- `IWailaPlugin` (`register` for common, `registerClient` for client), `IBlockComponentProvider`, `IServerDataProvider<T>` with `appendServerData(CompoundTag, T)` and `shouldRequestData`, `IComponentProvider.appendTooltip(ITooltip, T, IPluginConfig)` have the same shape in both.
- The visible difference is `IJadeProvider.getUid()`, which returns `ResourceLocation` on 1.21.1 and `Identifier` on 26.4. That is the Minecraft rename the project already handles per era.
- **Not checked:** the intermediate branches (1.21.2, 1.21.4, 1.21.5, 1.21.6, 1.21.9, 1.21.11, 26.1 to 26.3). The 1.21.1 API folder also contains `StreamServerDataProvider`, which was not studied. Expect more era splits than the two ends suggest and verify when porting.

Plugin discovery differs by loader. As far as Jade documents it, Fabric uses an entrypoint in `fabric.mod.json` and Forge or NeoForge scan the `@WailaPlugin` annotation. This was not verified here and must be confirmed in the implementation task.

## Can It Be a `compileOnly` Optional Dependency?

Probably yes, following the CraftTweaker pattern: a separate source directory with a class implementing `IWailaPlugin`, a `compileOnly` dependency, and loader metadata that registers the plugin only when Jade is present. Open points that this research could not close:

- **Maven coordinates.** The official coordinates were not confirmed. `maven.blamejared.com` has no `snownee/jade/Jade-<mc>-<loader>` metadata at the paths guessed. Modrinth's Maven (`api.modrinth.com/maven`, project `jade`) does serve metadata, but Modrinth warns that it lacks transitive dependency information. The Jade build also produces an `api` classifier jar. Find the exact coordinates in the implementation task.
- **Per-loader artifacts.** Jade is published per Minecraft version and loader. The plugin class lives in common code, so one loader's artifact has to be chosen for common compilation. The API classes look identical across loaders for one Minecraft version, but this was not checked.
- **A new dependency in every version module** (13 targets if all are covered) with its own version pin. That adds to the pin maintenance the project already has (`props/<version>.properties`).

## License

| Project | License | Evidence |
|---|---|---|
| Jade | CC BY-NC-SA 4.0 | Modrinth project license field, and `LICENSE.md` in the repository (full CC text). GitHub reports it as "Other". |
| WTHIT | CC BY-NC-SA 4.0 | Modrinth project license field, README badge. |

Neither repository states an API exception. Both are NonCommercial and ShareAlike.

How this meets the project rules:

- `.claude/skills/license-compliance/SKILL.md` lists Creative Commons Non-Commercial licenses as incompatible, to be avoided.
- The planned use does not bundle, copy or redistribute Jade or WTHIT code. The mod would only compile against the API and implement its interfaces, and nothing loads unless the player installs Jade. That is the same shape as the CraftTweaker integration.
- Whether implementing a third-party interface makes the plugin an "adaptation" under CC BY-NC-SA 4.0 is a legal question this research cannot settle. Creative Commons licenses were not written for software. Many mods integrate with both tools in this way, but that is a practice and not a license grant.

**The owner must decide whether this risk is acceptable before any implementation.** If it is, record both projects in `THIRD_PARTY_LICENSES.md` as optional, compile-only, not bundled, with the license named. If it is not, the only license-safe way to improve the situation is the in-mod changes listed below.

## What Could Be Shown

Cost scale: S is under a day, M is a few days, L is a week or more including porting. All the Jade items need a client plugin and, where noted, server data.

| Display | Needs server data | Cost | Notes |
|---|---|---|---|
| Master Clock wall is permanently protected | Yes | S | `PermanentProtectionHandler.isProtected` is server-only. One boolean in the sync tag. |
| Boss room is protected, with its boss not yet defeated | Yes | S | Same boolean from `BlockProtectionHandler`. |
| Name of the undefeated boss | Yes | M | The boss type is not stored (see above). Needs a saved-data field with a migration for old worlds, or a structure lookup at the position. Per-copy semantics need care because only this room's boss counts. |
| Crop growth stage | Yes for some | S to M | Past roadmap item. Vanilla Jade already shows growth for vanilla crops, so only custom blocks need work. |
| Derived block names (stalactite, coral, torch variants) | No | S | Past roadmap item. Mostly lang keys. |
| Portal stabilization state | Yes | M | Past roadmap item. Needs a world-state flag from the server. |

The first three are the main purpose. The last three come from `docs/archive/superpowers/2026-07-05-flagship-parity-approach-outlines.md` (P1-3) and are lower value.

## Scope Options

### Which tool

| Option | Pros | Cons |
|---|---|---|
| Jade only (recommended) | Matches the past roadmap. Covers Fabric and NeoForge on every target including 26.4. Smaller dependency surface. | WTHIT users get nothing. |
| Jade and WTHIT | Covers players of either tool. | Two APIs and two sets of pins for the same display. WTHIT has no NeoForge 26.4 build. No request for it exists. |
| Neither | No license risk. | The confusion in the report stays. |

### First Minecraft version

| Option | Pros | Cons |
|---|---|---|
| 1.21.1 on NeoForge and Fabric only (recommended) | Matches the modpack and LTS priority and the NeoForge report. The two loaders share one API era. Small first slice. | Not the default development target (26.3), so the work is ported forward later. |
| Newest version first (26.3 or 26.4), others later | Matches the past roadmap. Development happens on the default target. | The player who reported the problem is on 1.21.1 and waits longest. |
| All versions at once | No gaps. | 13 modules with unverified intermediate API differences and a long review. Hard to land in one change. |

## Decision

2026-12-18, owner: **no Jade or WTHIT integration.** Nobody has asked for it, so the CC BY-NC-SA 4.0 risk is not worth taking. Do not open an implementation task. Reopen this only if a real request arrives, and then start from the recommendation below with the license question answered first.

The in-mod changes in item 1 below do not depend on this decision and stay available as separate work.

## Recommendation

1. **Do the in-mod changes first. They help with or without Jade and carry no license question.**
   - Put the undefeated boss name in `message.chronodawn.boss_room_protected`. This needs the same boss-identity lookup that the Jade display would need, so it is the first half of the Jade work too.
   - Decide on "unprotect the remaining Master Clock boss rooms after the Time Tyrant is defeated" from `docs/design/endgame_reward_shortage.md`. It removes the report's cause directly and may interact with a Tyrant revival.
2. **Create an implementation task for a Jade integration only if the owner accepts the CC BY-NC-SA risk.** If accepted: Jade only, 1.21.1 on NeoForge and Fabric first, then port to the other targets, starting with 26.3 and 26.4. First slice: the wall and boss room protection flags, then the boss name once the lookup exists.
3. Keep WTHIT out of scope until someone asks for it.
4. In the implementation task, first confirm the Maven coordinates, the plugin discovery mechanism per loader, and the intermediate API branches. Then update `THIRD_PARTY_LICENSES.md`, `docs/modpack-integration.md` and `docs/developer_guide.md`, and add a unit test or scenario for the server data (`AGENTS.md` verification rules).

## Sources

- [Jade on Modrinth](https://modrinth.com/mod/jade)
- [Snownee/Jade](https://github.com/Snownee/Jade), `LICENSE.md` and branches per version and loader
- [WTHIT on Modrinth](https://modrinth.com/mod/wthit)
- [badasintended/wthit](https://github.com/badasintended/wthit)
- [Modrinth Maven](https://docs.modrinth.com/guide/maven)
