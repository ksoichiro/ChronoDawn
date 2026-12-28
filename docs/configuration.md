# Configuration

Chrono Dawn reads its runtime configuration from a single TOML file at
`config/chronodawn.toml` in your Minecraft instance (or server) directory.

The file is created automatically with documented defaults the first time the
mod loads. To change a value, stop the game (or server), edit the file, and
start it again.

> [!IMPORTANT]
> **Changes require a server (or single-player world) restart to take effect.**
> Running `/reload` does **not** re-read this file — vanilla limitations.

> [!IMPORTANT]
> **Existing chunks are not retroactively updated.** Worldgen-related options
> (e.g. structure spacing) only affect chunks generated *after* the change.

---

## File location

| Environment | Path |
| --- | --- |
| Single-player (Fabric / NeoForge) | `<minecraft instance>/config/chronodawn.toml` |
| Dedicated server | `<server root>/config/chronodawn.toml` |
| Modpack distribution | Bundle the file under `config/` in the pack's `overrides/` |

The mod also writes `<configDir>/chronodawn-runtime-overlay/`, an internal
data pack regenerated on every startup from the values in the TOML. It is
safe to delete; it will be recreated on next launch. Do not edit it by hand —
your edits will be overwritten. Existing files are overwritten but never
removed, so delete this directory before switching to an older Chrono Dawn
version. Otherwise the older version can fail to start because the directory
still refers to worldgen data that only the newer version defines.

---

## Behavior on invalid input

| Situation | What happens |
| --- | --- |
| File missing | The bundled commented default file is written to disk. |
| Field missing | That field uses its default; the rest of the config still loads. |
| Field has the wrong type or out-of-range value | That field reverts to its default and an `ERROR` is logged. The rest of the config still loads. |
| Unknown key | Logged at `WARN` and ignored. |
| Malformed TOML | Logged at `ERROR`. The config loader falls back to all defaults. |
| `schema_version` newer than this build understands | Logged at `WARN`. Recognized fields still load. |

---

## Schema reference

### `schema_version`

```toml
schema_version = 1
```

Versioning marker for the file format. Currently `1`. Reserved for future
field renames or removals; you should not need to change it manually.

---

### `[world.structures.*]`

Generation parameters for all nine of Chrono Dawn's structures. Every
structure — the Overworld's Ancient Ruins, the seven Chrono-dimension
structures that carry the main progression, and the optional Sentinel
Outpost — shares the same four fields:
`enabled`, `spacing`, `separation` and `salt`.

| Structure | Config key | `enabled` | `spacing` | `separation` | `salt` | Progression role |
| --- | --- | --- | --- | --- | --- | --- |
| Ancient Ruins | `world.structures.ancient_ruins` | `true` | `56` | `20` | `20005897` | Gates entry to the dimension: the sole Overworld source of Clockstone Ore and the only chest that drops the Time Hourglass Blueprint. |
| Forgotten Library | `world.structures.forgotten_library` | `true` | `30` | `15` | `8735421890` | Holds the Portal Stabilizer Blueprint, the only way to unlock the recipe. |
| Desert Clock Tower | `world.structures.desert_clock_tower` | `true` | `30` | `10` | `1663542342` | Gates Time Guardian, the Key to Master Clock and Enhanced Clockstone. |
| Guardian Vault | `world.structures.guardian_vault` | `true` | `48` | `24` | `928374651` | Gates Chronos Warden and the Guardian Stone. |
| Clockwork Depths | `world.structures.clockwork_depths` | `true` | `56` | `28` | `837465129` | Gates Clockwork Colossus and the Colossus Gear. |
| Phantom Catacombs | `world.structures.phantom_catacombs` | `true` | `20` | `8` | `745182936` | Gates Temporal Phantom and the Phantom Essence. |
| Entropy Crypt | `world.structures.entropy_crypt` | `true` | `50` | `25` | `738291456` | Gates Entropy Keeper and the Entropy Core. |
| Master Clock | `world.structures.master_clock` | `true` | `60` | `20` | `1234567890` | Gates Time Tyrant, the final boss. |
| Sentinel Outpost | `world.structures.sentinel_outpost` | `true` | `48` | `20` | `1405827319` | Optional side trip. Gates nothing, so disabling it is safe. |

```toml
[world.structures.ancient_ruins]
# Whether this structure generates at all.
enabled = true

# Average distance (in chunks) between placement attempts.
# Lower = denser, higher = rarer. Must be > separation. Vanilla limit: 4096.
spacing = 56

# Minimum guaranteed distance (in chunks) between two placements.
# Must be < spacing.
separation = 20

# Random seed offset for placement; usually no reason to change this.
salt = 20005897
```

| Field | Type | Range | Notes |
| --- | --- | --- | --- |
| `enabled` | boolean | — | When `false`, the structure set is registered but contains no variants, so nothing generates. |
| `spacing` | integer (chunks) | `1..=4096` | Average distance between placements. |
| `separation` | integer (chunks) | `0..spacing` | Minimum distance between any two placements. |
| `salt` | integer (64-bit) | not range-checked | Random seed offset, passed through as written — the shipped Forgotten Library default (`8735421890`) is itself larger than a 32-bit integer. Different salts produce different placement patterns even with the same world seed. Vanilla stores this as a 32-bit int internally, so a value above `2147483647` (`Integer.MAX_VALUE`) truncates to a negative number and can fail world loading; there is normally no reason to change salt from its shipped default. |

> **Disabling any of the eight progression structures breaks the main
> progression chain.** The optional Sentinel Outpost is the one exception.
> Ancient Ruins is not exempt, since it is the only Overworld
> source of Clockstone Ore and the Time Hourglass Blueprint, so disabling
> it also blocks progress unless the player already holds both. The mod
> logs a startup warning naming exactly what becomes unobtainable (see
> the table above), but it does not stop you. Your pack is responsible
> for providing another source of that progression step if you disable
> one of these eight.

Disabling a structure also removes the Time Keeper trade that sells the Time
Compass for it, and a compass targeting it reports that the structure does not
generate in this world instead of searching for it forever. Trade lineups are
built once per Time Keeper, so a villager that already offered the trade keeps
it; and a compass that already recorded coordinates still reports them, since
disabling a structure does not remove the ones a world already generated.

#### Example: denser ruins

```toml
[world.structures.ancient_ruins]
spacing = 24
separation = 8
```

Roughly the early-development density. New worlds only.

#### Example: disable Ancient Ruins entirely

```toml
[world.structures.ancient_ruins]
enabled = false
```

The placement is still registered (so other systems referencing the ID still
find it) but no structure variants are emitted, so nothing generates. New
worlds only.

#### Example: disable a dungeon

```toml
# Remove the Clockwork Depths dungeon. Colossus Gear must come from your pack.
[world.structures.clockwork_depths]
enabled = false
```

Unlike Ancient Ruins, this removes a progression-gating structure — expect
the startup warning described above, and plan a substitute source for
Colossus Gear. New worlds only.

---

### `[world.time_keeper_village]`

Controls the one Time Keeper Village placed after the first player enters the
Chrono Dawn dimension. This is runtime placement, not a vanilla structure set,
so it remains limited to one village per world and cannot be found with
`/locate structure`.

```toml
[world.time_keeper_village]
enabled = true
preferred_min_distance = 32
preferred_max_distance = 64
max_distance = 256
time_keeper_count = 2
template_id = "chronodawn:time_keeper_village"
loot_table_id = "chronodawn:chests/time_keeper_village"
```

| Field | Range | Meaning |
| --- | --- | --- |
| `enabled` | boolean | When `false`, no village is placed. The mod retries on a later entry if the setting is re-enabled before placement. |
| `preferred_min_distance` | `1..=preferred_max_distance` | Minimum preferred distance from the first entry point, in blocks. |
| `preferred_max_distance` | `preferred_min_distance..=max_distance` | Maximum preferred distance. Failed terrain searches expand outward from here. |
| `max_distance` | `preferred_max_distance..=4096` | Farthest search distance, in blocks. |
| `time_keeper_count` | `0..=16` | Persistent Time Keepers spawned after placement. The default two retain their original positions. |
| `template_id` | resource ID | Structure template at `data/<namespace>/structure/<path>.nbt`; the template's actual X/Z dimensions determine terrain checks and foundation size. |
| `loot_table_id` | resource ID | Loot table assigned to every chest in the template. |

Pack authors can provide both resource IDs in their own namespace. Templates
with more than two Time Keepers should leave clear floor space near the center,
because additional traders are arranged in a two-block grid around it.

These options affect the first successful placement only. They do not move or
replace a village already recorded in the world save.

---

### `[world.biomes.*]`

Controls which biomes generate in the Chrono dimension. One table per biome:
`desert`, `prairies`, `forest`, `dark_forest`, `ancient_forest`, `snowy`,
`mountain`, `swamp`, `faded_plains`.

| Key | Type | Default | Meaning |
| --- | --- | --- | --- |
| `enabled` | boolean | `true` | Whether the biome generates |

```toml
[world.biomes.dark_forest]
enabled = false
```

**A disabled biome is replaced, not removed.** The dimension places biomes by
sampling a multi-noise parameter space; a disabled biome's region of that space is
handed to a fallback biome rather than left empty, so the result is predictable:

| Biome | Replaced by |
| --- | --- |
| `ancient_forest` | `dark_forest` |
| `dark_forest` | `forest` |
| `forest` | `plains` |
| `swamp` | `forest` |
| `desert` | `faded_plains` |
| `faded_plains` | `plains` |
| `prairies` | `plains` |
| `snowy` | `plains` |
| `mountain` | `plains` |

Fallbacks chain: with both `forest` and `dark_forest` disabled, `ancient_forest`
becomes `plains`.

**`plains` and `ocean` cannot be disabled** and have no table. They terminate the
fallback chains. `ocean` additionally owns the whole low-continentalness band of
the parameter space, so replacing it with a land biome would put grassland under
every ocean in the dimension.

**Effect on an existing world.** Biomes are written into a chunk when it is
generated, so changing these settings mid-world leaves already-explored terrain
exactly as it is and applies only to newly generated chunks. Expect a visible seam
at the edge of the explored area, the same as when changing structure spacing.
Disabled biomes stay registered, so existing chunks containing them keep loading
normally.

**Structures are unaffected.** These toggles only remap biomes of the Chrono
dimension. Every Chrono-dimension structure that restricts itself to specific
biomes lists `chronodawn:chronodawn_plains` among them, and `plains` cannot be
disabled, so no combination of biome toggles can leave one of those structures
with nowhere to generate. Ancient Ruins is unaffected for a different reason: it
generates in the Overworld, in vanilla biomes, and never references a Chrono
biome at all. Use [`[world.structures.*]`](#worldstructures) to control
structures.

---

### `[world.ores.*]`

Per-ore generation tuning for ChronoDawn's five custom ores: **Time
Crystal**, **Entropy Crystal**, **Temporal Amber**, and **Clockstone** in
the Chrono dimension, plus **Chronite** in the Overworld. Each ore has
its own table. Missing sections fall back to the defaults listed below.

> [!NOTE]
> The vanilla-overlay ores (`iron` / `gold` / `coal` / `redstone`) in the
> Chrono dimension are intentionally not exposed yet — see the design
> spec for context.

```toml
[world.ores.time_crystal]
enabled = true
count = 3
y_min = 0
y_max = 48

[world.ores.entropy_crystal]
enabled = true
count = 4
y_min = 40
y_max = 100

[world.ores.temporal_amber]
enabled = true
count = 4
y_min = -30
y_max = 20

[world.ores.clockstone]
enabled = true
count = 8
y_min = -16
y_max = 80

[world.ores.chronite]
enabled = true
count = 6
y_min = -48
y_max = 112
```

| Field | Type | Default (TC / EC / TA / CS / Chronite) | Range | Notes |
| --- | --- | --- | --- | --- |
| `enabled` | boolean | `true` for all five | n/a | When `false`, the placed feature stays registered but emits `count = 0` so nothing generates. Your other values are preserved verbatim and restored on re-enable. |
| `count` | integer | `3` / `4` / `4` / `8` / `6` | `0..=64` | Number of placement attempts per chunk. Lower = rarer. Cluster size (blocks per attempt) is not exposed here. |
| `y_min` | integer | `0` / `40` / `-30` / `-16` / `-48` | `-64..=y_max` | Absolute minimum Y for placement. |
| `y_max` | integer | `48` / `100` / `20` / `80` / `112` | `y_min..=320` | Absolute maximum Y for placement. |

Distribution shape between `y_min` and `y_max` is **fixed per ore** and
not configurable:

- Time Crystal, Entropy Crystal, Clockstone, and Chronite use
  `minecraft:trapezoid` (concentrated in the middle of the range).
- Temporal Amber uses `minecraft:uniform` (flat probability across the
  range).

Authors who need a different distribution can ship a full datapack
override at `data/chronodawn/worldgen/placed_feature/ore_<id>.json`; the
runtime overlay sits below user datapacks, so your file wins.

#### Example: make Entropy Crystal rare

```toml
[world.ores.entropy_crystal]
count = 1
```

#### Example: push Temporal Amber deeper

```toml
[world.ores.temporal_amber]
y_min = -60
y_max = -10
```

#### Example: make Clockstone rare

```toml
[world.ores.clockstone]
count = 2
```

This roughly quarters tier-1 abundance versus the default `count = 8`.

#### Example: disable Time Crystal entirely

```toml
[world.ores.time_crystal]
enabled = false
```

The placed feature is still registered (biome references resolve) but
zero attempts are made per chunk. **New chunks only** — existing chunks
keep whatever already generated.

---

### `[gameplay.bosses.*]`

Per-boss health and damage scaling for the six Chrono Dawn bosses. Each
boss has its own table; missing sections fall back to `1.0`, which
reproduces the shipped balance exactly.

Table keys are the entity IDs: `time_guardian`, `chronos_warden`,
`clockwork_colossus`, `entropy_keeper`, `temporal_phantom`,
`time_tyrant`.

```toml
[gameplay.bosses.time_guardian]
health_multiplier = 1.0
damage_multiplier = 1.0
```

| Field | Type | Default | Range | Notes |
| --- | --- | --- | --- | --- |
| `health_multiplier` | float | `1.0` | `0.1..=10.0` | Scales the `MAX_HEALTH` attribute. Zero is rejected — a maximum health of 0 kills the entity on spawn. |
| `damage_multiplier` | float | `1.0` | `0.0..=10.0` | Scales the boss's direct damage: the melee `ATTACK_DAMAGE` attribute, area-of-effect and ground-slam abilities, projectiles, and Entropy Keeper's degradation. It does **not** scale status effects a boss applies (Entropy Keeper's Wither and Poison; the Slowness / Mining Fatigue debuffs other bosses apply) — a `MobEffect` amplifier is an integer and cannot express a fractional multiplier, so those continue at full strength even at `0.0`. |

Unscaled base statistics, for reference when picking a multiplier:

| Boss | Max health | Melee damage | Other damage |
| --- | --- | --- | --- |
| Time Guardian | 200 | 10 | AoE 6, Time Blast 4 |
| Chronos Warden | 180 | 9 | Ground slam 2 |
| Clockwork Colossus | 200 | 12 | Ground slam 6, Gear projectile 8 |
| Entropy Keeper | 160 | 10 (Phase 2 Degradation raises this to 16 over 3 stacks; scales with `damage_multiplier`) | Entropy Burst 10 (one-time at 30% HP, not a recurring attack) |
| Temporal Phantom | 150 | 8 | Time Blast 4 |
| Time Tyrant | 500 | 18 | AoE 12 |

Armor, knockback resistance and movement speed are not configurable.
Multipliers also apply to bosses already spawned in an existing save:
the next time the world (or server) reloads, an already-spawned boss's
current health is preserved but its maximum is rescaled. See
[`modpack-integration.md`](modpack-integration.md#retuning-bosses-mid-save)
for the phase-ratio consequence of retuning a boss mid-fight.

---

### `[gameplay.time_distortion]`

Controls the ambient effect on mobs in the Chrono Dawn dimension. The effect
is applied to eligible mobs every tick. Setting `enabled = false` stops new
applications. Players and Chrono Dawn bosses are never affected.

The effect follows the day/night cycle speed from `[gameplay.time_flow]`. The
current speed falls into one of four bands:

| Band | Speed multiplier | Effect |
| --- | --- | --- |
| Slow | below `slow_below` | Slowness, Normal level + 1 (at most V) |
| Normal | `slow_below` to `fast_above` | Slowness at the Normal level |
| Fast | `fast_above` to `very_fast_above` | Slowness, Normal level - 1 (none below I) |
| Very fast | `very_fast_above` and above | Speed at `very_fast_speed_level` |

The Normal level is `normal_slowness_level`, or `enhanced_slowness_level`
after the Eye of Chronos enhancement. A speed equal to a bound belongs to the
higher band. A distant bell sounds for players in the dimension when the speed
enters the Very fast band.

The Flow Gauge block uses the same three bounds for its needle and comparator
signal. It measures the speed itself, so it ignores `link_to_time_flow` and
`very_fast_speed_level`. When `[gameplay.time_flow]` is disabled it shows
Normal at 1.00x.

Mobs in the `chronodawn:time_distortion_immune` entity type tag are not
affected. Mobs in `chronodawn:time_distortion_resistant` take Slowness two
levels weaker and Speed unchanged. Clockwork Sentinel also rejects Slowness
from any other source while it is in the immune tag.

```toml
[gameplay.time_distortion]
enabled = true
normal_slowness_level = 3
enhanced_slowness_level = 4
scope = "hostile_mobs"
link_to_time_flow = true
slow_below = 1.0
fast_above = 3.0
very_fast_above = 4.5
very_fast_speed_level = 1
```

| Field | Type | Default | Range | Notes |
| --- | --- | --- | --- | --- |
| `enabled` | boolean | `true` | n/a | Turns the ambient effect on or off. |
| `normal_slowness_level` | integer | `3` | `1..=5` | Normal band Slowness level before the Eye of Chronos enhancement. |
| `enhanced_slowness_level` | integer | `4` | `1..=5` | Normal band Slowness level after the Eye of Chronos enhancement. |
| `scope` | string | `"hostile_mobs"` | `"hostile_mobs"`, `"all_mobs"` | `all_mobs` also affects passive and friendly mobs, including Speed in the Very fast band. Players and Chrono Dawn bosses remain excluded. |
| `link_to_time_flow` | boolean | `true` | n/a | When `false`, or when `[gameplay.time_flow]` is disabled, the Normal band always applies and no bell sounds. |
| `slow_below` | float | `1.0` | `0.05..=20.0` | Upper bound of the Slow band. |
| `fast_above` | float | `3.0` | `0.05..=20.0` | Lower bound of the Fast band. |
| `very_fast_above` | float | `4.5` | `0.05..=20.0` | Lower bound of the Very fast band. The three bounds must be strictly increasing, otherwise all three revert to their defaults. |
| `very_fast_speed_level` | integer | `1` | `0..=2` | Speed level in the Very fast band. `0` disables the band, so the Fast band applies instead and no bell sounds. |

#### Existing installs

Chrono Dawn writes `chronodawn.toml` once and never rewrites it. A file
created before this change keeps `normal_slowness_level = 4` and
`enhanced_slowness_level = 5`, so mobs stay one level slower than the new
defaults in most Slowness bands (both reach the Slowness V cap in the Slow
band after the Eye of Chronos enhancement). To adopt the new balance, set them
to `3` and `4`.

Existing installs also follow the time-flow bands, including short Speed I
periods while time races. To keep the previous constant effect, set
`link_to_time_flow = false`.

#### Example: remove ambient Slowness

```toml
[gameplay.time_distortion]
enabled = false
```

This does not affect Slowness applied by individual attacks, items, blocks, or
boss abilities. Those mechanics retain their own balance.

#### Example: a constant effect without time-flow bands

```toml
[gameplay.time_distortion]
link_to_time_flow = false
```

With the levels left at 4 and 5, this reproduces the behavior before the
time-flow bands were added.

#### Example: make the Chrono dimension less restrictive

```toml
[gameplay.time_distortion]
normal_slowness_level = 2
enhanced_slowness_level = 3
```

---

### `[gameplay.time_flow]`

Controls the Chrono Dawn dimension's variable day/night cycle speed. While
enabled, the cycle speed randomly picks a new multiplier every
`min_duration_ticks`..`max_duration_ticks` and holds it until the next
change. Setting `enabled = false` locks the cycle at normal (1.0x) speed.

```toml
[gameplay.time_flow]
enabled = true
min_speed = 0.67
max_speed = 5.0
min_duration_ticks = 1200
max_duration_ticks = 6000
```

| Field | Type | Default | Range | Notes |
| --- | --- | --- | --- | --- |
| `enabled` | boolean | `true` | — | Turns the speed variation on or off. |
| `min_speed` | float | `0.67` | `0.05..=20.0` | Slowest multiplier the cycle can pick. Must be `<= max_speed`. |
| `max_speed` | float | `5.0` | `0.05..=20.0` | Fastest multiplier the cycle can pick. Must be `>= min_speed`. |
| `min_duration_ticks` | integer | `1200` | `20..=72000` | Shortest time (in ticks, 20 ticks = 1 second) a chosen speed lasts. Must be `<= max_duration_ticks`. |
| `max_duration_ticks` | integer | `6000` | `20..=72000` | Longest time a chosen speed lasts. Must be `>= min_duration_ticks`. |

#### Example: freeze the cycle at normal speed

```toml
[gameplay.time_flow]
enabled = false
```

#### Example: milder, slower-changing distortion

```toml
[gameplay.time_flow]
min_speed = 0.8
max_speed = 2.0
min_duration_ticks = 3000
max_duration_ticks = 12000
```

---

### `[gameplay.wayside]`

Controls interactive wayside features. Old Sundials generated after this
update grant Speed in daylight (Speed II around noon) and Night Vision at
night when a player right-clicks the gnomon. Lost Adventurer Memorials
generated after this update drop a journal page and a few supplies when a
player steps onto the plate in front of the grave. Time Wells answer a
wish with a small gift. Watchmaker's Camps hold a chest that refills for each
player after they have emptied it. Time Cairns have a dial that a player can turn
for a Cairn Stone of the current hour, and at midnight a turn may summon an
echo that leads to a buried cache. Each player has a separate cooldown for each
sundial, each memorial, each well, each camp and each cairn.

```toml
[gameplay.wayside]
sundial_cooldown_ticks = 24000
sundial_effect_duration_ticks = 3600
memorial_cooldown_ticks = 24000
time_well_cooldown_ticks = 24000
watchmaker_camp_cooldown_ticks = 72000
time_cairn_cooldown_ticks = 24000
time_cairn_echo_chance = 0.2
```

| Field | Type | Default | Range | Notes |
| --- | --- | --- | --- | --- |
| `sundial_cooldown_ticks` | integer | `24000` | `20..=1728000` | Ticks (20 ticks = 1 second) before the same player can use the same sundial again. Counted in game time, so sleeping does not shorten it. |
| `sundial_effect_duration_ticks` | integer | `3600` | `20..=72000` | How long the granted effect lasts. |
| `memorial_cooldown_ticks` | integer | `24000` | `20..=1728000` | Ticks before the same player can pray at the same memorial again. Counted in game time. |
| `time_well_cooldown_ticks` | integer | `24000` | `20..=1728000` | Ticks (20 ticks = 1 second) before the same player can make another wish at the same well. Counted in game time, so sleeping does not shorten it. |
| `watchmaker_camp_cooldown_ticks` | integer | `72000` | `20..=1728000` | Ticks (20 ticks = 1 second) before the camp chest can refill for the same player. It refills only once the player has emptied it. Counted in game time, so sleeping does not shorten it. Has no effect on camps generated while Lootr is installed. |
| `time_cairn_cooldown_ticks` | integer | `24000` | `20..=1728000` | Ticks (20 ticks = 1 second) before the same player can turn the same cairn dial again. Counted in game time, so sleeping does not shorten it. |
| `time_cairn_echo_chance` | float | `0.2` | `0.0..=1.0` | Chance that turning a dial at midnight summons the echo that leads to a buried cache. `0` disables the echo. |

---

### `[gameplay.time_keeper]`

Controls whether a Time Keeper's used trades become available again. The timer
starts with the first purchase, and when it ends all trades of that Time Keeper
restock together. This includes the Time Compasses and the Chronite Shard
buy-back trades. Prices do not change.

```toml
[gameplay.time_keeper]
restock_enabled = true
restock_interval_ticks = 24000
```

| Field | Type | Default | Range | Notes |
| --- | --- | --- | --- | --- |
| `restock_enabled` | boolean | `true` | | When `false`, a trade that has sold out stays sold out forever. |
| `restock_interval_ticks` | integer | `24000` | `20..=1728000` | Ticks (20 ticks = 1 second) from the first purchase until every trade restocks. Counted in game time, so sleeping does not shorten it and time while the area is unloaded counts. |

Time Keepers that sold out before this setting existed start their timer the
first time they are loaded. The restock waits while a player has the trading
screen open. Lowering the interval also shortens a restock that is already
pending. Raising it applies from the next restock.

#### Example: keep trades limited

```toml
[gameplay.time_keeper]
restock_enabled = false
```

---

### `[gameplay.portals]`

Controls the portal progression gate. Both defaults preserve the shipped
experience: the first entry is one-way, and a Portal Stabilizer is required
before a portal can be ignited within Chrono Dawn.

```toml
[gameplay.portals]
one_way_until_stabilized = true
allow_reignition_before_stabilization = false
```

| Field | Type | Default | Notes |
| --- | --- | --- | --- |
| `one_way_until_stabilized` | boolean | `true` | When `true`, entering Chrono Dawn deactivates the departure portal and destroys the arrival portal until the Portal Stabilizer has been used. Set to `false` to keep both portals active for immediate return travel. |
| `allow_reignition_before_stabilization` | boolean | `false` | When `one_way_until_stabilized` is `true`, allows the Time Hourglass to ignite a portal in Chrono Dawn before the Portal Stabilizer is used. Enabling this also suspends the sweep that removes unstable portal blocks, so the crafted portal survives the tick after it is lit. |

#### Example: allow immediate round trips

```toml
[gameplay.portals]
one_way_until_stabilized = false
```

#### Example: retain one-way entry but permit a crafted return portal

```toml
[gameplay.portals]
allow_reignition_before_stabilization = true
```

One-way entry still applies to every trip: travelling back to the Overworld
deactivates the Chrono Dawn portal and destroys the Overworld arrival portal.
The return trip therefore costs one Time Hourglass each time, until the Portal
Stabilizer is used.

---

## Adding more configuration

This file is the canonical reference. As new tunables ship, they will
appear in this document with their default and validation rules.

For modpack creators who want to bundle a `chronodawn.toml` with their pack,
see [`docs/modpack-integration.md`](modpack-integration.md).
