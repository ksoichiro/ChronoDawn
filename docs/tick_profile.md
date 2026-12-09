# Server Tick Profile

How to measure what Chrono Dawn costs on the server thread, and the result of the first
measurement (2026-11-28, Minecraft 1.21.1, NeoForge and Fabric, commit `a1b21fea4`).
The static audit that chose the suspects is `performance-audit-2026-11.md` (on the
`daring-tiger` branch until it is merged).

## Method

There is no code in the mod for this. `scripts/tick_profile/TickProfileAgent.java` is a Java agent that
samples the stack of the thread named `Server thread` every few milliseconds and counts the samples
that have a `com.chronodawn.` frame. A server that keeps 20 TPS spends 50 ms of wall time per tick,
so `share of samples x 50 ms` is the mod's cost in ms per tick.

I compared this with spark. spark needs a mod or a Java agent too, but it is a separate download
and its output is a web viewer. The agent here is 150 lines, gives one text file, loads with the
scenario check unchanged, and groups by this mod's methods directly, so I used it. spark remains the
better tool for a modpack with other mods, since it also shows their share.

What the agent reports (`tick-profile-<pid>.txt`, rewritten every 30 s and at exit):

- `ENTRY`: the outermost mod frame of each sample, which is the handler or entity the server called.
- `INCLUSIVE`: every mod method on the stack.
- `LEAF`: the innermost mod frame with its line. **Vanilla code that the mod line calls is counted
  here.** A `super.tick()` or `getBlockState` line shows the cost of vanilla, not of the mod.
- `idle` / `busy`: samples inside `MinecraftServer.waitUntilNextTick`. It works on NeoForge only.
  Fabric 1.21.1 has obfuscated names, so `idle` stays 0 there and only the mod share is valid.

Limits: sampling sees only safepoints, and a single real client is the only player. Several players
were not measured. The per-player loops are O(players) over small bounds, so they are read from the
code, not measured.

## Procedure

Run it outside the sandbox with the repository on a volume that has at least 20 GB free
(`scenarioCheck` refuses to start otherwise).

```bash
W=$PWD
mkdir -p build/tick-profile/cls build/tick-profile/run
javac -d build/tick-profile/cls scripts/tick_profile/TickProfileAgent.java
printf 'Premain-Class: TickProfileAgent\n' > build/tick-profile/MANIFEST.MF
jar --create --file build/tick-profile/tick-profile-agent.jar \
    --manifest build/tick-profile/MANIFEST.MF -C build/tick-profile/cls .
SCENARIO_CHECK_SCENARIOS_DIR=$W/scripts/tick_profile/scenarios \
JAVA_TOOL_OPTIONS="-javaagent:$W/build/tick-profile/tick-profile-agent.jar=$W/build/tick-profile/run" \
./gradlew :neoforge:scenarioCheck -Ptarget_mc_version=1.21.1 \
    -Pscenario_check_scenarios=tick-profile-chronodawn
```

- `SCENARIO_CHECK_SCENARIOS_DIR` points the driver at `scripts/tick_profile/scenarios/`, so these
  120 second scenarios do not run in every default `scenarioCheck`.
- `JAVA_TOOL_OPTIONS` reaches the server JVM. The Gradle and client JVMs load the agent too, but they have no
  `Server thread` and write no report. Keep any `JAVA_TOOL_OPTIONS` you already use in the value.
- Use a different output directory for each run, since the files are named by PID.
- In a zsh script, write `:${1}:scenarioCheck`, not `:$1:scenarioCheck` (`:s` is a modifier).
- Scenarios: `tick-profile-overworld` (player in the Overworld, nobody in Chrono Dawn),
  `tick-profile-chronodawn` (one player in Chrono Dawn), `tick-profile-crowded` (the same with 100
  persistent NoAI cows around the player).

## Result (1.21.1, one player)

| Scenario | NeoForge mod ms/tick | Fabric mod ms/tick |
|----------|---------------------:|-------------------:|
| Overworld only (0 players in Chrono Dawn) | 0.08 | 0.05 |
| Chrono Dawn | 1.76 | 2.01 |
| Chrono Dawn + 100 entities | 1.75 | 2.05 |

NeoForge busy time was 5.7 to 6.7 ms of the 50 ms tick, so the server had plenty of room. About
1 ms of the Chrono Dawn figure is `super.tick()` and `super.aiStep()` of vanilla mob logic that the
mod's mob classes call (Floq, Ticking Sheep, Moment Creeper, Secondhand Archer, Paradox Crawler). It is
the cost of having mobs, not code that can be thinned. The rest, by handler (NeoForge / Fabric, ms/tick):

| Handler | Cost | Decision |
|---------|-----:|----------|
| Unstable-portal sweep (`BlockEventHandler`, `SERVER_POST`) | 0.42 to 0.49 / 0.67 | Fix. It is the top item. A separate change throttles it (see "After the portal sweep throttle"), so this change leaves it |
| Player dimension tracker (`PlayerEventHandler`) | about 0.3 | Keep. It is a one-time burst on arrival (`TimeKeeperVillagePlacer.searchInRange` and its chunk loads), not a per-tick cost |
| Time distortion entity sweep (`EntityEventHandler`) | 0.04 (100 entities) | Keep. The audit ranked it MEDIUM from loop bounds, but it is a tenth of the portal sweep even with 100 entities |
| `TimeDistortionEventHandler` | 0.01 | Keep |
| `TimeGuardianSpawner` structure check | 0.01 (NeoForge), 0.11 to 0.13 (Fabric) | Keep. It runs every 100 ticks, so the Fabric number is a 11 to 13 ms spike once per 5 s. The two loaders disagree, so it looks like cold structure caches after arrival and not a steady cost. Re-measure after a longer run before changing it |
| Boss room placers, `ClockworkColossusSpawner`, `TemporalPhantomSpawner`, `ChronoShieldTickHandler`, Time Tyrant armor | each under 0.02 | Keep |

With no player in Chrono Dawn (first row) the whole mod costs 0.05 to 0.08 ms/tick, which is
the cost every modpack pays whether or not anyone visits the dimension.

## After the portal sweep throttle

The throttle and unloaded-chunk skip for the unstable-portal cleanup was merged to `main` as a separate
change. The procedure above was run again on `main` with it (commit `830a89a23` plus this change),
one player in Chrono Dawn, 1.21.1:

| Scenario | Loader | Mod ms/tick before | Mod ms/tick after | Portal sweep before | Portal sweep after |
|----------|--------|-------------------:|------------------:|--------------------:|-------------------:|
| Chrono Dawn | NeoForge | 1.76 | 0.79 | 0.42 | 0.008 |
| Chrono Dawn | Fabric | 2.01 | 0.66 | 0.67 | 0.013 |
| Chrono Dawn + 100 entities | NeoForge | 1.75 | 0.63 | 0.49 | 0.012 |

The sweep fell to about 2% of its old cost, and it was the whole difference. What is left is the
one-time arrival burst (`PlayerEventHandler` through `onPlayerChangeDimension`, 0.22 to 0.29 ms/tick
averaged over the 120 s window, about 0.6 s of main-thread time once when the player first enters the
dimension) and vanilla mob logic (about 1 ms before, less here because the window is longer). With
both removed the steady mod cost is well under the 0.5 ms/tick target. The arrival burst is a hitch
rather than a steady cost, and is measured and fixed in "Arrival burst" below.

## Target

The first target is a proposal from these numbers, to be revised with the owner:

- **Steady cost with one player in Chrono Dawn: at most 0.5 ms/tick of mod code**, excluding the
  vanilla mob logic that the mod's mobs call. That is 1% of the 50 ms budget.
- **No periodic handler spike above 10 ms.**
- **0 players in Chrono Dawn: at most 0.1 ms/tick.** Met now.

Only the portal sweep missed the steady target in the first measurement, and it meets it after the throttle. The Fabric `TimeGuardianSpawner` spike is the only
candidate for the spike target, and it is not confirmed.

## Decision

No gameplay code changes in this task. The measurement shows one real cost, which a separate
task already throttles. The other audit items are below the noise of the measurement, and thinning
them would add a risk of delayed reactions (time distortion, spawning) for no measurable gain.
The re-measurement above confirms the steady cost is under 0.5 ms/tick. Run the procedure again when a
new per-tick handler is added.

## Arrival burst (Time Keeper Village placement)

The stack sampling above could not give the length of the burst, so the time was logged directly
(1.21.1 NeoForge, `time-keeper-village` scenario on a new world, one player entering Chrono Dawn
for the first time, temporary `System.nanoTime` logs that are not in the code):

| Step | Before | After |
|------|-------:|------:|
| `findSuitablePosition` (chunk loading and generation for the candidates) | 1963 ms | spread over 3 ticks, under 2 ms each |
| `placeVillage` | 16 ms | 16 ms, in the last tick (41.6 ms including the search) |
| Longest single tick of the whole village step | about 1983 ms | 41.6 ms |
| `extinguishPortal` (only while portals are unstable) | 76 ms | unchanged |

So the stall was one tick of about two seconds, 40 ticks long, and the cause was
`level.getChunk` generating terrain for the candidates on the server thread. The village search
now runs on the following ticks (`TimeKeeperVillagePlacer.tickPendingPlacement`). It only takes
candidates whose chunks are all loaded (`getChunkNow`), so nothing is generated on the main thread,
and it falls back to the old synchronous search only after every distance range has had 60 ticks
without a loaded candidate. The village appears about 4 ticks after arrival instead of in the
arrival tick.

`extinguishPortal` took 76 ms because the scenario teleports with `spreadplayers`, so no portal block
exists nearby and the 101x101x101 fallback scan runs. A real portal arrival finds the block in the
31x31x31 scan, so it was left alone. Measure it with a real portal arrival before changing it.

Only 1.21.1 NeoForge was timed. The `time-keeper-village` scenario also passes on 1.21.1 Fabric and
26.3 NeoForge. The placer is the same text in every version, but 1.21.6 and later have their own
`PlayerEventHandler`, so the per-tick call is wired into each of those copies. The Fabric `TimeGuardianSpawner` spike stays open and belongs to the
follow-up that dedupes its chunk scan.

## Phantom Catacombs boss room placement, before the split

The two steps that the static audit left as "not read" were timed with temporary `System.nanoTime`
logs that are not in the code (1.21.1 NeoForge, the `phantom-catacombs` scenario, one catacombs with
61 chunks and 33 dead end markers, one run):

| Step | Calls | Longest single tick | Note |
|------|------:|--------------------:|------|
| `progressMarkerSearch` (one chunk per tick) | 61 | 4.4 ms | 1.4 ms on average, 0.5 to 2.9 ms once the chunks were warm |
| `evaluateAllPlacements` | 1 | 32 ms | 33 markers, up to 3 boss room directions each, every candidate runs `countCollidingRooms` |

`progressMarkerSearch` is under the 10 ms spike target, so it is left as it is. `evaluateAllPlacements`
runs in one tick and exceeds the target, about 32 ms (a skipped 50 ms tick is close). It happens once per
catacombs, when a player is within 8 chunks of it. The cost is `countCollidingRooms`, which calls
`level.getBlockState` on every block of the boss room box for each candidate. The code comments still
say it runs on an async thread, but `progressCandidateEvaluation` calls it on the server thread.
The next section describes the split over several ticks that followed.

Only one catacombs on one loader was timed, so the 32 ms is an order of magnitude and not a
distribution. The number of markers differs per structure.

## Phantom Catacombs boss room placement, split over ticks

`PhantomCatacombsBossRoomPlacer.evaluateAllPlacements` evaluated every dead end marker in one tick and took
about 32 ms once per catacombs (33 markers, 1.21.1 NeoForge, `phantom-catacombs` scenario). It is now
`evaluatePlacementBatch`, and `progressCandidateEvaluation` evaluates 3 markers per tick
(`EVALUATION_MARKERS_PER_TICK`). `currentCandidateIndex` counts the markers done and `evaluationComplete`
marks the end. The candidate selection is unchanged and runs in the tick of the last batch. The same change
is in every version's placer.

Measured the same way as before (temporary `System.nanoTime` logs, not in the code, same 33 markers,
one run): the longest evaluation tick is 7.0 ms (the first batch, 5.4 ms for the second, 2.2 to 2.5 ms for
the rest), down from 32 ms. The 11 ticks add up to about 33 ms, so the total work did not change, only how it
is spread. The first batch is the longest because the chunks it reads are cold. The `phantom-catacombs`
scenario passes (no WARN or ERROR from the placer). Only 1.21.1 NeoForge was timed.

## Boss fight (one boss, one player)

The scenarios above have no boss. `tick-profile-boss-<boss>` (one per boss) puts one survival player in
Chrono Dawn with Resistance IV and Regeneration IV, so the player cannot die, and summons one boss 6 blocks
away on normal difficulty. Measured on 2026-12-09, 1.21.1 NeoForge, one run (one JVM) per boss, because the
agent report is per JVM and a boss from an earlier scenario stays in the world. Run each boss alone:

```bash
SCENARIO_CHECK_SCENARIOS_DIR=$W/scripts/tick_profile/scenarios \
JAVA_TOOL_OPTIONS="-javaagent:$W/build/tick-profile/tick-profile-agent.jar=$W/build/tick-profile/boss-time-tyrant" \
./gradlew :neoforge:scenarioCheck -Ptarget_mc_version=1.21.1 \
    -Pscenario_check_scenarios=tick-profile-boss-time-tyrant
```

| Boss | Boss `tick` (ms/tick) | Whole mod (ms/tick) |
|------|----------------------:|--------------------:|
| Time Guardian | 0.045 | 1.48 |
| Chronos Warden | 0.082 | 1.42 |
| Clockwork Colossus | 0.078 | 1.52 |
| Entropy Keeper | 0.095 | 1.27 |
| Temporal Phantom | 0.060 | 1.41 |
| Time Tyrant | 0.144 | 1.51 |

- Every boss stays at or under 0.15 ms/tick, including the vanilla `super.tick()` and `aiStep()` it calls,
  so a boss fight is well inside the 0.5 ms/tick target. None of the bosses died during the window.
- The whole-mod figures are 1.3 to 1.5 ms/tick, above the 0.5 target, but the boss is not the reason. Each
  window includes the arrival burst (`PlayerEventHandler`, 0.27 to
  0.36 ms/tick) and the vanilla mob logic of the mod's mobs (`Floq`, `Ticking Sheep`, `Moment Creeper`,
  `Secondhand Archer`, `Paradox Crawler`, 0.1 to 0.24 ms/tick each) that the earlier sections already
  separate out. Without those, the rest is under 0.5 ms/tick.
- `EntropyKeeperEntity.applyDecayAura`, the item named in the audit's "Not reviewed" list, does not show up
  as a leaf. The Entropy Keeper `tick` is 0.095 ms/tick in total.
- `TimeGuardianSpawner.checkAndSpawnGuardians` showed 0.013 ms/tick in the Entropy Keeper run, so the
  spike seen on Fabric before was not reproduced on NeoForge here.

Limits: the agent gives averages and no per-tick maximum, so the 10 ms spike target was not checked by this
method. The summoned boss stands in the open and not in its boss room, so room-bound behavior is not covered.
It was not confirmed that the boss attacks with every ability during the window. Only NeoForge was run for
the bosses, and Fabric 1.21.1 was not. Many-mob load with AI is in the next section.

## Many mobs with AI (one player, 60 hostile mobs)

`tick-profile-crowded` uses NoAI cows, so AI was not covered. `tick-profile-ai-crowd` puts one survival player
(Resistance IV, Regeneration IV, normal difficulty) in Chrono Dawn with 60 persistent mobs that have AI and
attack: 10 each of Epoch Husk, Temporal Wraith, Clockwork Sentinel, Paradox Crawler, Moment Creeper and
Secondhand Archer, within about 30 blocks. After 60 s the player gets a Time Clock and uses it once
(`MobAICanceller.cancelAttackAI`), then the window runs 60 s more. Measured on 2026-12-09, 1.21.1, one run per
loader (the summon commands succeeded 60 times on NeoForge):

```bash
SCENARIO_CHECK_SCENARIOS_DIR=$W/scripts/tick_profile/scenarios \
JAVA_TOOL_OPTIONS="-javaagent:$W/build/tick-profile/tick-profile-agent.jar=$W/build/tick-profile/ai-crowd" \
./gradlew :neoforge:scenarioCheck -Ptarget_mc_version=1.21.1 \
    -Pscenario_check_scenarios=tick-profile-ai-crowd
```

| Loader | Whole mod (ms/tick) | `MobAICanceller` / `ReversedResonance` samples |
|--------|--------------------:|-----------------------------------------------:|
| NeoForge | 1.63 | 0 |
| Fabric | 1.40 | 0 |

- Fabric's `idle` is always 0 (see Method), so only the mod share is comparable between the two loaders, not the
  busy time. `EntityEventHandler` took 0.13 ms/tick on Fabric and 0.05 on NeoForge in this run, which is the
  per-entity sweep with 60 mobs and is well under the target.
- The 60 mobs add almost nothing in mod code. `TemporalWraithEntity.doHurtTarget` is the only one of the six
  kinds that shows up (0.007 to 0.010 ms/tick), and `ClockworkSentinelEntity` has 1 sample. Their AI is vanilla
  goals, which the agent does not count unless a mod frame is on the stack.
- Most of the whole-mod figure is what the earlier sections already separate out: the arrival burst
  (`PlayerEventHandler`, 0.31 to 0.36 ms/tick) and the vanilla `super.tick()` / `aiStep()` of the mod's
  naturally spawned mobs (Floq, Ticking Sheep, Paradox Crawler, Moment Creeper, Secondhand Archer, 0.08 to
  0.27 ms/tick each, `Floq` being the 0.08 on Fabric). The Paradox Crawler, Moment Creeper and Secondhand Archer lines come from the summoned
  mobs and the natural ones together, so they are not a per-mob cost.
- `MobAICanceller` and `ReversedResonance` do not run per tick. `MobAICanceller.cancelAttackAI` runs once per
  Time Clock use (one `getEntitiesOfClass` over an 8 block box). On 1.21.1 `ReversedResonance.trigger` is reached
  only from the Time Tyrant defeat (`EntityEventHandler`), and it makes two `getEntitiesOfClass` calls (Player
  and LivingEntity, 20 blocks around). The Unstable Hourglass craft does not use `ReversedResonance`: it has its
  own query over 16 blocks. With a 2 ms sampling interval, a single call under about 2 ms would be missed, and
  no sample landed in `MobAICanceller`. This run does not prove that the Time Clock use took effect (the
  scenario did not check the mob targets), and `ReversedResonance` was not triggered at all. So the one-shot
  cost is bounded by the code (a box query and a loop over the hit entities), not measured.
- The whole-mod figures are above the 0.5 ms/tick target, but the excess is the arrival burst and the vanilla
  mob logic named above, which the earlier sections already track. The mod code that the 60 mobs run is below
  0.02 ms/tick, so no follow-up task for code was needed.

Limits: the same as the boss section. Averages only, so the 10 ms spike target is not checked, and one player
only.
