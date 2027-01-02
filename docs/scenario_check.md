# Scenario Check

`scenarioCheck` turns an in-game check into a command. It boots the freshly
built JAR on a production server and client for Minecraft 1.21.1 or 26.3, runs
scenario files over RCON, judges the replies, and takes in-game screenshots
at the points each scenario names. The owner can review the result remotely
from the report and one contact sheet image, without starting the game.

It reuses the runtimes, `env.json`, Python venv, and process helpers of the
upgrade test (`gradle/upgrade-test.gradle`, `scripts/upgrade_test/`).

## Running

Run it outside the sandbox (JVM forks, local ports, network for the first
provisioning). A game window opens for the length of the run.

```bash
./gradlew :neoforge:scenarioCheck -Ptarget_mc_version=1.21.1
./gradlew :fabric:scenarioCheck -Ptarget_mc_version=1.21.1 -Pscenario_check_scenarios=polished-stones
./gradlew :neoforge:scenarioCheck -Ptarget_mc_version=26.3
./gradlew :fabric:scenarioCheck -Ptarget_mc_version=26.3
```

The versions it runs on are `upgrade_test_mc_versions` in `gradle.properties`.
Scenarios are written once in 1.21.1 command syntax. On 26.3 the driver
renames the game rules that Minecraft 1.21.11 renamed (`doDaylightCycle` to
`advance_time` and so on, see `scripts/upgrade_test/commands.py`) before it
sends a command. Add a rule there when a scenario uses one that is not
listed yet.

- `scenario_check_scenarios`: comma-separated scenario names (file names
  without `.json`). Default: every file in `scripts/scenario_check/scenarios/`.
- `upgrade_test_candidate_jar`: test another mod JAR instead of the fresh build.

Each run starts from a new world (seed `20261023`), so runs do not affect each
other. The driver reserves a free server/RCON port pair at run time and
prints it (`Using ports: ...`), so checkouts can run the same loader at once
without `-P`. Pass `-Pscenario_check_ports=<server>,<rcon>` to pin the ports.
At most `CHRONODAWN_MAX_PARALLEL_VERIFY` runs (default 2) go at once on a
machine. Further runs wait for a free slot.

### Screenshots and player input

The client takes the screenshots itself, the way F2 does. The driver compiles
`scripts/scenario_check/agent/ScenarioShotAgent.java` with the client's JDK
and loads it with `-javaagent`. The agent saves the game's framebuffer when
the driver asks for a shot, so the capture does not go through macOS screen
recording. It needs no Screen Recording permission, and it keeps working while
the screen is locked or other windows cover the game window. Both loaders
were checked on a locked Mac.

The same agent also acts as the player. It clicks the game's own use and
attack key mappings (one click, or held down until a condition is met), presses and holds the movement, jump, sneak, sprint and
inventory keys, reads the title of the open screen, and clicks, scrolls
and hovers inside it, so player input needs no Accessibility permission
either and works on a locked Mac. Screen input tries the 1.21.1 click
methods first and falls back to the 26.x ones (`MouseButtonEvent`, buttons
numbered from 1). Scenarios keep counting buttons the 1.21.1 way (left 0).
Key steps work on 1.21.1 and 26.3.

The agent calls Minecraft by name: Mojang names on NeoForge and intermediary
names on Fabric 1.21.1. Minecraft 26.x is unobfuscated, so both loaders use
Mojang names there. 26.x moved the main render target to `GameRenderer` and
the open screen to `Gui`, and `Screenshot.grab` takes a downscale factor. The
agent tries the 1.21.1 shape first and falls back to the 26.x one.

## Output

Everything is under `<loader>/<version>/build/scenario-check/`, for example
`neoforge/26.3/build/scenario-check/`:

| File | Contents |
|------|----------|
| `report.txt` | One line per result: `PASS`, `FAIL`, `SETUP FAILED`, `NOT COVERED`, or `SHOT` |
| `summary.md` | The report, the time each scenario took, then every screenshot with what to look for |
| `sheet.png` | All screenshots with their notes on one image, for attaching to a PR or task |
| `<scenario>/shots/*.png` | Full-size screenshots (the framebuffer of the 1280x720 window, 2560x1440 on a Retina display) |
| `<scenario>/transcript.txt` | Every RCON command and reply, and the time each step took |
| `scenario-server.log`, `scenario-client.log` | Server and client logs |

On success, the disposable `server/`, `client/`, and `agent/` directories are
removed. Reports, transcripts, screenshots, and the server and client logs stay.
On failure, all output stays for diagnosis. Add `-Pkeep_test_output=true` to
keep the disposable directories after success as well.

The task fails when a check fails, a setup command fails, a server log line
is an unexpected WARN or ERROR, a client log line about this mod is, or a
first-pass image check flags a screenshot.

## Frame time

A `{"frames": 30, "label": "name"}` step records the client's frame times for that many
seconds and writes a `FRAMES` line to `report.txt`. It judges nothing. The procedure and the
first result are in `docs/frame_time.md`.

## Review flow

1. The driver checks every screenshot automatically, and any miss fails the
   run: a single-color frame (a loading screen or a failed capture), more
   than 0.5% missing-texture magenta, or a mean brightness below 15 out of
   255 (night, or a frame that was not rendered). A shot step can add rules
   with `expect`: `min_brightness` overrides the floor (0 turns it off, for a
   dark cave), and `colors` needs a color to cover at least `min_ratio` and/or
   at most `max_ratio` of the frame, which stands in for "the grass, the sky
   or the block is there" without a reference image. The checks look at one
   image alone. There are no stored reference images, so a structure that is
   missing but leaves a bright, clean frame still needs a person.
2. `summary.md` lists every automatic check per shot with its result. The
   `Human review` line is what a machine cannot judge (how it looks, whether
   a structure is placed naturally, a model's shape). An agent looks at each
   screenshot against that line and sends back obvious problems before asking
   anyone.
3. The agent attaches `sheet.png` to the PR or the task and keeps working
   through the PR. It does not wait for the owner.
4. The owner answers OK or NG for each shot when they review the PR. Checks
   a scenario cannot cover (typing, dragging, drawing a bow
   or another hold with no command that tells when to let go, other
   Minecraft versions) are listed in the PR as manual checks. Mining a block
   in survival is not one of them: use a held `attack` (see "Player input and
   screens").
   For the fuda `in-game-check` label and its conditions, see Verification Reporting
   in `AGENTS.md`.

## Writing a scenario

A scenario is a JSON file in `scripts/scenario_check/scenarios/` with a
`description` and a list of `steps`. The full step reference is in the
docstring of `scripts/scenario_check/scenario.py`. To check one change
without adding a bundled scenario, write a scratch scenario instead (see
"Scratch scenarios" below). In short:

```json
{
  "description": "What this checks",
  "steps": [
    "execute in minecraft:overworld run setblock 0 201 10 chronodawn:polished_dawnstone",
    {"command": "execute in minecraft:overworld if block 0 201 10 chronodawn:polished_dawnstone",
     "match": "Test passed", "check": "placed"},
    {"command": "execute in chronodawn:chronodawn run locate structure chronodawn:forgotten_library",
     "match": "\\[(?P<x>-?\\d+), [^,]+, (?P<z>-?\\d+)\\]", "check": "locate", "max_seconds": 60},
    "execute in chronodawn:chronodawn run spreadplayers ${x} ${z} 0 1 false ${player}",
    {"settle": 120},
    {"shot": "front", "note": "What the image must show"}
  ]
}
```

- A plain string is a setup command. A reply that looks like an error stops
  the scenario as `SETUP FAILED`.
- `match` searches the reply. Named groups become `${name}` variables for
  later steps. `check` reports the match as `PASS` or `FAIL`, with the time
  the command took. `max_seconds` fails a slow command. `await: true` re-runs
  the command every half second until it matches or `timeout` (default 120 s)
  passes, for example to wait for `execute if loaded`.
- `{"settle": 120}` waits until the client holds the chunks around the player
  and has built them: no chunk is missing within 3 chunks of the player, no
  section builds are queued, the block above the top block of every column
  in those chunks has full sky light (not checked in a dimension without sky
  light, and up to 8 stray columns are ignored, since generated terrain can
  have one), and the chunk and visible-section counts have not changed for
  2 seconds. The number is the timeout. A timeout is a
  `FAIL`, and the scenario goes on so the shots still show what the client
  had. Use it after a teleport, before `time set noon` and the shot.
- Build a platform only after a teleport to it and a `settle`, then `settle`
  again. The player must be a spectator until that second `settle`, or they
  can fall before the client has the platform, also in creative mode. The server lights new blocks on another thread. When the client
  gets the chunk for the first time before that is done, the chunk packet has
  no light for the platform, and the server often does not send it later. The
  floor then stays almost black while the sky is bright. A client that already
  holds the chunk works out the light of new blocks itself. `settle` reports
  such columns as `dark=<n>` and fails, and a unit test checks that the
  bundled scenarios teleport and settle before every `fill` and `place`.
- `shot` settles first (timeout `settle`, default 30 s, `false` to skip), then
  captures the window. Write the `note` as the thing a reviewer must see,
  because the reviewer only has the image and the note.
- `{"sleep": 2, "reason": "..."}` waits a fixed time, and so does `wait` on a
  shot. Both need a `reason`, and the unit tests fail when a bundled scenario
  adds up more than 10 seconds of them. Wait for a condition instead (`await`,
  `settle`, `screen`, or `input` with `until`).

The `scenario-check` skill (`.claude/skills/scenario-check/SKILL.md`) has the
rules for keeping a new scenario fast and what each condition is for.

### Player input and screens

These step types act in the client instead of over RCON:

- `{"input": "use"}` clicks the right mouse button once, `{"input": "attack"}`
  the left one. The game acts on whatever the crosshair points at in its next
  tick: it opens a trader or a container, places the held block, hits a mob,
  or breaks a block in creative. `{"input": "close"}` closes the open screen
  and tells the server, so a trader or a chest is released. It is fine to send
  it with no screen open.
- `{"screen": "regex", "check": "id", "timeout": 10}` waits until the title
  of the open screen matches. A screen with an empty title, or no screen,
  matches `^$`. Without `check` a mismatch is `SETUP FAILED`, as for a
  command. The loading screen shown after a teleport into another dimension
  also has an empty title, so `^$` does not wait for it. Add a `settle` step
  after such a teleport before an `input` step.
- `{"input": "use", "until": "command", "match": "regex", "repeat": 30}`
  clicks, runs the command a quarter second later, and clicks again until
  the reply matches, at most `repeat` times. Running out of clicks is
  `SETUP FAILED`. `sapling-root-dirt` uses it to bone-meal each sapling until
  the tree grows, instead of a fixed number of clicks.
- `{"input": "attack", "hold": true, "until": "command", "match": "regex", "timeout": 30}`
  presses the button, keeps it down while running the command every quarter
  second, and releases it when the reply matches (also when the step fails).
  `use` works the same way. Running out of time is `SETUP FAILED`, `timeout`
  defaults to 30 seconds and `until` and `match` are required, so the end is
  a condition and never a fixed time. A single click only starts mining, so
  this is how a block breaks in survival and the loot table runs (creative
  skips it). Check the drop with `clear ${player} <item> 0` (`Found N` or
  `No items were found`), as `time-keeper-chronite-trade` does. Items drift
  after a break, so `tp` them to the player first with `execute as @e[type=item] run tp @s`, which is no error when the player already picked them up, as `survival-mining-drops`
  does. It fails at once when a screen is open, and a screen that opens during the
  hold releases the button, so the step then runs out of time.
  Holding `use` also eats food (`survival-mining-drops` eats a golden apple
  and ends on its count). A bow has no such end condition: the arrow only
  exists after the release, so drawing one is a manual check.

- `{"key": "inventory"}` presses a key once. The names are `forward`, `back`,
  `left`, `right`, `jump`, `sneak`, `sprint` and `inventory`. The key is the
  game's own mapping, so the step opens the inventory with no crafting table.
  Pair it with a `screen` step. It fails while a screen is open. Only
  `inventory` can be pressed once: the other keys are read while held, so
  they need `hold` or `until`.
- `{"key": ["sneak", "forward"], "hold": 2}` holds the keys for that many
  seconds and releases them, also when the step fails.
- `{"key": "forward", "until": "command", "match": "regex", "timeout": 10}`
  holds the key and runs the command every quarter second until the reply
  matches, then releases. Running out of time is `SETUP FAILED`. Prefer it to
  `hold` for walking to a place: the arrival test is a command such as
  `execute if entity @p[name=${player},x=14,dx=30,y=199,dy=3,z=-3,dz=6]`,
  so it does not depend on the walking speed. Use `hold` when the time is
  what matters, for example how far a sneaking player gets in a second.
  Set the game mode the check needs first (`gamemode creative ${player}` or
  `survival`), since jumping and sneaking mean different things in
  spectator. Teleport the player
  facing the way to walk (`tp ${player} x y z yaw pitch`) and add a `settle`
  before the key step, since the client applies a teleport a moment late.
  Teleport and `settle` first and switch the game mode after that: a
  survival or creative player falls through a platform the client has not loaded
  yet. `OnGround` is `1b` on the terrain below too, so check the place with
  it, for example
  `execute if entity @p[name=${player},x=97.5,y=201,z=3.5,distance=..1,nbt={OnGround:1b}]`.

- `{"click": [dx, dy], "button": 0}` clicks inside the open screen. The
  coordinates are GUI-scaled and relative to the screen center (x right, y
  down), so they do not depend on the window size. The step fails when
  nothing took the click.
- `{"slot": 2, "button": 0, "action": "pickup"}` clicks a slot of the open
  container the way the game sends it. `"action": "quick_move"` is a
  shift-click. Use the menu's slot indexes: for a crafting table 0 is the
  result, 1-9 the grid, 10-36 the inventory and 37-45 the hotbar (`give` fills
  the hotbar first). For a trader 0-1 are the payment slots and 2 the result.
  Selecting a trade offer moves the matching items into the payment slots.
- `{"hover": [dx, dy]}` and `{"hover_slot": 37}` park the mouse over a point
  or a slot. A `shot` after it shows the tooltip.
- `{"scroll": [dx, dy], "amount": -20}` turns the mouse wheel there
  (positive scrolls up). A trader's offer list scrolls to the bottom with a
  large negative amount.

To click a list, work out the positions from the screen's code and check them
on a shot. `chronicle-wayside-features.json` explains the Chronicle layout in
its description, and a trader's offer buttons are 20 high from y -56 at x -90.
Open a container screen by using a block or entity. The player inventory
opens with `{"key": "inventory"}`.

Spectators cannot use or attack, so switch the player first with
`"gamemode creative ${player}"` (or `survival`). Aim by teleporting the
player to a spot within reach (about 3 blocks for entities in survival) with
an explicit rotation, for example `tp ${player} 24.5 201 8.5 0 10` for a
target 2 blocks south. `tp ... facing entity` left the crosshair above the
target in testing. A shot just before the input shows where the crosshair
was if the input does not land. Clear the inventory with `clear ${player}`
unless the held item matters: the Chronicle given on join opens its own
screen on a right-click. `use` and `attack` fail while a screen is open, because the game
would only act on the click after the screen closes. In creative or survival
the hotbar and hearts show in the shots.

For a shot from a camera in the air, run `gamemode spectator ${player}` again
before the teleport. A creative player who stood on a platform is
not flying and falls to the ground, and the shot can still pass its automatic
checks. Check the place as well, after the `settle` or the shot so that a fall
has had time to show, with
`execute positioned <x> <y> <z> if entity @a[distance=..0.5]` (see
`sapling-root-dirt.json`).

`time-keeper-trade.json` is the worked example: it summons a Time Keeper
with no AI, right-clicks it, checks that a screen titled Time Keeper opened,
takes a shot of the trading screen, and closes it.
`time-keeper-chronite-trade.json` goes on to scroll the offers, select one,
and shift-click the result, then checks the inventory with `clear <player>
<item> 0` (its reply is `Found N matching item(s)` or `No items were found`).

Before every scenario the driver turns off command feedback, the daylight and
weather cycles, and advancement announcements, turns mob spawning on, sets
clear weather at noon, closes any screen a previous scenario left open,
switches the test player (`Dev`) to spectator, and moves them to the
overworld at `0 120 0`. The client hides chat. Spectator mode keeps the
hotbar and hearts out of the shots, and the player does not fall or suffocate.

The Chrono Dawn dimension keeps its own time, and it keeps flowing (sometimes
fast, under time distortion) whatever `doDaylightCycle` says. A shot there
can come out at night unless `time set noon` runs just before it, so the
Chrono Dawn scenarios wait for chunks with `settle`, set noon, and then take
the shot. Run it as `execute in chronodawn:chronodawn run time set noon`. On
26.3 each dimension has its own clock and a bare `time set noon` from RCON
only moves the overworld one. On 1.21.1 the command sets every dimension
either way.

Coordinates near `0 200 0` in the overworld are above the terrain, so blocks
placed there have a plain sky behind them. Use `forceload` and an `await` on
`execute if loaded` before placing blocks in chunks nobody has loaded yet.

### Existing scenarios

Start from the closest existing scenario before writing a new one. Pass the
names you need with `-Pscenario_check_scenarios` to check one change quickly.

| Scenario | Checks |
|----------|--------|
| `polished-stones` | Dawnstone, Duskstone, and their polished blocks, stairs, slabs, and walls |
| `sapling-root-dirt` | Bone meal grows the three saplings; the block under the trunk in Chrono Dawn and in the Overworld |
| `wolf-spawn-forest` | Wolves generate in the forest (a 240 block square is force-loaded, since a chunk gets a creature pack with only about a 10% chance). It locates the forest from -1120 1184, the largest forest within 1536 blocks of 0 0 with the scenario seed. Around the forest nearest to 0 0 only about 12% of the square is forest, and on 26.3 no wolf spawned there on any platform. Spawns made with the chunks depend only on the seed and the chunk, so a run on one Minecraft version always gets the same wolves. Also checks that Temporal Grass is in `minecraft:wolves_spawnable_on`. There is no Dark Forest scenario: its canopy leaves the ground below light level 9, so no wolf spawns there |
| `time-keeper-trade` | Right-clicking a Time Keeper opens its trading screen |
| `time-keeper-chronite-trade` | The Chronite Shard buy-back trades (Emerald, Clockstone) complete in the trading screen |
| `time-keeper-restock` | A sold-out Time Keeper trade shows as sold out, restocks once the saved restock time has passed, and can be bought again |
| `player-keys` | The `key` step: the inventory key opens the inventory, a held forward key walks the player onto a marked strip, and a held jump leaves the ground |
| `sentinel-outpost-stairs` | A survival player walks up both flights of the Sentinel Outpost's interior stairs with a held forward key (the structure template is placed in the overworld, so terrain does not matter) |
| `daylight-detector-craft` | The Chronite Daylight Detector recipe crafts at a crafting table |
| `chronicle-wayside-features` | Chronicle category and entry clicks, and the Wayside Features pages with the next page button |
| `cairn-stone-tooltip` | The Cairn Stone tooltip (name and two lore lines) on hover |
| `ultimate-artifact-tooltips` | The tooltips of the Chronoblade, Time Tyrant's Mail and Echoing Time Boots on hover |
| `decorative-water-render` | Decorative Water is drawn with the vanilla water texture and color, next to a pool of vanilla water, then again after `fillbiome` turns the area into a swamp, where both must take the swamp water color (automatic checks fail on missing-texture magenta, on opaque water drawn without a translucent render layer, and on a pool that stays blue in the swamp) |
| `echo-decoy-render` | The Temporal Echo decoy is drawn as a see-through copy with the owner's skin, from the front and from behind |
| `echo-decoy-fade` | The decoy fades out over its last second (frozen with `tick freeze`, aged with `tick step`), and a decoy with no name is drawn with a default skin |
| `echo-decoy-slim` | A decoy with a slim default skin is drawn with thin arms and one with a wide skin with normal arms, and a decoy standing in water is drawn upright (default skins picked with the `UUID` tag) |
| `time-compass-needle` | The Time Compass needle points at its target while the player faces north, east, south and west, and is not locked on anything with no target (fast spinning needs a look in game) |
| `survival-mining-drops` | Mining Chronite Ore and a potted Unstable Fungus in survival (held `attack`) drops the right items, and held `use` eats a golden apple |
| `time-keeper-village` | The village placed near the first entry into Chrono Dawn |
| `plains-surface`, `mountain-surface` | The surface of the Plains and Mountain biomes |
| `forgotten-library` | `/locate` speed for the Forgotten Library, and a shot of it from above |
| `desert-clock-tower`, `master-clock`, `phantom-catacombs`, `entropy-crypt`, `sentinel-outpost` | `/locate` speed for the structure, and shots of it from above and from the side |

The Time Keeper Village is placed near wherever a player first enters Chrono
Dawn in a world, so every scenario that goes there enters at `0 0` first.
Otherwise the scenario that runs first decides where the village goes, and it
can land on the structure another scenario looks at. Scenarios that place
blocks use separate areas: overworld x 0-15 (`polished-stones`), 16-31
(`time-keeper-trade`, `time-keeper-chronite-trade`, `time-keeper-restock`), 32-47 (`daylight-detector-craft`), 48-63 (`wolf-spawn-forest`), 64-79 (`cairn-stone-tooltip`), 80-95 with z -16 to 15 (`time-compass-needle`), x 96-127, z 0-15 (`player-keys`), 128-143 with z 0 to 15 (`survival-mining-drops`), x 160-191, z 0-31 (`sentinel-outpost-stairs`), and x 196 to 247, z -4 to 47 in both dimensions
(`sapling-root-dirt`), x 250-265, z 0-15 (`ultimate-artifact-tooltips`), x 320-335, z -16 to 15 (`echo-decoy-fade`), x 400-415, z -16 to 15 (`echo-decoy-slim`), and x 944-975, z 944-959 (`decorative-water-render`).

## Scratch scenarios: reproduce a bug and check the fix

"No scenario covers this" is not a reason to skip an in-game check. When no
existing scenario runs the change, write a scratch scenario, run it before
and after the fix, and keep it only when it is worth running again.

### Where to put it

Put the JSON in `build/scratch-scenarios/` at the repository root. The root
`build/` is ignored by git, so the file cannot be committed by accident and
it goes away with a clean checkout. Write it like a bundled scenario: the same
step types, and the same rules for waiting on conditions instead of fixed
sleeps (the `scenario-check` skill). Use a block area that no bundled scenario
uses (see the list after the Existing scenarios table).

### Running it

`SCENARIO_CHECK_SCENARIOS_DIR` points the driver at another directory. Pass
it as an absolute path, as in `docs/tick_profile.md`:

```bash
W=$PWD
SCENARIO_CHECK_SCENARIOS_DIR=$W/build/scratch-scenarios \
./gradlew :neoforge:scenarioCheck -Ptarget_mc_version=1.21.1
```

Without `-Pscenario_check_scenarios` every JSON file directly in that
directory runs (subdirectories are not read). Pass the names only when the
directory holds more than one scenario and you want some of them.

The output is the same as for a bundled scenario, under
`<loader>/<version>/build/scenario-check/`:

- `report.txt`: one `PASS`/`FAIL`/`SETUP FAILED` line per `check`. This is
  the file to compare.
- `summary.md`: the report, the time per scenario, and each shot with its
  automatic checks.
- `sheet.png`: the shots on one image, to attach to the PR.
- `<scenario>/transcript.txt`: every command and reply. Read it first when a
  step fails, to see what the server answered.

A failed run keeps all output, including the server and client directories.

### Showing that the fix fixes it

1. Write a `check` that fails when the bug is there. A check that passes
   either way shows nothing. Prefer a command whose reply differs: `execute
   if block`, `execute if entity @a[name=${player},advancements={<id>=true}]`
   for recipe and advancement unlocks, `clear ${player} <item> 0` for the
   inventory. When only the look of the frame changes, try a shot `expect`
   (`colors`, `min_brightness`) before falling back to comparing shots by
   eye.
2. Run it on a build without the fix. Either pass a released JAR that
   predates the fix with `-Pupgrade_test_candidate_jar=<path>` (the upgrade
   test caches the releases it downloads under
   `~/.cache/chronodawn/run-prod-cache/upgrade-test/jars/<mc_version>/<loader>/<source>/`),
   or build the commit before the fix. The target lines must be `FAIL`.
3. Copy the output away before the next run overwrites it:

   ```bash
   mkdir -p build/scratch-scenarios/before
   cp neoforge/1.21.1/build/scenario-check/{report.txt,summary.md} build/scratch-scenarios/before/
   ```

   `sheet.png` is written only when a shot was taken. A failed check skips
   the shots after it, so the run without the fix often has none. Copy it
   in a separate command when it is there.

4. Run it again on the build with the fix and compare:

   ```bash
   diff build/scratch-scenarios/before/report.txt neoforge/1.21.1/build/scenario-check/report.txt
   ```

   The target lines must change from `FAIL` to `PASS`. Put the diff and the
   command in the PR body, and attach both `sheet.png` files when the shots
   show the difference.
5. Run the fixed build on the loaders and versions that AGENTS.md asks for
   (both 1.21.1 loaders, and both 26.3 loaders when 26.3 is affected).

### Keeping it or not

Move the scenario to `scripts/scenario_check/scenarios/` and add a row to the
Existing scenarios table only when the same bug can come back: worldgen and
structure placement, rendering, progression gates such as recipe unlocks,
and anything a refactor or a Minecraft update could break again. Every
bundled scenario adds to every `scenarioCheck` run and to the nightly job, so
drop a scratch scenario that only confirmed a one-off fix. Drop it too when a
unit test added with the fix already fails on the same regression, as
`AdvancementValidationTest` does for a recipe advancement criterion. Before moving it,
make sure its fixed waits stay under the 10 second limit of
`testScenarioCheckScripts` and its block area does not overlap another
scenario.

### When a scenario cannot run it

Write a `Manual checks:` line in the PR (`docs/merge_policy.md`) only for
what hits one of the limits below, and name the limit as the reason:
a hold with no command that tells when to let go (drawing a
bow), typing, dragging, more than one player,
and Minecraft versions other than 1.21.1 and 26.3.

## Limits

- Minecraft 1.21.1 and 26.3 only, like the upgrade test.
- Developed on macOS. A nightly GitHub Actions workflow
  (`.github/workflows/nightly-scenario.yml`) also runs it on `ubuntu-24.04`
  with Xvfb and Mesa llvmpipe software rendering, for both loaders on 1.21.1
  and 26.3. It follows the rules of `nightly.yml` (runs on days when main
  changed code, skips docs-only changes), can be started by hand with
  `workflow_dispatch` (optionally with scenario names), and is not a required
  check. It does not run `upgradeTest`. It uploads no artifacts, so no
  screenshots are kept. The log has the report, the image-check numbers and
  the log tails. To see
  the images, rerun the scenario on a Mac (`docs/linux-ci-client-trial.md`).
- In spectator mode the crosshair shows only when it points at an entity or
  a container, so it is usually not in the shots.
- `settle` sees what the client has loaded and built, not what the server
  has still to generate or place. A structure that a placer adds later (the
  Master Clock boss room) needs an `await` on one of its blocks. The Phantom
  Catacombs boss room lands at a random spot, so `phantom-catacombs` runs
  `tick sprint 1500` for its tick-counting placer and awaits `tick query`
  instead.
- Toasts (advancements, recipes) can appear in the top-right corner.
- Mouse input is one click at a time, or a button held until a command
  matches (`hold`). A hold with no command to end it (drawing a bow), typing
  and dragging are not supported. Keys can be pressed and held (`key` step),
  but only the names the step lists. The `key` step assumes the default key
  bindings and hold-to-sprint, which hold because the driver rewrites
  `options.txt` on every run. Adding `key_` entries or `toggleSprint:true` to
  `_CLIENT_OPTIONS` in `run.py` breaks that assumption. A `sprint` hold has not
  been checked on all four loader and version pairs yet.
