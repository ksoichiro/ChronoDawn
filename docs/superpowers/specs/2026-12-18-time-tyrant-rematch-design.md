# Design: Time Tyrant Rematch per Master Clock

**Created**: 2026-12-18
**Status**: Implemented

---

## Why

The Time Tyrant could be defeated once per world, and it is the only source of
Fragments of Stasis Core. A player who found more Master Clocks after the kill
met a boss room with no boss and walls that could not be broken, and read both
as bugs (`docs/design/endgame_reward_shortage.md`, player report of
2026-10-20). Multiplayer players who missed the one fight had no way to get
fragments at all.

## Decisions

### 1. How to fight again: one Time Tyrant per Master Clock

| Option | Pros | Cons |
|---|---|---|
| **One spawn per Master Clock door (chosen)** | Same rule as the other five bosses (one per dungeon copy). Reuses the existing per-door record in `BossSpawnData`. Existing worlds work: doors that were opened after the kill never recorded a spawn, so they spawn the boss now. No new item, recipe or effect | The number of rematches is bounded only by how many Master Clocks a player finds |
| Summon ritual with a crafted item | Rematches cost resources, so their count is under control | Needs a new item, recipe and summon effect. Does nothing for the Master Clocks already in existing worlds, whose rooms stay empty and protected |
| No rematch, add another fragment source | Smallest change for the multiplayer shortage | Does not answer the player report, which asked to fight the boss again |

`TimeTyrantSpawner` no longer checks `DimensionStabilizer.isTyrantDefeated`
and no longer caps spawns at one per world. A door that already spawned a
Time Tyrant never spawns another, and the 50-block nearby check stays.

The first kill keeps its world effects: dimension stabilization, the end of
the one-way portal rule, the sky color and the advancement granted to every
online player. All of them hang off `DimensionStabilizer.stabilizeDimension`,
which does nothing once the world is marked defeated, so later kills do not
repeat them. `DimensionStateData.enhanceTimeDistortion` sets a fixed level
(Slowness V) and does not stack, so calling it again is harmless. A player
who kills a later Time Tyrant still earns the defeat advancement through its
own `player_killed_entity` trigger, as before.

### 2. Rematch reward: fewer fragments

| Option | Pros | Cons |
|---|---|---|
| Same loot as the first kill | Best for multiplayer players who missed the fight | Every Master Clock becomes a full fragment farm, so the four artifacts and their original recipes lose their cost |
| **Fewer fragments (chosen)** | Players who missed the fight can still collect fragments over a few fights. The first kill stays the big reward | A second loot table to keep in sync |
| Rewards other than fragments | No fragment inflation | Does not fix the multiplayer fragment shortage |

Values:

| Drop | First kill | Later kills |
|---|---|---|
| Fragments of Stasis Core | 4-6, +1-2 per Looting level | 1-2, +0-1 per Looting level |
| Eye of Chronos | 1 | 1 |
| Enhanced Clockstone, Clockstone, Fruit of Time | unchanged | same as the first kill |

The Eye of Chronos keeps dropping because both Chronoblade recipes need it
and a multiplayer player who missed the first fight has no other source. It
is useless without fragments, so it does not inflate anything. With the
alternative recipes (1 fragment each) a player who missed the first fight
needs about three later kills for all four artifacts.

The later-kill table is `entities/time_tyrant_rematch`. The Time Tyrant picks
it when the world was already marked defeated when it started dying. The
LIVING_DEATH hook (`EntityEventHandler`) runs at the start of
`LivingEntity#die` and marks the world before the loot is rolled, so the loot
hooks cannot read the mark themselves. `die()` reads it before calling
`super.die()` and keeps the answer in a field for the loot hooks. Two Time
Tyrants alive at once (two doors opened before the first kill) give the full
table to whichever dies first.

How each version picks the table, because `Mob#getLootTable` is final:

| Versions | Hook |
|---|---|
| 1.20.1, 1.21.1 | Override `getDefaultLootTable()` |
| 1.21.2 to 1.21.8 | Override `dropFromLootTable(ServerLevel, DamageSource, boolean)` and roll the table with the same loot parameters as vanilla |
| 1.21.9 and later | Override the same method and call vanilla's `dropFromLootTable(..., ResourceKey)` |

A Time Tyrant with its own `DeathLootTable` (set by a command or a data pack)
keeps that table in a rematch on every version, as in vanilla. One exception:
from 1.21.2 on, naming the default table `chronodawn:entities/time_tyrant`
there looks the same as setting no table, so the rematch table applies. Telling
them apart needs a Mixin accessor for a private `Mob` field, which this case
does not justify. A pack that wants the full loot in every rematch can override
`entities/time_tyrant_rematch` instead.

### 3. Protection of the other Master Clock boss rooms: unchanged

| Option | Pros | Cons |
|---|---|---|
| Remove the protection of the remaining rooms after the first kill | Fixes "cannot break blocks" without a rematch | With decision 1 those rooms hold a living boss, and players could dig around the Ancient Gear door |
| **Keep the current protection (chosen)** | Each room is unprotected when its own Time Tyrant dies (`BlockProtectionHandler.onBossDefeatedAt`), the same as the other bosses | None once every room has its own boss |

The permanent wall protection (`PermanentProtectionHandler`) stays, so the
Ancient Gear door requirement cannot be bypassed.

## Verification

`TimeTyrantRematchTests` (GameTest) marks the world as defeated, opens two
boss room doors and checks that each spawns one Time Tyrant, that the same
door does not spawn twice, that killing the second boss unprotects its room,
and that it drops 1-2 fragments and one Eye of Chronos. A second test kills a
Time Tyrant in a world not yet marked and checks that it drops 4-6 fragments.
A third test kills one with a custom `DeathLootTable` in a marked world and
checks that it drops from that table.
The tests clear the defeat mark before they return, because a set mark makes
the login handler grant the defeat advancement to every later test player.
