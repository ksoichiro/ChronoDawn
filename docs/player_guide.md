# Chrono Dawn Player Guide

Welcome to **Chrono Dawn**, a mysterious dimension where time stands still! This guide will help you navigate this frozen world, defeat powerful bosses, and claim legendary time-manipulating artifacts.

---

## Table of Contents

1. [Introduction](#introduction)
2. [Installation](#installation)
3. [Getting Started](#getting-started)
4. [Entering Chrono Dawn](#entering-chrono-dawn)
5. [Dimension Features](#dimension-features)
6. [Structures and Exploration](#structures-and-exploration)
7. [Boss Battles](#boss-battles)
8. [Progression Path](#progression-path)
9. [Items and Equipment](#items-and-equipment)
10. [Crafting Recipes](#crafting-recipes)
11. [Tips and Strategies](#tips-and-strategies)
12. [Troubleshooting](#troubleshooting)
13. [FAQ](#faq)

---

## Introduction

### What is Chrono Dawn?

Chrono Dawn is a time-themed dimension mod that adds:
- A new dimension with **11 unique biomes**
- Multiple **challenging boss fights**
- **Time-manipulating items** and equipment
- **Custom portal mechanics**
- Unique blocks, **three wood types**, and resources
- **Ultimate artifacts** with powerful abilities

### Key Features

- **Time Distortion Effect**: Hostile mobs are slowed while you move at normal speed. The effect follows the flow of time, and when time races, mobs briefly become faster instead
- **Independent Portal System**: One-way entry that can be upgraded to bidirectional travel
- **Epic Boss Battles**: Time Guardian, 4 mid-bosses, and Time Tyrant final boss
- **Ultimate Artifacts**: Time-manipulating weapons, armor, and tools
- **Three Wood Types**: Time Wood, Dark Time Wood, Ancient Time Wood

---

## Installation

### Prerequisites

- **Minecraft**: Java Edition 1.21.1, 1.21.2, 1.21.3, 1.21.4, 1.21.5, 1.21.6, 1.21.7, 1.21.8, 1.21.9, 1.21.10, 1.21.11, 26.1.2, 26.2, 26.3, or 26.4 (legacy Minecraft 1.20.1 is also supported)
- **Mod Loader**: Choose ONE of the following:
  - **For 26.3**: Fabric Loader 0.19.5+ with Fabric API 0.161.0+26.3+, OR NeoForge 26.3.0.89+
  - **For 26.4**: Fabric Loader 0.20.1+ with Fabric API 0.169.3+26.4+, OR NeoForge 26.4.0.21-beta+
  - **For 26.2**: Fabric Loader 0.19.5+ with Fabric API 0.160.0+26.2+, OR NeoForge 26.2.0.82+
  - **For 26.1.2**: Fabric Loader 0.19.5+ with Fabric API 0.155.2+26.1.2+, OR NeoForge 26.1.2.103+
  - **For 1.21.11**: Fabric Loader 0.17.3+ with Fabric API 0.141.3+, OR NeoForge 21.11.38-beta+
  - **For 1.21.10**: Fabric Loader 0.17.3+ with Fabric API 0.138.4+, OR NeoForge 21.10.64+
  - **For 1.21.9**: Fabric Loader 0.17.3+ with Fabric API 0.134.1+, OR NeoForge 21.9.16-beta+
  - **For 1.21.8**: Fabric Loader 0.17.3+ with Fabric API 0.129.0+, OR NeoForge 21.8.0-beta+
  - **For 1.21.7**: Fabric Loader 0.17.3+ with Fabric API 0.129.0+, OR NeoForge 21.7.25-beta+
  - **For 1.21.6**: Fabric Loader 0.17.3+ with Fabric API 0.128.2+, OR NeoForge 21.6.20-beta+
  - **For 1.21.5**: Fabric Loader 0.17.3+ with Fabric API 0.121.0+, OR NeoForge 21.5.96+
  - **For 1.21.4**: Fabric Loader 0.17.3+ with Fabric API 0.110.5+, OR NeoForge 21.4.4-beta+
  - **For 1.21.2/1.21.3**: Fabric Loader 0.17.3+ with Fabric API, OR NeoForge 21.2.0-beta+/21.3.0-beta+
  - **For 1.21.1**: Fabric Loader 0.17.3+ with Fabric API 0.116.7+, OR NeoForge 21.1.209+
  - **For 1.20.1** *(legacy)*: Fabric Loader 0.15.11+ with Fabric API 0.92.2+1.20.1, OR Forge 47.3.5+ (NeoForge is not available on 1.20.1; it requires Minecraft 1.20.5+)

### Required Dependencies

Download and install these mods alongside Chrono Dawn:

1. **Architectury API** - Required for both loaders
   - Version 22.0.4+ for Minecraft 26.3
   - Version 23.1.2+ for Minecraft 26.4
   - Version 21.1.9+ for Minecraft 26.2
   - Version 20.0.12+ for Minecraft 26.1.2
   - Version 19.0.1+ for Minecraft 1.21.11
   - Version 18.0.8+ for Minecraft 1.21.10
   - Version 18.0.3+ for Minecraft 1.21.9
   - Version 17.0.8+ for Minecraft 1.21.7/1.21.8
   - Version 17.0.6+ for Minecraft 1.21.6
   - Version 16.1.4+ for Minecraft 1.21.5
   - Version 15.0.1+ for Minecraft 1.21.4
   - Version 14.0.4+ for Minecraft 1.21.2/1.21.3
   - Version 13.0.8+ for Minecraft 1.21.1
   - Version 9.2.14+ for Minecraft 1.20.1 (legacy)
   - [CurseForge](https://www.curseforge.com/minecraft/mc-mods/architectury-api)
   - [Modrinth](https://modrinth.com/mod/architectury-api)

### Installation Steps

1. Install a supported Minecraft version (1.21.1 through 1.21.11, 26.1.2, 26.2, 26.3, or 26.4, plus legacy 1.20.1)
2. Install your chosen mod loader (Fabric or NeoForge — or, for legacy Minecraft 1.20.1, Fabric or Forge)
3. Download required dependencies:
   - **Architectury API** (required for both loaders)
4. Download **Chrono Dawn Mod** for your Minecraft version and loader. Files are named `chronodawn-<mod version>+<Minecraft version>-<loader>.jar`, for example:
   - `chronodawn-0.17.1+1.21.1-neoforge.jar` for NeoForge (1.21.1)
   - `chronodawn-0.17.1+1.21.1-fabric.jar` for Fabric (1.21.1)
   - `chronodawn-0.17.1+1.20.1-forge.jar` for Forge (1.20.1, legacy)
5. Place all JAR files in your `.minecraft/mods/` folder
6. Launch Minecraft with your chosen mod loader profile
7. Verify "Chrono Dawn" appears in the mod list

---

## Getting Started

### Step 1: Find Ancient Ruins

Ancient Ruins generate naturally in the **Overworld**. These structures contain:
- **Loot chests** with "Time Hourglass Blueprint" and other resources
- **Clockstone Ore** - Mine with an iron pickaxe or better
- First clues about Chrono Dawn dimension

**How to find Ancient Ruins**:
- The reliable route: mine Chronite Ore (any biome, ordinary stone and deepslate, stone pickaxe), craft a Time Compass from a compass, a clock, and Chronite Shards, and use it in the Overworld. It locks onto the nearest Ancient Ruins and reports direction and distance.
- By exploration: ruins generate only in taiga biomes and dark forests, on the surface. They are rare, and forest canopy hides them, so look from high ground.
- Use `/locate structure chronodawn:ancient_ruins` (if cheats enabled)
- If ruins are still too sparse for your taste, lower `spacing` under `[world.structures.ancient_ruins]` in `config/chronodawn.toml`. See the Configuration Guide.

### Step 2: Unlock the Time Hourglass Recipe

1. Open chests in Ancient Ruins
2. Find the **"Time Hourglass Blueprint"** (Knowledge Book)
3. Right-click the blueprint to unlock the recipe

### Step 3: Gather Materials and Build

1. Mine **Clockstone Ore** in Ancient Ruins with an iron pickaxe. Each ore drops 3-4 **Clockstone** (more with Fortune)
2. If you mine it with Silk Touch, smelt the ore block to get Clockstone
3. Gather other materials needed (check your Recipe Book)
4. Craft **Time Hourglass** and **Clockstone Blocks** for the portal frame
5. Build a portal frame (minimum 4×5, same as Nether portals)

**Tip**: Minimum portal needs at least 90 Clockstone (10 Clockstone Blocks × 9 Clockstone each)

**Important**: The Time Hourglass is consumed on use, so craft extras for multiple portals!

---

## Entering Chrono Dawn

### Building a Portal Frame

Build a portal frame using **Clockstone Blocks** (crafted from 9 Clockstone each).

**Portal Size**:
- **Minimum**: 4 blocks wide × 5 blocks tall (inner space: 2×3) - requires 10 Clockstone Blocks
- **Maximum**: 23×23 blocks

**How to Build**:
1. Create a rectangular frame (same as Nether portals - corners optional)
2. The frame must be hollow inside
3. Frame must be a complete rectangle (no gaps)

**Example (minimum 4×5 frame)**:
```
 CC
C  C
C  C
C  C
 CC
```
C = Clockstone Block (corners are optional, like Nether portals)

**Crafting Clockstone Block (Shaped 3×3)**:
- 9x Clockstone (fill entire 3×3 crafting grid)

### Activating the Portal

1. Right-click the portal frame with the **Time Hourglass**
2. The portal activates with an orange/gold glow
3. Walk through to enter Chrono Dawn

Once stabilized, a Chrono Dawn portal transports mobs and dropped items like a
Nether portal. Non-player entities cannot use the initial one-way portal, which
prevents a stray mob or item from consuming it before you enter Chrono Dawn.

**⚠️ CRITICAL WARNING**: The portal becomes **one-way** after you enter! You cannot return until you find the **Portal Stabilizer**!

**Preparation Checklist** (before entering):
- [ ] Full armor and weapons
- [ ] Food and healing items
- [ ] Building blocks (for emergencies)
- [ ] Bed (to set respawn point in Overworld)
- [ ] Tools (pickaxe, axe, shovel)
- [ ] Torch or light sources

---

## Dimension Features

### Time Distortion Effect

Hostile mobs in Chrono Dawn are slowed by distorted time, while you move at normal speed. With default settings they usually have **Slowness III**. When time flows slowly they are slowed more, and when it speeds up they are slowed less. When time races, the distortion flips and mobs get **Speed I**. A distant bell, a racing sky, and swirling particles around mobs are the signs. Some creatures resist the distortion, and Clockwork Sentinel ignores it. After the Eye of Chronos enhancement, every Slowness band becomes one level stronger.

Bosses and the Clockwork Sentinel are immune.

**Benefits**:
- Safer exploration
- Easier combat
- Time to strategize during fights

**Note**: Passive animals are not affected by Time Distortion.

### Flow Gauge

The **Flow Gauge** shows how fast time flows in Chrono Dawn right now. Craft it early from **4 Clockstone** around **1 Time Crystal** (Clockstone in the four side slots, the crystal in the center).

| Needle | Flow | Default speed | Comparator signal |
| --- | --- | --- | --- |
| Hanging down, gray | Not in Chrono Dawn | none | 0 |
| Far left, blue | Slow | below 1x | 3 |
| Upper left, green | Normal | 1x to 3x | 7 |
| Upper right, orange | Fast | 3x to 4.5x | 11 |
| Far right, red | Very Fast | 4.5x and above | 15 |

- Right-click it to read the exact speed, for example "Time flow: 2.35x (Normal)".
- Put a comparator next to it to drive redstone, such as an alarm that rings when time races.
- The needle and the signal follow a change of the flow within about a second.
- If time flow is turned off in the config, the gauge shows Normal at 1.00x.

### Biomes

Chrono Dawn contains **11 unique biomes**:

1. **Chrono Dawn Forest** - Dense with Time Wood trees, moderate difficulty
2. **Chrono Dawn Plains** - Open flatlands with scattered Time Wood trees, worn dirt trails, low **Dawnstone** outcrops, and crumbling walls of mossy cobblestone
3. **Chrono Dawn Desert** - Sandy terrain covered in pale-blue **Temporal Sand** and **Temporal Sandstone**
4. **Chrono Dawn Mountain** - High peaks and steep cliffs of Temporal Stone mottled with cobblestone, moss, and **Duskstone**
5. **Chrono Dawn Ocean** - Deep waters
6. **Chrono Dawn Snowy** - Frozen landscape with **Frozen Time Ice**, restricted to colder regions
7. **Chrono Dawn Swamp** - Murky shallow ponds, mud patches, and unique vegetation
8. **Chrono Dawn Dark Forest** - Dense with **Dark Time Wood** trees
9. **Chrono Dawn Ancient Forest** - Contains **Ancient Time Wood** trees
10. **Chrono Dawn Prairies** - Open grasslands
11. **Faded Plains** - A withered wasteland at the edge of the desert, where sun-bleached grass clings to cracked soil and bare snags stand in silence

Biome distribution changes apply to newly generated chunks. Existing terrain keeps its biomes, so the transition to new chunks may be visible.

### Sky and Atmosphere

- **Gray-purple skies** creating a mysterious atmosphere
- **Variable day/night cycle** - time flows at randomly changing speeds (0.67x to 5x normal speed)
- Time distortion creates unpredictable passage of time (day may last 2-15 minutes)
- Unique ambient lighting

### Wood Types

Harvest three unique wood types:

#### Time Wood (Chrono Dawn Forest)
- Yellow-olive wood with unique texture
- Full block set (logs, planks, stairs, slabs, fences, doors, trapdoors, buttons, pressure plates)
- Saplings for renewable tree farming
- Boats and chest boats

#### Dark Time Wood (Chrono Dawn Dark Forest)
- Darker variant of Time Wood
- Same full block set as Time Wood

#### Ancient Time Wood (Chrono Dawn Ancient Forest)
- Ancient variant of Time Wood
- Same full block set as Time Wood

Time Wood and Dark Time Wood leaves shed slow falling leaves. Ancient Time Wood leaves drift upward instead. At night, Dark Time Wood leaves also let fall glowing petals.

### Chrono Bloom

**Chrono Bloom** is a flower that follows the time of day. It is closed at night, opens at dawn, stays fully open through the day, and closes again at dusk. It opens and closes with the time of the dimension it is in. Meadows of Chrono Bloom grow in Chrono Dawn Prairies.

- Bonemeal on a Chrono Bloom drops one more Chrono Bloom
- Bonemeal on Temporal Grass in Chrono Dawn Prairies can grow a new Chrono Bloom
- Craft it into yellow dye
- Plant it in a flower pot. The potted flower also opens and closes

### Cave Decoration

Caves throughout the Chrono Dawn dimension contain **Temporal Stalactites** and **Temporal Stalagmites** — decorative pointed blocks themed on Temporal Stone. Stalactites hang from cave ceilings, stalagmites rise from cave floors. Both come in two sizes (`tip` and `frustum`); worldgen may place a single tip or stack a frustum + tip pair for a length-2 formation. Mine with a stone-tier (or higher) pickaxe — `tip` blocks self-drop, `frustum` blocks drop the matching tip so you always pick up something usable.

Watch your step around stalagmite tips: landing on an upward-facing tip deals enhanced fall damage, the same as vanilla `pointed_dripstone`. Breaking the root of a column also cascades — knocking out the stalactite attached to the ceiling drops every dripstone block hanging below it, and breaking the stalagmite attached to the floor drops every dripstone block stacked above it.

These blocks generate exclusively in the Chrono Dawn dimension; vanilla `pointed_dripstone` and Dripstone Caves are unaffected.

Small **Temporal Moss Grottos** can also appear on cave floors throughout Chrono Dawn. These patches contain Temporal Moss and occasional Timeless Mushrooms. Temporal Moss spreads only onto natural blocks with a face exposed to air, so it remains on visible cave and surface terrain instead of consuming enclosed stone.

Rarer **Glowing Pools** form in cave floor hollows. These shallow pools are edged with Temporal Moss and hold submerged Lumen Polyps, whose light makes them visible from across a dark cave.

### Aquatic Plants

The water of the Chrono Dawn ocean grows **Temporal Kelp**, **Temporal Seagrass**, and **Tall Temporal Seagrass**, and the seagrass also grows in the rivers, lakes, and ponds of every land biome — pale-cyan, frozen-time variants of vanilla aquatic plants. Vanilla `kelp` and `seagrass` no longer generate in newly created Chrono Dawn chunks (existing chunks keep whatever they already have).

- **Temporal Kelp** grows in columns 1–25 blocks tall from the ocean floor. The head block is climbable like vanilla kelp, and bone meal grows the column upward. Shears or any tool drops the kelp item.
- **Temporal Seagrass** scatters across the ocean floor and inland waterbeds as 1-block plants. Drop with shears. Apply bone meal to a short Temporal Seagrass to grow it into Tall Temporal Seagrass.
- **Tall Temporal Seagrass** is the 2-block-tall variant. Shears on the lower half drop 2 Temporal Seagrass items; silk touch yields the tall block itself.
- Temporal Seagrass is registered as turtle food, so wild turtles will accept it as breeding bait the same way they accept vanilla seagrass.
- **Lumen Polyp** grows on newly generated Chrono Dawn ocean floors and in Glowing Pools as a 1–4 cluster underwater light source. Bone meal grows a cluster by one (up to 4) on any block, not only on coral blocks.
- **Dawn / Dusk / Twilight / Eternal Chrono Coral** are decorative, single-block aquatic plants that add Time Wood colors to newly generated Chrono Dawn ocean floors. They do not emit light and drop only when harvested with shears.

#### Dried Temporal Kelp (food)

Smelt Temporal Kelp into **Dried Temporal Kelp**:

| Method | Cooking time | Notes |
|---|---|---|
| Smoker | 5 seconds | Fastest |
| Furnace | 10 seconds | Standard |
| Campfire | 30 seconds | Auto-cooks; no fuel needed once lit |

Dried Temporal Kelp restores 1 hunger point with 0.6 saturation modifier — identical nutrition to vanilla dried kelp — and shares the fast eat animation (about 0.86 seconds per bite, half the speed of regular food). Useful as quick emergency food when farming or exploring.

### Friendly Wildlife

Chrono Dawn hosts several friendly and neutral mobs unique to the dimension. These spawn alongside the hostile residents and provide renewable food and resources:

- **Chrono Bovine** — cow-equivalent. Drops **Chrono Bovine Meat** (raw), which smelts / smokes / campfire-cooks into Cooked Chrono Bovine Meat. The cooking recipe unlocks when you first pick up Chrono Bovine Meat.
- **Chrono Ursid** — polar-bear-equivalent neutral mob. Same size and behavior as a vanilla polar bear; provoke at your own risk.
- **Temporal Caprid** — goat-equivalent. Pairs naturally with the mountainous biomes.
- **Timebound Rabbit** — small wildlife that grazes in Plains, Prairies, and the new Faded Plains biome.
- **Pulse Hog** is a passive boar-like animal. It flees when hurt and can be bred with carrots, potatoes, beetroot, or Temporal Root.
- **Secondwing Fowl** — chicken-based mob; same egg/feather mechanics as vanilla chicken.

Underwater you'll also encounter the friendly **Chrono Turtle** and the harvestable **Glide Fish**. Both live in any open-sky water at least two blocks deep, so inland rivers and ponds have them too.

### Hostile Creatures

Chrono Dawn replaces the vanilla hostile mobs with its own residents:

| Mob | Replaces / role | Notes |
|---|---|---|
| **Epoch Husk** | Zombie | Time-worn undead |
| **Secondhand Archer** | Skeleton | Can drop Ancient Gears |
| **Paradox Crawler** | Spider | Spider-like predator |
| **Moment Creeper** | Creeper | Explosive time anomaly |
| **Timeline Strider** | Enderman | Can drop Time Crystals |
| **Forgotten Minute** | Flying mob | Can drop Time Crystals |
| **Chronal Leech** | Hostile | Small time-themed pest |
| **Temporal Wraith** | Hostile | Its hits apply Slowness II for 10 seconds. Drops Clockstone |
| **Floq** | Hostile, slime-like | Spawns in the dark. Drops slime balls and sometimes Clockstone |
| **Clockwork Sentinel** | Hostile construct | 30 HP, armored, and immune to Time Distortion, so it moves at full speed. Drops an Ancient Gear and sometimes Enhanced Clockstone |
| **Hourglass Golem** | Rare, neutral until provoked | 80 HP and 12 attack damage. It attacks if you stare at it or hit it, and teleports up to 16 blocks away each time it is hurt. Drops 1-3 Time Hourglasses |

### Time Keeper

The **Time Keeper** is a peaceful trader. Two of them live in the Time Keeper Village (see below), and more wander the forests, plains, and prairies. They flee from monsters and do not despawn. Used trades restock together one Minecraft day (20 minutes) after the first purchase, so a sold-out trade becomes available again for you and for other players. Sleeping does not shorten the wait. Server owners can change the interval or turn restocking off in the [configuration](configuration.md#gameplaytime_keeper).

| You give | You get |
|---|---|
| 16 Clockstone | 4 Glowstone Dust |
| 8 Clockstone | 3 Fruit of Time |
| 4 Fruit of Time | 8 String |
| 1 Enhanced Clockstone + 16 Clockstone | 1 Ender Pearl |
| 2 Enhanced Clockstone | 4 Time Wood Saplings |
| 12 Clockstone + 4-6 Time Crystals | A Time Compass for the Desert Clock Tower, Phantom Catacombs, Guardian Vault, Clockwork Depths, Entropy Crypt, or Sentinel Outpost |
| 16 Clockstone + 8 Time Crystals | A Time Compass for the Master Clock |
| 8 Clockstone | 4 Clockwork Cookies |
| 12 Chronite Shards | 1 Emerald |
| 8 Chronite Shards | 1 Clockstone |

Right-click a purchased Time Compass to search for its structure. Compass trades for structures disabled in the config are not offered.

---

## Structures and Exploration

### Small Ambient Structures (Chrono Dawn)

Seven small NBT-defined micro-structures scatter across the Chrono Dawn biomes. They have no boss content but tell ambient lore about the frozen dimension, and a few of them reward a visit:

- **Watchmaker's Camp**: a small tent with a Watchmaker's Chest under it. The watchmaker is long gone, but their clockwork keeps turning the camp's time back. In newly generated chunks, each player gets their own contents: Entropy Crystal, Dark Time Wood, Time Crystal, rarely Enhanced Clockstone, an Ancient Gear or a Dark or Ancient Time Wood sapling, plus a few supplies such as ingots, a Clock or a Clockwork Cookie. Once you have emptied the chest, it refills for you after about three Minecraft days by default, and a chest you left partly full never refills. Items cannot be stored in it, and breaking it drops a plain chest and whatever is still inside for you. The wait is configurable. Modpack authors: with Lootr installed the chest follows Lootr's rules, and adding `chronodawn:chests/watchmaker_camp` to Lootr's `refresh_loot_tables` makes it refill. Lootr's `refresh_value` sets the wait in ticks. Lootr's refresh does not follow Chrono Dawn's rule of refilling only once the chest is empty, and the wait setting above has no effect on it.
- **Hourglass Monolith** — a single-block monument that breaks up open biomes.
- **Old Sundial** — a flat brick ring marking long-abandoned timekeeping. In newly generated chunks its post can be right-clicked for a three-minute blessing: Speed in daylight, Speed II around noon, or Night Vision at night. Each player can use each sundial about once every 20 minutes of game time by default, and breaking the post drops Iron Bars. The cooldown and effect length are configurable.
- **Lost Adventurer Memorial**: a small grave with a headstone, with a snowy variant in the Snowy biome. In newly generated chunks, stepping onto the plate in front of the grave answers a prayer: light falls from above and leaves one of six Faded Journal Pages plus a little bread, arrows or torches. Each player can pray at each memorial about once every 20 minutes of game time by default. Read the pages in order for the adventurer's story, and collect all six for an advancement. Craft the six pages with a book into the Lost Adventurer's Journal for the ending. Holding the journal in either hand while praying replaces the page with a small offering of Clockstone, Raw Temporal Amber or cooked food, and the journal is never used up.
- **Time Cairn**: a small rock pile topped with a Clockwork Dial. In newly generated chunks the dial is a Time Cairn Dial, and right-clicking it turns it and drops a Cairn Stone for the current hour: a Dawn Stone, Noon Stone, Dusk Stone or Midnight Stone. The day is split into four equal quarters centered on sunrise, noon, sunset and midnight, so a long walk collects different stones. Each player can turn each cairn about once per Minecraft day of game time by default, and the message tells you how long to wait. Craft the four stones, shapeless and small enough for the 2x2 inventory grid, into a Cairn Keystone, and collect all four stones for the "A Full Day" advancement. Right-click a cairn dial while holding the keystone in either hand and the cairn takes it and gives a reward: usually Time Crystal or Clockstone, sometimes Entropy Crystal, rarely Enhanced Clockstone or an Ancient Gear, plus a few supplies such as a Clockwork Cookie, Baked Temporal Root or torches. Setting a keystone has no cooldown of its own. At midnight, turning the dial rarely wakes a traveler's echo: a column of soul particles rises from the cairn and walks 16 to 24 blocks away to a block of coarse dirt (Coarse Temporal Dirt, or Temporal Gravel on sand). Dig one block down to find a chest the echo buried. The chest is placed the moment the echo appears, so nothing is lost if you lose sight of it. It holds Entropy Crystal, Enhanced Clockstone, an Ancient Gear or Time Crystal, rarely a Dark or Ancient Time Wood sapling, plus a traveler's odds and ends such as a Clock, a Compass, a Dawn or Dusk Lantern or Clockwork Cookies. Breaking the dial drops a plain Clockwork Dial, and a Clockwork Dial you place yourself does nothing. Cairns that were already generated are unchanged. The cooldown and the echo chance are configurable, and setting the echo chance to 0 turns the echo off.
- **Time Well**: a shallow stone well that now holds water. In newly generated chunks, drop one of Time Wheat, Time Bread, Chrono Melon Slice, Raw Temporal Amber, Clockstone or Time Crystal into the water and the well glows, then exchanges one of them for a slightly better item, with a small chance of something rarer. The well also accepts Cairn Stones, so a duplicate can be traded for a Clockstone or, rarely, one of the other three stones. The rest of the stack and anything the well does not accept rises back out, so nothing is lost. Each player can make a wish at each well about once every 20 minutes of game time by default. Breaking the Time Well Stone drops Mossy Temporal Cobblestone. The cooldown is configurable.
- **Upside-Down Tree** — a tree growing roots-up, hinting at the dimension's broken physics.

These structures generate exclusively in the Chrono Dawn dimension. They share the surface noise budget with bigger structures, so you'll encounter them often while exploring on foot.

### Time Keeper Village (Chrono Dawn)

The first time a player enters Chrono Dawn, a small village is placed on flat ground near the arrival point (usually 32-64 blocks away). It holds two Time Keepers and loot chests. Each world gets one.

---

### Forgotten Library (Chrono Dawn)

**Purpose**: Contains the **Portal Stabilizer Blueprint**, which unlocks the recipe

**Location**: Various biomes in Chrono Dawn

**What to Find**:
- Portal Stabilizer Blueprint (in chests), which unlocks the recipe
- Loot chests with rare materials
- Books and lore

**Why It's Important**: The Portal Stabilizer allows bidirectional travel, enabling you to return to the Overworld!

**How to find**:
- Explore Chrono Dawn dimension systematically
- Look for distinctive ancient library architecture
- Use `/locate structure chronodawn:forgotten_library` (if cheats enabled)

---

### Desert Clock Tower (Chrono Dawn)

**Purpose**: Source of **Enhanced Clockstone** and **Time Guardian** mini-boss

**Location**: Various biomes in Chrono Dawn (spawns in most biomes except Ocean)

**Features**:
- **5-floor tower** structure
- **Clock Tower Teleporter** blocks (teleport between floors)
- **Time Guardian** mini-boss on the 5th floor
- Loot chests throughout the tower

**How Teleporters Work**:
- Hold right-click for **3 seconds** to charge
- **UP direction**: 4th floor → 5th floor (boss room)
- **DOWN direction**: 5th floor → 4th floor (appears after defeating Time Guardian)

**Loot**:
- **Enhanced Clockstone** (from boss or chests) - used for advanced gear and artifacts
- **Key to Master Clock** (from Time Guardian boss) - unlocks Master Clock dungeon
- Time Crystals
- Other valuable items

**Tips**:
- Explore all floors for loot
- Practice with teleporters before boss fight
- Bring food and healing items for boss battle

---

### Guardian Vault (Chrono Dawn)

**Boss**: **Chronos Warden**

**Structure Type**: Underground dungeon

**Location**: Various biomes in Chrono Dawn

**Features**:
- Stone-themed architecture
- Boss room with pillars
- Loot chests

**Drops**:
- **Guardian Stone** (required for Chrono Aegis)
- Enhanced Clockstone
- Experience and loot

**Tips**:
- Use pillars for cover during boss fight
- Bring armor with high defense

---

### Clockwork Depths (Chrono Dawn)

**Boss**: **Clockwork Colossus**

**Structure Type**: Underground mechanical dungeon

**Location**: Various biomes in Chrono Dawn

**Features**:
- Clockwork-themed design
- Mechanical decorations
- Boss room with gears

**Drops**:
- **Colossus Gear** (required for Chrono Aegis)
- Clockwork-themed items
- Experience and loot

**Tips**:
- Expect a one-time heal around 40% HP and push through it
- Keep your distance during Overcharge (the boss moves faster)

---

### Phantom Catacombs (Chrono Dawn)

**Boss**: **Temporal Phantom**

**Structure Type**: Multi-level maze dungeon

**Location**: Various biomes in Chrono Dawn

**Features**:
- **Complex maze layout** with multiple paths
- Boss spawns when entering the boss room
- Spectral-themed decoration

**Navigation**:
1. Enter the catacombs
2. Navigate the maze (use torches or blocks to mark paths)
3. Explore to find the boss room
4. Prepare before entering boss room (boss spawns on entry)

**Drops**:
- **Phantom Essence** (required for Chrono Aegis)
- Spectral loot
- Experience and items

**Tips**:
- Bring materials to mark paths (avoid getting lost)
- Boss spawns immediately on room entry - be ready!
- Focus on the real phantom (clones have less health)

---

### Entropy Crypt (Chrono Dawn)

**Boss**: **Entropy Keeper**

**Structure Type**: Underground crypt

**Location**: Various biomes in Chrono Dawn

**Features**:
- Decay-themed design
- Special trapdoor mechanism that triggers boss spawn
- Dark, eerie atmosphere

**Triggering the Boss**:
- Activate a specific trapdoor in the structure
- Boss spawns immediately

**Drops**:
- **Entropy Core** (required for Chrono Aegis)
- Decay-themed loot
- Experience and items

**Tips**:
- Bring milk buckets to remove Wither effect
- Keep distance to minimize Decay Aura exposure
- Use ranged attacks when possible

---

### Sentinel Outpost (Chrono Dawn)

**Structure Type**: Optional side trip (no boss, nothing in the main progression depends on it)

**Location**: The surface of any Chrono Dawn biome except the oceans

**What it is**: A tall white rocket standing on a round landing pad, with a hall in its base, stairs up through four decks to a chamber under the nose, and four boosters on swept fins around it. It looks like something that landed from far outside Chrono Dawn, unlike the old factory of the Clockwork Depths.

**Features**:
- Four docking bays under the boosters and one spawner in the hall keep sending out **Clockwork Sentinels**, with a few Epoch Husks and Secondhand Archers mixed in
- Each of the four decks on the way up has a Clockwork Sentinel spawner too
- Sentinels are the only regular mobs that Time Distortion cannot slow
- Each of the two chests in the chamber at the top always holds 2-3 Enhanced Clockstone and 1-2 Ancient Gears, along with Clockstone, Time Crystals and other supplies
- Sentinels from the spawners drop Ancient Gears and Enhanced Clockstone less often than those in the open

**Tips**:
- Break the spawners to stop the stream of mobs. Each one is encased in Reversing Time Sandstone, which restores itself 3 seconds after it is broken, so dig through to the spawner quickly
- Fight on the pad, where you can see all four bays
- A Time Keeper sells a Time Compass for it

---

### Master Clock (Chrono Dawn)

**Boss**: **Time Tyrant** (Final Boss)

**Structure Type**: Final dungeon

**Requirements**:
- **Key to Master Clock** (dropped by Time Guardian in Desert Clock Tower)
- **3 Ancient Gears** (dropped by Clockwork Sentinels and Secondhand Archers, found in chests, or crafted)

**Location**: Various biomes in Chrono Dawn

**Features**:
- Multi-level structure
- **Protected boss room** with special walls (cannot be broken)
- Time Tyrant spawns at the center
- Multiple rooms and traps

**Accessing the Dungeon**:
1. Obtain Key to Master Clock from Time Guardian
2. Locate Master Clock structure
3. Open the entrance door with the key
4. Navigate through the dungeon to the boss room
5. Open the boss room door with the key and 3 Ancient Gears in your inventory (the gears are not consumed)

**Drops**:
- **Eye of Chronos**
- **Fragments of Stasis Core** (4-6, more with Looting, used to craft ultimate artifacts)
- Rare loot and experience

**Tips**:
- **HIGHLY RECOMMENDED**: Craft Chrono Aegis first (from 4 mid-boss drops)
- Bring your best gear, food, and potions
- Fight is very difficult without Chrono Aegis
- Prepare for phase transitions at 66% HP and 33% HP

---

## Boss Battles

### Time Guardian (Mini-Boss)

**Location**: Desert Clock Tower (5th floor)

**Abilities**:
- **Temporal Slash**: Quick melee attack
- **Time Warp**: Teleports short distances around the arena

**Drops**:
- **Key to Master Clock** (unlocks Master Clock dungeon) - **Essential Item**
- **Enhanced Clockstone**
- Experience points

**Strategy**:
- Use hit-and-run tactics
- Bosses are immune to Time Distortion, so expect them at full speed
- Watch for teleportation patterns
- Bring ranged weapons for when boss teleports away
- Bring healing potions and food

**Difficulty**: ★★☆☆☆ (Moderate)

---

### Mid-Bosses (Chrono Aegis Materials)

These four bosses must be defeated to craft the **Chrono Aegis** activated buff artifact, which provides significant advantages against the Time Tyrant when used before the fight.

#### Chronos Warden

**Location**: Guardian Vault

**Abilities**:
- **Stone Stance**: Enters defensive stance reducing incoming damage for 5 seconds
- **Ground Slam**: Area-of-effect knockback attack

**Drops**:
- **Guardian Stone** (1/4 Chrono Aegis material) - **Essential for Chrono Aegis**

**Strategy**:
- Don't attack during Stone Stance (reduced damage)
- Keep distance to avoid Ground Slam knockback
- Use vault's pillars for cover
- Sustained damage over time

**Difficulty**: ★★★☆☆ (Moderate-Hard)

---

#### Clockwork Colossus

**Location**: Clockwork Depths

**Abilities**:
- **Overcharge**: Below 50% HP, gains Speed II for the rest of the fight
- **Repair Protocol**: Once, when HP drops to about 40%, recovers 15% of its max HP
- **Gear Throw**: Ranged projectile attack

**Drops**:
- **Colossus Gear** (1/4 Chrono Aegis material) - **Essential for Chrono Aegis**

**Strategy**:
- Expect the one-time Repair Protocol heal at about 40% HP and push through it
- Keep your distance during Overcharge (the boss moves faster)
- Dodge gear projectiles
- Deal burst damage during vulnerable moments

**Difficulty**: ★★★☆☆ (Moderate-Hard)

---

#### Temporal Phantom

**Location**: Phantom Catacombs (boss room)

**Abilities**:
- **Phase Shift**: Has a 30% chance to dodge a melee hit, then goes semi-transparent for 2 seconds (5 second cooldown). It is not invulnerable: the next hit still lands
- **Spectral Strike**: Ranged projectile attack that applies Slowness and Mining Fatigue
- **Blink Strike** (below 50% HP): Teleports behind you and attacks (12 second cooldown)

**Drops**:
- **Phantom Essence** (1/4 Chrono Aegis material) - **Essential for Chrono Aegis**

**Strategy**:
- Navigate the maze to find the boss room
- Boss spawns when you enter the boss room - be prepared!
- A dodged hit is not wasted time: keep attacking, since Phase Shift only avoids one hit at a time
- Dodge Spectral Strike projectiles
- Below 50% HP, expect it to teleport behind you and turn around quickly

**Difficulty**: ★★★★☆ (Hard)

---

#### Entropy Keeper

**Location**: Entropy Crypt

**Abilities**:
- **Decay Aura**: Applies Wither effect to nearby players (constant damage over time)
- **Entropy Burst**: Instant explosion (6-block radius, 10 damage, Wither II for 10 seconds) when HP first drops to 30%. It fires only once in singleplayer and can repeat every 60 seconds in multiplayer

**Drops**:
- **Entropy Core** (1/4 Chrono Aegis material) - **Essential for Chrono Aegis**

**Strategy**:
- Bring multiple milk buckets to remove Wither effect
- Keep distance to minimize Decay Aura exposure
- Get out of the 6-block radius before HP reaches 30%, since Entropy Burst has no warning
- Use ranged attacks to minimize time in aura range
- Retreat to heal and drink milk when necessary

**Difficulty**: ★★★☆☆ (Moderate-Hard)

---

### Time Tyrant (Final Boss)

**Location**: Master Clock dungeon

**Requirements**:
- **Key to Master Clock** (from Time Guardian) and **3 Ancient Gears**
- **Recommended**: **Chrono Aegis** activated buff artifact (crafted from 4 mid-boss drops; right-click before the fight)

**Abilities**:

**Phase 1 (100%-66% HP)**:
- **Time Stop**: Applies Slowness V for 3 seconds to a player within 4 blocks (5 second cooldown)

**Phase 2 (66%-33% HP)**:
- Keeps Time Stop
- **Teleport**: Teleports 2 to 4 blocks away from you at a random angle (5 second cooldown)
- **Time Acceleration**: Gives itself Speed II

**Phase 3 (Below 33% HP)**:
- Keeps Time Stop, Teleport and Time Acceleration
- **AoE**: Hits every player within 5 blocks with damage, Slowness III and Mining Fatigue II for 5 seconds (6 second cooldown)
- **Time Reversal**: Once, at about 20% HP, recovers 10% of its max HP
- Arrows and other projectiles deal 70% less damage to it, so melee is the main way to win

**Drops**:
- **Eye of Chronos** - Enhances time distortion
- **Fragments of Stasis Core** (4-6, more with Looting, used to craft ultimate artifacts)
- Rare loot and experience points

**Strategy**:

**Without Chrono Aegis** (Very Difficult):
- Bring lots of healing items (Golden Apples, potions)
- Stay out of melee range to avoid Time Stop, and leave the 5-block radius before the Phase 3 AoE
- Use cover when available
- Be prepared to retreat and heal frequently
- Phase 2 and especially Phase 3 are extremely challenging
- **Not recommended** - fight is very hard!

**With Chrono Aegis** (Recommended):
- **Time Stop Resistance**: Time Stop applies Slowness II instead of Slowness V
- **Dimensional Anchor**: After the boss teleports, it cannot teleport again for 3 seconds
- **Temporal Shield**: Halves the damage of the Phase 3 AoE
- **Time Reversal Disruption**: Time Reversal heals 5% instead of 10%
- **Clarity**: Immune to negative time effects
- Makes fight significantly easier!

**Phase Transitions**:
- **At 66% HP**: Boss enters Phase 2, gains Teleport and Time Acceleration
- **At 33% HP**: Boss enters Phase 3, gains the AoE and Time Reversal
- Save healing items for later phases
- Be ready for increasingly difficult attacks

**Difficulty**:
- **Without Chrono Aegis**: ★★★★★ (Extremely Hard)
- **With Chrono Aegis**: ★★★☆☆ (Moderate-Hard)

**Motion Sickness Note**: Slowness effects from Time Tyrant's attacks narrow the game's FOV (a vanilla Minecraft behavior tied to movement speed), which can feel jarring during a fight with frequent Slowness applications. If this causes discomfort, disable **FOV Effects** in Minecraft's video/accessibility settings.

---

## Progression Path

### Early Game

1. **Find Ancient Ruins** in the Overworld
2. **Open chests** to find "Time Hourglass Blueprint" and unlock the recipe
3. **Mine Clockstone Ore** and gather materials (check Recipe Book for requirements)
4. **Craft Time Hourglass** and **Clockstone Blocks**
5. **Build portal frame** (minimum 4×5)
6. **Prepare supplies** (food, armor, weapons, bed, tools)
7. **Activate portal** with Time Hourglass
8. **Enter Chrono Dawn** (one-way!)

### Mid Game

9. **Explore Chrono Dawn** to find Forgotten Library
10. **Unlock the Portal Stabilizer recipe** with the Blueprint from Forgotten Library
11. **Craft Portal Stabilizer** (Clockstone, a Clockstone Block, Fruit of Time, and 2 Time Hourglasses)
12. **Stabilize your portal** for bidirectional travel
13. **Locate Desert Clock Tower** (spawns in various biomes)
14. **Defeat Time Guardian** to obtain Enhanced Clockstone and Key to Master Clock

### Late Game (Mid-Bosses)

15. **Defeat 4 mid-bosses** in any order:
    - Chronos Warden (Guardian Vault) → Guardian Stone
    - Clockwork Colossus (Clockwork Depths) → Colossus Gear
    - Temporal Phantom (Phantom Catacombs) → Phantom Essence
    - Entropy Keeper (Entropy Crypt) → Entropy Core
16. **Craft Chrono Aegis** from 4 mid-boss drops

### End Game

17. **Enter Master Clock** using the Key to Master Clock and 3 Ancient Gears
18. **Defeat Time Tyrant** (highly recommended to have Chrono Aegis!)
19. **Collect Fragments of Stasis Core**
20. **Craft ultimate artifacts** (Chronoblade, Time Tyrant Mail, Echoing Time Boots, Unstable Pocket Watch)

---

## Items and Equipment

### Equipment Overview

Chrono Dawn gear keeps its raw stats at or below the vanilla gear you can reach at the same point in progression. Its value comes from abilities instead. Use this table to place each set next to vanilla gear.

| Gear | Vanilla equivalent | Stats | Special ability | How to get |
|---|---|---|---|---|
| Clockstone tools and armor | Iron (slightly better) | Iron mining level, 450 durability, 6.5 mining speed, 6.5 sword damage. Armor 15 defense, toughness 1.0 | Full armor set: Slowness lasts 25% shorter | Clockstone from Ancient Ruins in the Overworld, or Clockstone Ore in Chrono Dawn |
| Entropy Crystal Sword | Iron (slightly better) | Same stats as the Clockstone Sword | Inflicts Entropy (damage over time) on every hit | Entropy Crystal Ore in Chrono Dawn |
| Enhanced Clockstone tools and armor | Diamond (slightly below) | Diamond mining level, 1200 durability, 7.5 mining speed, 7 sword damage, enchantability 16. Armor 19 defense, toughness 2.0 | Full armor set: Slowness, Weakness, and Mining Fatigue last 50% shorter. Sword: 25% chance to freeze the target | Enhanced Clockstone from Desert Clock Tower, Time Guardian, and Clockwork Sentinels |
| Temporal Amber Armor | Diamond (slightly below) | 19 defense, toughness 1.5, more durability than diamond | Full set repairs itself | Temporal Amber Ore in Chrono Dawn |
| Spatially Linked Pickaxe | Diamond | Diamond mining level, 1561 durability, 8.0 mining speed | 33% chance of extra drops | Upgraded from a Diamond Pickaxe with Enhanced Clockstone and Time Crystals |
| Custom Shields (T1 to T3) | Shield | 400 / 600 / 800 durability | Shorter debuffs while held. T2 and T3 add effects on block | Clockstone, then Enhanced Clockstone, then Entropy Crystal |
| Ultimate Artifacts | Netherite | Chronoblade 8.5 damage, 2000 durability. Time Tyrant Mail 8 defense, toughness 2.5 | Strong active or passive abilities | Fragments of Stasis Core from the Time Tyrant |

Vanilla reference: iron armor totals 15 defense, diamond totals 20 with toughness 2.0, and netherite totals 20 with toughness 3.0. Iron, diamond, and netherite swords deal 6, 7, and 8 damage.

### Portal and Utility Items

#### Time Hourglass
- **Use**: Activates Chrono Dawn portals
- **Durability**: Single-use (consumed on activation)
- **Recipe**: Unlocked by "Time Hourglass Blueprint" found in Ancient Ruins chests

#### Portal Stabilizer
- **Use**: Makes one-way portals bidirectional
- **Durability**: Single-use (consumed on activation)
- **Recipe**: 4 Clockstone + 2 Time Hourglasses + 2 Fruit of Time + 1 Clockstone Block (unlocks with the Blueprint from Forgotten Library)
- **How to Use**: Right-click the Clockstone frame of your deactivated portal. If you lost track of it, build a new complete Clockstone frame in Chrono Dawn and right-click that instead. Stabilization applies to the whole dimension, so afterwards ignite any frame with a Time Hourglass

#### Unstable Hourglass
- **Use**: Crafting material for the Chronoblade, Time Tyrant Mail, and Unstable Pocket Watch
- **Recipe**: 4 Glass + 2 Enhanced Clockstone + 1 Clockstone Block
- **Effect**: Crafting it triggers **Resonance Reversal** (you get Slowness IV, and mobs within 16 blocks get Speed II, for 45 seconds)
- **⚠️ Warning**: High risk - only craft when safe!

#### Time Compass
- **Use**: Points toward time-related structures in Chrono Dawn
- **Recipe**: Crafted from a compass, a clock, and Chronite Shards
- **Targeted compasses**: Time Keepers sell compasses tuned to each Chrono Dawn dungeon
- **Ancient Ruins fallback**: An untargeted Time Compass used in the Overworld locks onto the nearest Ancient Ruins and reports direction and distance
- **Note**: This lock is permanent for that compass. Once it targets Ancient Ruins, it keeps pointing there even if you later use it in Chrono Dawn, so craft a fresh compass if you need a different target
- **Re-search**: Sneak (hold shift) and use a located compass to clear its lock and search again, without crafting a new one. This also covers the rare case where the compass locks onto a position that turns out to have no structure there, an inherent limitation of Minecraft's structure search for narrowly biome-restricted structures like Ancient Ruins

#### Key to Master Clock
- **Use**: Opens the Master Clock entrance door. The boss room door also needs 3 Ancient Gears in your inventory
- **Obtained**: Dropped by Time Guardian mini-boss (Desert Clock Tower)

#### Ancient Gear
- **Use**: Carry 3 with the key to open the Master Clock boss room door (they are not consumed). Spare gears craft Clockwork Mechanisms
- **Obtained**: Clockwork Sentinel and Secondhand Archer drops, chest loot, or crafted from 4 Iron Ingots + 4 Time Crystals + 1 Enhanced Clockstone

#### Clockwork Mechanism
- **Use**: Replaces Fragments of Stasis Core in the alternative ultimate artifact recipes
- **Recipe**: 4 Ancient Gears + 1 Enhanced Clockstone + 4 Time Crystals

### Combat Items

#### Time Clock
- **Use**: Cancel enemy attacks (cooldown-based utility)
- **Effect**: Stops nearby enemy AI for brief period (8 block radius)
- **Cooldown**: 10 seconds
- **Recipe**: Requires Enhanced Clockstone

#### Time Arrow
- **Use**: Special arrows with time-based effects
- **Recipe**: Requires Clockstone, or a Chronite Shard and a vanilla arrow

#### Entropy Crystal Sword
- **Stats**: 450 durability, enchantability 14
- **Effect**: Each hit inflicts **Entropy** for 5 seconds (1 magic damage per second)
- **Recipe**: 2 Entropy Crystals + 1 Stick (sword shape)

#### Spatially Linked Pickaxe
- **Stats**: 1561 durability, diamond mining level, repaired with Time Crystals
- **Effect**: 33% chance to drop an extra copy of the mined block's drops
- **Recipe**: 1 Diamond Pickaxe + 3 Enhanced Clockstone + 3 Time Crystals

### Temporal Amber Armor

Crafted from **Raw Temporal Amber** in the vanilla armor shapes.

- **Defense**: Helmet 3, Chestplate 7, Leggings 6, Boots 3, toughness 1.5
- **Durability**: 385 / 560 / 525 / 455
- **Set bonus**: While you wear all four pieces and have not been hurt by a mob for 10 seconds, the set repairs 5 durability on each piece every 3 seconds, consuming 1 **Temporal Amber Dust** from your inventory per repair
- Repaired with Temporal Amber Dust in an anvil

### Custom Shields

Chrono Dawn adds three tiered shields suited to the dimension's time-themed threats. All tiers reduce Slowness / Weakness / Mining Fatigue duration by 50% when held in either hand, and this stacks with the Clockstone and Enhanced Clockstone armor set bonuses. On MC 1.21.5+ they raise to block faster than a vanilla shield.

- **Clockstone Shield** (T1): 400 durability.
- **Enhanced Clockstone Shield** (T2): 600 durability. Adds Speed I for 1 second on each successful block (3-second internal cooldown).
- **Entropy Crystal Shield** (T3): 800 durability. Adds **Time Echo** — after a successful block, a ghost shield protects you for 5 seconds. If you take a hit during that window (even with the shield lowered), the echo auto-blocks it. 30-second cooldown after the echo is consumed or expires.

T2 and T3 are crafted by placing the previous-tier shield in the center of a 3×3 ring of the appropriate wood and material:

- T1: Time Wood Planks ring + Clockstone
- T2: Dark Time Wood Planks + Enhanced Clockstone + T1 shield
- T3: Ancient Time Wood Planks + Entropy Crystal + T2 shield

The custom shields are independent of the existing Chrono Aegis artifact (which remains a right-click buff item for Time Tyrant preparation).

### Food and Consumables

#### Fruit of Time
- **Effect**: Restores 4 hunger points + grants Haste I for 60 seconds
- **Source**: Grows on Fruit of Time blocks in Chrono Dawn

#### Time Wheat
- **Use**: Crop that grows in Chrono Dawn
- **Products**: Time Bread, Time Wheat Cookies, Golden Time Wheat, Paper (three Time Wheat stacked vertically make three Paper. The horizontal row makes Time Bread)

#### Chrono Melon
- **Effect**: Restores hunger
- **Products**: Chrono Melon Juice, Glistening Chrono Melon, Chrono Melon Block

#### Temporal Root
- **Effect**: Can be eaten raw or baked
- **Products**: Baked Temporal Root, Temporal Root Stew

#### Timeless Mushroom
- **Effect**: Edible mushroom
- **Products**: Timeless Mushroom Soup

#### Other Foods
- **Time Jam**: Sweet spread made from Fruit of Time
- **Time Fruit Pie**: Baked dessert
- **Enhanced Time Bread**: Improved version of Time Bread
- **Clockwork Cookie**: Craft 2 Time Wheat, 1 Time Jam, and 1 Clockwork Block into 4 cookies. The Clockwork Block is used as a mold and stays in the crafting grid. Each cookie adds 30 seconds of Resistance I to whatever time is left, up to 3 minutes, so eating a few before a fight winds it up. Also found in Watchmaker's Camp chests and sold by the Time Keeper
- **Time Wheat Cookie**: Standard cookie made from Time Wheat
- **Dried Temporal Kelp**: Smoke / smelt / campfire-cook Temporal Kelp from the Chrono Dawn ocean. Restores 1 hunger with 0.6 saturation; eats fast (≈ 0.86 s) like vanilla dried kelp

### Materials and Resources

#### Clockstone
- **Source**: Clockstone Ore (inside Ancient Ruins in the Overworld, and underground throughout Chrono Dawn at Y -16 to 80). Needs an iron pickaxe and drops 3-4 Clockstone. Temporal Wraiths and Floqs also drop it
- **Use**: Basic crafting material, portal activation

#### Clockstone Block
- **Crafting (Shaped 3×3)**: 9 Clockstone
- **Use**: Portal frame material, building block
- **Variants**: Stairs, Slabs, Walls

#### Enhanced Clockstone
- **Source**: Desert Clock Tower loot, Time Guardian drops, and a 25% drop from Clockwork Sentinels
- **Use**: Advanced recipes, better equipment, artifacts, and Time Keeper trades

#### Time Crystal
- **Source**: Time Crystal Ore (Chrono Dawn, Y 0 to 48, iron pickaxe, absent from Mountain, Snowy, and Swamp biomes). Timeline Striders and Forgotten Minutes also drop it
- **Use**: Advanced crafting material

#### Time Crystal Block
- **Properties**: Emits light level 10
- **Use**: Decorative lighting block

#### Chronite
- **Source**: Mine Chronite Ore (ordinary Overworld stone and deepslate, any biome, Y -48 to 112, stone pickaxe or better)
- **Use**: Time Compass, Time Arrows, Clocks (no gold needed), Daylight Detectors (3 Chronite Shards in place of quartz), Time Keeper trades for Emeralds or Clockstone, and Blocks of Chronite for storage. It is a reagent, not a metal, so it does not make armor, tools, or weapons.

#### Entropy Crystal
- **Source**: Entropy Crystal Ore (all Chrono Dawn biomes, Y 40 to 100, iron pickaxe)
- **Use**: Entropy Crystal Sword, Entropy Crystal Shield

#### Temporal Amber
- **Source**: Temporal Amber Ore and Deepslate Temporal Amber Ore (all Chrono Dawn biomes, Y -30 to 20, iron pickaxe) drop Raw Temporal Amber
- **Use**: Temporal Amber Armor. 1 Raw Temporal Amber crafts into 2 Temporal Amber Dust, which fuels the armor's self-repair

### Boss Drop Materials

#### Guardian Stone
- **Source**: Chronos Warden boss
- **Use**: Chrono Aegis crafting (1/4)

#### Colossus Gear
- **Source**: Clockwork Colossus boss
- **Use**: Chrono Aegis crafting (1/4)

#### Phantom Essence
- **Source**: Temporal Phantom boss
- **Use**: Chrono Aegis crafting (1/4)

#### Entropy Core
- **Source**: Entropy Keeper boss
- **Use**: Chrono Aegis crafting (1/4)

#### Eye of Chronos
- **Source**: Time Tyrant final boss
- **Use**: Ultimate artifact crafting

#### Fragments of Stasis Core
- **Source**: Time Tyrant final boss (4-6, more with Looting)
- **Use**: Ultimate artifact crafting

---

## Crafting Recipes

### Ultimate Artifacts

All ultimate artifacts require **Fragments of Stasis Core** from the Time Tyrant final boss.

The Chronoblade, Time Tyrant Mail, Echoing Time Boots and Unstable Pocket Watch also have an alternative recipe that takes only 1 Fragment of Stasis Core and uses Clockwork Mechanisms for the rest. One Time Tyrant kill always drops enough Fragments to make all four this way.

#### Chronoblade (Sword)
- **Attack Damage**: 8.5
- **Attack Speed**: 1.6
- **Durability**: 2000
- **Special Ability**: **Temporal Strike** - 25% chance on hit to mark the enemy. A marked enemy that comes within 3 blocks of its target within 1 second drops its target and stops moving (it does not work on shooters that keep their distance). The enemy shows purple and critical-hit particles and a teleport sound when it triggers
- **Recipe**: 4 Fragments of Stasis Core + 1 Eye of Chronos + 1 Enhanced Clockstone + 1 Unstable Hourglass
- **Alternative recipe**: 1 Fragment of Stasis Core + 3 Clockwork Mechanisms + 1 Eye of Chronos + 1 Enhanced Clockstone + 1 Unstable Hourglass

#### Time Tyrant Mail (Chestplate)
- **Armor Points**: 8
- **Durability**: 600
- **Special Ability**: **Temporal Rollback** - 20% chance to rewind time on fatal damage (avoid death, restores HP and position to 3 seconds ago, 60s cooldown). Like the Totem of Undying, it does not protect against `/kill` or the void. When it triggers, portal particles and a teleport sound appear where you were hit and where you return. When the 20% roll fails, you die as usual
- **Recipe**: 6 Fragments of Stasis Core + 1 Enhanced Clockstone + 1 Unstable Hourglass
- **Alternative recipe**: 1 Fragment of Stasis Core + 5 Clockwork Mechanisms + 1 Enhanced Clockstone + 1 Unstable Hourglass

#### Echoing Time Boots (Boots)
- **Armor Points**: 3
- **Durability**: 500
- **Special Ability**: **Temporal Echo** - Spawn decoy afterimage when sprinting while mobs within 16 blocks are chasing you (those mobs target it for 3 seconds, 15s cooldown). Sprinting with nothing chasing you does nothing. A burst of particles and a sound mark the spot where the decoy is left
- **Recipe**: 2 Fragments of Stasis Core + 2 Enhanced Clockstone
- **Alternative recipe**: 1 Fragment of Stasis Core + 1 Clockwork Mechanism + 2 Enhanced Clockstone

#### Chrono Aegis (Activated Buff Artifact)
- **Use**: Right-click to activate a 10-minute anti-Time-Tyrant buff on yourself and nearby players (not an equipped shield — keep it in your inventory)
- **Special Abilities** (while the buff is active against Time Tyrant):
  - **Time Stop Resistance**: Time Stop applies Slowness II instead of Slowness V
  - **Dimensional Anchor**: Blocks the boss's next teleport for 3 seconds after it teleports
  - **Temporal Shield**: Halves the damage of the Phase 3 AoE
  - **Time Reversal Disruption**: Time Reversal heals 5% instead of 10%
  - **Clarity**: Immunity to confusion debuffs
- **Crafting Materials**:
  - Guardian Stone (from Chronos Warden)
  - Phantom Essence (from Temporal Phantom)
  - Colossus Gear (from Clockwork Colossus)
  - Entropy Core (from Entropy Keeper)

#### Unstable Pocket Watch (Utility)
- **Special Ability**: **Status Reversal** - Swap speed effects between you and nearby mobs (10 block radius, 30s cooldown)
  - Only Speed and Slowness are swapped. Other effects stay where they are
  - Ambient effects are not swapped: the Time Distortion Slowness or Speed on mobs in the Chrono Dawn dimension, and beacon effects on you
  - An effect that no mob in range can receive stays on you (the Clockwork Sentinel and the Clockwork Colossus refuse Slowness)
  - Your Speed and Slowness go to every mob in range, and you take the strongest Speed and the strongest Slowness among those mobs
  - If no mob is in range, or nothing can be swapped either way, nothing happens and the cooldown is not used
- **⚠️ Risk**: Can backfire if mobs have beneficial speed effects
- **Recipe**: 3 Fragments of Stasis Core + 1 Unstable Hourglass + 1 Enhanced Clockstone
- **Alternative recipe**: 1 Fragment of Stasis Core + 2 Clockwork Mechanisms + 1 Unstable Hourglass + 1 Enhanced Clockstone

### Clockstone Equipment

Basic equipment crafted from **Clockstone** in the vanilla tool and armor shapes. It sits slightly above iron:

- **Tools** (Sword, Pickaxe, Axe, Shovel, Hoe): iron mining level, 450 durability, 6.5 mining speed, enchantability 14. The sword deals 6.5 damage
- **Armor** (Helmet, Chestplate, Leggings, Boots): Defense 2 / 6 / 5 / 2 (15 total), toughness 1.0, enchantability 14
- **Armor set bonus**: Wearing all four pieces makes Slowness last 25% shorter
- Repaired with Time Crystals

### Enhanced Clockstone Equipment

Upgraded equipment crafted from **Enhanced Clockstone** in the vanilla tool and armor shapes. It sits slightly below diamond:

- **Tools** (Sword, Pickaxe, Axe, Shovel, Hoe): diamond mining level, 1200 durability, 7.5 mining speed, enchantability 16. The sword deals 7 damage
- **Sword ability**: Each hit has a 25% chance to freeze the target (Slowness X for 2 seconds)
- **Armor** (Helmet, Chestplate, Leggings, Boots): Defense 3 / 7 / 6 / 3 (19 total), toughness 2.0, enchantability 16
- **Armor set bonus**: Wearing all four pieces makes Slowness, Weakness, and Mining Fatigue last 50% shorter
- Repaired with Time Crystals

### Chronicle and Paper

#### Chronicle of Chrono Dawn
- **First copy**: Given once per player, as the reward of the "Entering the Frozen World" advancement the first time you enter Chrono Dawn
- **Recipe**: Book + Time Crystal → 1 Chronicle (shapeless). Unlocks in the recipe book when you pick up a Time Crystal

#### Paper
- **Recipe**: 3 Time Wheat stacked vertically → 3 Paper. Three in a horizontal row still make Time Bread. Unlocks in the recipe book when you pick up Time Wheat
- **Use**: With leather from Chrono Bovine, make Books (and from them bookshelves, enchanting tables and the Lost Adventurer Journal) without leaving Chrono Dawn

### Wood Type Blocks

All three wood types have the same variants:

- Wood Log
- Wood Planks
- Wood Stairs
- Wood Slabs
- Wood Fences
- Wood Fence Gates
- Wood Doors
- Wood Trapdoors
- Wood Buttons
- Wood Pressure Plates
- Wood Saplings (for farming)
- Boats and Chest Boats

### Special Blocks

#### Reversing Time Sandstone
- **Property**: Regenerates 3 seconds after being broken
- **Use**: Decorative and puzzle block (drops nothing when broken)

#### Unstable Fungus
- **Property**: Applies random speed effect (Speed I or Slowness I) when stepped on
- **Use**: Traps, parkour challenges

#### Temporal Bricks
- **Use**: Decorative building block
- **Variants**: Temporal Bricks, Stairs, Slabs, Walls

#### Clockwork Block
- **Property**: Animated rotating gears texture
- **Use**: Decorative mechanical-themed block, and the mold for Clockwork Cookies (not consumed by the recipe)

#### Frozen Time Ice
- **Property**: Special ice block unique to Chrono Dawn Snowy biome
- **Use**: Chrono Dawn-themed ice

#### Temporal Sand / Gravel / Sandstone
- **Property**: Pale-blue terrain variants generated throughout the Chrono Dawn dimension in place of vanilla `sand`, `red_sand`, `gravel`, `sandstone`, and `red_sandstone`
- **Compatibility**: Registered under the vanilla `#minecraft:sand`, `#minecraft:gravel`, and `#minecraft:sandstone_blocks` tags, so they work in vanilla recipes (TNT, concrete powder, glass smelting, sandstone crafting)
- **Drops**: Temporal Sand falls like vanilla sand; Temporal Gravel drops flint with the same Fortune-boosted chances as vanilla gravel
- **Variants**: Temporal Sandstone + stairs / slabs / walls, craftable from 4 Temporal Sand or via stonecutting

#### Dawnstone / Duskstone
- **Property**: Natural stones of Chrono Dawn, like vanilla granite and andesite. Warm rose-pink Dawnstone and cool blue-grey Duskstone form large patches underground in the Plains and Mountain, Duskstone shows on mountain cliffs, and Dawnstone forms low outcrops in the Plains
- **Drops**: Themselves (any pickaxe)
- **Variants**: Stairs / slabs / walls, craftable or made with a stonecutter
- **Polished Dawnstone / Polished Duskstone**: 4 of the stone in a 2×2 grid → 4 polished blocks, or one stone in a stonecutter. Polished stairs and slabs are crafted from the polished block or cut from either the stone or the polished block

#### Time Torches
- **Variants**: Orange, Pink, and Purple Time Torch, each with a matching wall variant that drops the floor version when broken
- **Recipe**: Matching Time Blossom + Stick → 4 torches (shaped recipe, same layout as vanilla torch)
- **Use**: Decorative lighting themed after each Time Blossom color

#### Lanterns (Temporal / Dawn / Dusk)
- **Property**: Pickaxe-mined light sources with the vanilla lantern shape, animated flame, and both standing and hanging placements
- **Recipe**: Dawn / Dusk Lantern from the matching Bell flower (+ iron nuggets + torch); Temporal Lantern from any Time Blossom (+ iron nuggets + torch)
- **Use**: Chrono Dawn-themed illumination for bases and paths

---

## Tips and Strategies

### General Tips

1. **Don't Rush the Portal**
   - Prepare supplies before entering Chrono Dawn (food, armor, weapons, tools)
   - The portal becomes one-way - plan accordingly!
   - Set a bed in Overworld before entering (respawn point)

2. **Bring Essentials**
   - Food and healing items
   - Building blocks (for emergencies, marking paths)
   - Bed (to set respawn point in Chrono Dawn)
   - Tools and weapons
   - Torches for lighting

3. **Exploit Time Distortion**
   - Hostile mobs are usually slowed (Slowness III by default)
   - Use this to safely explore and gather resources
   - Combat becomes much easier!
   - You can outrun any hostile mob

4. **Set Up a Base**
   - Build a safe base in Chrono Dawn
   - Store items before boss fights
   - Set respawn point with a bed
   - Create storage for loot

### Portal Tips

1. **Portal Size**
   - Larger portals don't provide benefits
   - Minimum size (4×5) is sufficient
   - Use extra Clockstone Blocks for decoration

2. **Multiple Portals**
   - After stabilization, you can create portal networks
   - Link different Overworld locations to Chrono Dawn
   - Each portal needs a Time Hourglass to activate
   - A portal leads to the same X/Z coordinates in the other dimension, unless a portal, or a frame that was used as one before, is within 128 blocks (horizontally) of that spot. Then it links there instead, like Nether portals. Build portals at least 128 blocks apart to give each one its own destination

3. **Emergency Escape**
   - If stuck before finding Portal Stabilizer: break your bed and die
   - You'll respawn in Overworld (at world spawn)
   - You'll lose items, so only use as last resort!

### Exploration Tips

1. **Desert Clock Tower**
   - **Priority target** for Enhanced Clockstone
   - Practice with teleporters before boss fight
   - Bring food and healing items for Time Guardian battle
   - Explore all 5 floors for loot

2. **Forgotten Library**
   - **Recommended** for progression (Portal Stabilizer Blueprint)
   - Explore thoroughly for loot
   - Take the Portal Stabilizer Blueprint with you

3. **Structure Locations**
   - Use the Time Compass to locate structures
   - Mark coordinates of important locations (F3 menu)
   - Each dungeon's boss fights you once. Other copies of the same dungeon have their own boss
   - Create a map or notes

4. **Navigation**
   - Use torches or blocks to mark paths
   - Build pillars to mark important locations
   - Create a network of paths between structures
   - Use F3 menu to track coordinates

### Boss Fight Tips

1. **Prepare Before Each Boss**
   - Bring full armor and weapons
   - Stack food and healing potions
   - Clear inventory space for loot
   - Set respawn point nearby (bed)

2. **Learn Attack Patterns**
   - Learn each boss's attack timings
   - Memorize patterns for easier fights
   - Retreat to heal when needed
   - Don't be greedy with attacks

3. **Chrono Aegis Priority**
   - **Defeat all 4 mid-bosses before Time Tyrant**
   - Chrono Aegis makes final boss **much easier**
   - Each dungeon's boss fights you once, but every boss dungeon generates many times per world
   - Plan your route to find all 4 structures (Time Keepers sell compasses for each)

4. **Time Tyrant Strategy**
   - **Without Chrono Aegis**: Very difficult, bring lots of healing
   - **With Chrono Aegis**: Much more manageable
   - Phase 2 (66%-33% HP) and Phase 3 (below 33% HP) are harder - save resources
   - Leave the 5-block radius before the Phase 3 AoE hits

### Resource Farming

1. **Clockstone**
   - Mine in Ancient Ruins (Overworld) to get started
   - Clockstone Ore is common underground in Chrono Dawn
   - Temporal Wraiths and Floqs also drop it

2. **Enhanced Clockstone**
   - Desert Clock Tower loot chests
   - Time Guardian boss drops
   - Clockwork Sentinels drop it 25% of the time
   - Used for advanced gear, the Spatially Linked Pickaxe, and artifacts

3. **Time Crystal**
   - Mine Time Crystal Ore in Chrono Dawn
   - Used for advanced recipes and Time Keeper trades
   - Timeline Striders and Forgotten Minutes also drop it

4. **Wood Resources**
   - All three wood types (Time, Dark Time, Ancient Time Wood) are abundant
   - Saplings allow renewable tree farms
   - Use for building and crafting
   - Each wood type has unique appearance

### Food Production

1. **Fruit of Time**
   - Harvest from Fruit of Time blocks
   - Grants Haste (useful for building)
   - Good food value

2. **Time Wheat Farms**
   - Plant Time Wheat Seeds
   - Automate with water and collection system
   - Produces Time Bread, cookies, etc.

3. **Chrono Melon Farms**
   - Plant Chrono Melon Seeds
   - Grows like vanilla melons
   - Provides good hunger restoration

4. **Temporal Root**
   - Found naturally in Chrono Dawn
   - Bake for better food value
   - Make stew for variety

### Advanced Tips

1. **Respawn Mechanics**
   - You can set respawn point with beds or respawn anchors in Chrono Dawn
   - Beds work safely (unlike Nether/End where they explode)
   - If no respawn point is set, you respawn in Overworld
   - Portal Stabilizer does **NOT** affect respawn location
   - You can always escape by breaking bed and dying (last resort!)

2. **Time Distortion Stacking**
   - Mobs are already slowed in Chrono Dawn
   - Makes combat much easier while time is not racing

3. **Ultimate Gear Set**
   - Combine all artifacts for maximum power:
     - Chronoblade (weapon)
     - Time Tyrant Mail (chest)
     - Echoing Time Boots (feet)
     - Entropy Crystal Shield (offhand, T3 custom shield)
     - Chrono Aegis (inventory — right-click to activate buff before Time Tyrant)
     - Unstable Pocket Watch (inventory)

4. **Decorative Building**
   - Three wood types provide variety
   - Clockwork Blocks for mechanical themes
   - Time Crystal Blocks for lighting
   - Temporal Bricks for ancient aesthetics

---

## Troubleshooting

### Portal Issues

**Portal won't activate**:
- Check frame size (4×5 minimum, 23×23 maximum, corners optional)
- Ensure all frame blocks are Clockstone Blocks (not other blocks)
- Verify you're using Time Hourglass (right-click on frame)
- Frame must be hollow inside (no blocks in center)

**Can't return to Overworld**:
- Find the Portal Stabilizer Blueprint in the Forgotten Library to unlock the recipe
- Craft Portal Stabilizer from Clockstone, a Clockstone Block, Fruit of Time, and 2 Time Hourglasses
- Right-click portal frame with Portal Stabilizer
- Lost the arrival portal? Build a new 4×5 (or larger) Clockstone frame anywhere in Chrono Dawn and use the Portal Stabilizer on it
- Re-ignite portal with Time Hourglass after stabilization

**Portal disappeared after entry**:
- This is normal - portal becomes one-way
- Follow progression path to find Portal Stabilizer
- Alternative emergency escape: break bed and die (lose items)

### Combat Issues

**Mobs not slowed**:
- Time Distortion only affects hostile mobs, not passive animals
- Some hostile mobs are immune to Slowness effects
- Effect is applied automatically - no action needed
- If issue persists, check mod installation

**Boss won't spawn**:
- **Temporal Phantom**: Navigate maze and enter the boss room
- **Entropy Keeper**: Activate specific trapdoor in Entropy Crypt
- **Time Guardian**: Reach 5th floor of Desert Clock Tower
- **Time Tyrant**: Open the Master Clock boss room door with the Key to Master Clock and 3 Ancient Gears. Time Tyrant can be defeated once per world

**Boss too difficult**:
- Upgrade armor and weapons
- Bring more healing items (Golden Apples, potions)
- For Time Tyrant: Craft Chrono Aegis first (makes fight much easier)

### Exploration Issues

**Can't find structures**:
- Keep exploring different biomes
- Use `/locate structure chronodawn:[structure_name]` (if cheats enabled)
- Structures: `ancient_ruins`, `forgotten_library`, `desert_clock_tower`, `guardian_vault`, `clockwork_depths`, `phantom_catacombs`, `entropy_crypt`, `master_clock`, `sentinel_outpost`

**Lost in Phantom Catacombs**:
- Use torches or blocks to mark paths (place on right wall, follow back)
- Systematically explore the maze to find the boss room
- Create map in F3 menu notes

### Item Issues

**Lost Key to Master Clock**:
- Find another Desert Clock Tower - multiple spawn per world
- Defeat Time Guardian again to obtain another key
- Store important items safely in chests to avoid searching again

**Not enough Enhanced Clockstone**:
- Explore all floors of Desert Clock Tower
- Defeat Time Guardian for additional drops
- Check all loot chests thoroughly
- Hunt Clockwork Sentinels (25% drop chance)

---

## FAQ

### Q: Can I return to the Overworld after entering Chrono Dawn?

**A**: Not immediately. The portal becomes one-way after entry. You must:
1. Find the Portal Stabilizer Blueprint in the Forgotten Library to unlock the recipe
2. Craft the Portal Stabilizer
3. Stabilize your portal to enable bidirectional travel

### Q: What happens if I die in Chrono Dawn?

**A**: You respawn at your bed/respawn anchor (if set), or at world spawn if none set. The portal does NOT affect respawn location. If you haven't stabilized the portal, you may need to rebuild it to return to Chrono Dawn.

### Q: Can I fight bosses multiple times?

**A**: Each boss dungeon generates many times per world, and each copy holds its own boss, so you can fight the Time Guardian and the four mid-bosses again by finding another copy of their dungeon. The Time Tyrant is the exception. It can be defeated only once per world.

### Q: Do I need to defeat all mid-bosses?

**A**: Not required, but **highly recommended**. The Chrono Aegis (crafted from 4 mid-boss drops) makes the Time Tyrant fight much easier. Fighting Time Tyrant without Chrono Aegis is extremely challenging!

### Q: What's the best order to fight bosses?

**A**:
1. **Time Guardian** (Desert Clock Tower) - for Key to Master Clock and Enhanced Clockstone
2. **All 4 mid-bosses** (any order) - for Chrono Aegis materials
   - Chronos Warden
   - Clockwork Colossus
   - Temporal Phantom
   - Entropy Keeper
3. **Time Tyrant** (Master Clock) - final boss (use Chrono Aegis!)

### Q: Can I bring items from Chrono Dawn back to the Overworld?

**A**: Yes! After stabilizing the portal with the Portal Stabilizer, you can freely travel between dimensions with items.

### Q: What if I lose my Key to Master Clock?

**A**: You can find another Desert Clock Tower and defeat another Time Guardian to obtain a new key. Multiple Desert Clock Towers spawn in Chrono Dawn, so you're not locked out permanently. Store important items safely to avoid the hassle of searching again!

### Q: Are there any renewable resources?

**A**: Yes!
- **Renewable**: All three wood types (via saplings), Time Wheat, Chrono Melons, mushrooms, crops, and mob drops such as Clockstone (Temporal Wraith, Floq), Time Crystals (Timeline Strider, Forgotten Minute), and Enhanced Clockstone (Clockwork Sentinel)
- **Finite but plentiful**: Ores, including Clockstone Ore, which generates throughout Chrono Dawn
- **Once per world**: Time Tyrant drops (Eye of Chronos, Fragments of Stasis Core). Other boss drops come from each copy of their dungeon

### Q: Can I create multiple portals?

**A**: Yes! After stabilizing the dimension, you can create multiple portals. Each portal needs:
- Clockstone Block frame (4×5 minimum)
- Time Hourglass to activate
- All portals link between Overworld and Chrono Dawn (not to each other)

### Q: What's the difference between the three wood types?

**A**: Only appearance/aesthetics. All three wood types (Time Wood, Dark Time Wood, Ancient Time Wood) have the same properties and full block sets. Use them for building variety and decoration.

### Q: How do I get the in-game guide book?

**A**: You receive the "Chronicle of Chrono Dawn" guide book once, the first time you enter the Chrono Dawn dimension. Use this guide to learn about progression, structures, bosses, and items in the frozen world. If you lose it, craft a new one from a Book and a Time Crystal. Inside Chrono Dawn, make Paper from three Time Wheat stacked vertically and get leather from Chrono Bovine.

---

## Conclusion

You're now ready to explore Chrono Dawn! Remember the key steps:

1. **Prepare Before Entry**: Gather resources, craft extras, set respawn
2. **Unlock the Portal Stabilizer recipe**: Find the Blueprint in Forgotten Library
3. **Stabilize the Portal**: Craft and use Portal Stabilizer for bidirectional travel
4. **Defeat Time Guardian**: Obtain Enhanced Clockstone and Key to Master Clock
5. **Defeat All 4 Mid-Bosses**: Collect materials for Chrono Aegis
6. **Craft Chrono Aegis**: Essential for Time Tyrant fight
7. **Conquer Time Tyrant**: Defeat final boss with Chrono Aegis
8. **Craft Ultimate Artifacts**: Use Fragments of Stasis Core for legendary gear

**Good luck, time traveler! May time be on your side!** 🕰️

---

**For technical information, see the [Developer Guide](developer_guide.md).**

**For issues or questions, visit the [GitHub Repository](https://github.com/ksoichiro/ChronoDawn).**
