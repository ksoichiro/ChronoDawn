# FreezeTopLayerMixin chunk generation cost (2026-11-28)

How much `FreezeTopLayerMixin` adds to new-chunk generation time in Chrono Dawn, measured on
Minecraft 26.3 with NeoForge. The mixin injects into `SnowAndFreezeFeature.place` twice:

- `HEAD` (`chronodawn$skipUnneededFreezeTopLayer`): 6 x 6 coarse biome samples. With no snowy biome
  nearby it cancels `place`, which also skips the vanilla freeze work.
- `RETURN` (`chronodawn$extendSnowTransition`): a coarse boundary check (`EARLY` when there is no
  snowy/warm boundary), then 48 x 48 = 2,304 biome samples (`FULL`, or `NOBOTH` when the full
  sample finds only one kind), then the snow add, snow remove and surface blend passes.

## Method

Nothing is added to the mod. `scripts/freeze_profile/freeze-profile.patch` (26.x) and `freeze-profile-shared.patch` (1.21.x, `common/shared`) are temporary patches:

- `FreezeProfile` (a new helper) reads the system property `chronodawn.freezeProfile`:
  `on` (default) records one CSV line per handler call, `off` disables both handlers (vanilla
  behavior), `headonly` runs only the `HEAD` skip.
- The mixin gets `System.nanoTime()` stamps around the boundary check, the 48 x 48 sampling and the
  passes. Only the handler bodies were timed, not the overhead of Mixin's own callback dispatch.

`scripts/freeze_profile/scenarios/freeze-profile-far.json` runs on a new world (scenario seed
`20261023`). It force-loads, one after another, and waits until the corners and the center of each
square are loaded:

1. a warm-up square at chunks 562..576 x 0..14 (not counted),
2. a square of up to 16 x 16 chunks around the nearest `chronodawn_snowy` biome (`locate` found
   `-352 1616`),
3. four 15 x 15 chunk squares far from the origin (`+-375..389`, `+-390..-376` in chunks).

Steps:

```bash
git apply scripts/freeze_profile/freeze-profile.patch
W=$PWD; mkdir -p build/freeze-profile
SCENARIO_CHECK_SCENARIOS_DIR=$W/scripts/freeze_profile/scenarios \
JAVA_TOOL_OPTIONS="-Dchronodawn.freezeProfile=on -Dchronodawn.freezeProfile.out=$W/build/freeze-profile/on-1.csv" \
./gradlew :neoforge:scenarioCheck -Ptarget_mc_version=26.3 -Pscenario_check_scenarios=freeze-profile-far
# repeat with =off and =headonly (and a new csv name), copy neoforge/26.3/build/scenario-check/freeze-profile-far/transcript.txt
python3 scripts/freeze_profile/analyze.py   # run in the directory that holds the csv and transcript files
git apply -R scripts/freeze_profile/freeze-profile.patch
```

Order: `on`, `off`, `headonly`, then the same three again (6 runs, each on a fresh world). The
scenario runs outside the sandbox. The wall time of a region is the sum of the step times from
`forceload add` to the last `if loaded` wait. The mod JAR was built from `main` at
`02c5c22a2` plus the patch. The server had 9 `Worker-Main` threads.

## Results

### How often the full sampling runs (identical in every run, same seed)

| Region | `place` calls | Skipped at `HEAD` (no snow nearby) | `EARLY` | `FULL` |
| --- | ---: | ---: | ---: | ---: |
| warm-up (no snow) | 441 | 441 (100%) | 0 | 0 |
| around the snowy biome | 441 | 244 (55%) | 103 (23%) | 94 (21%) |
| four far squares | 1,764 | 1,683 (95%) | 24 (1%) | 57 (3%) |
| all | 2,646 | 2,368 (89%) | 127 (5%) | 151 (5.7%) |

`NOBOTH` never happened. The coarse check and the full sampling agreed every time. The first `on`
run saw 2,928 calls (282 more in the warm-up area, not explained), later runs 2,646. The table
uses `on-2`.

### Cost per call (run `on-2`, elapsed time on one worker thread)

| Stage | Calls | Mean | Range |
| --- | ---: | ---: | --- |
| `HEAD` skip check | 2,646 | 0.11 to 0.33 ms (by region and run) | |
| `RETURN` `EARLY` | 127 | 0.18 ms | |
| `RETURN` `FULL` (48 x 48 sampling + passes) | 151 | 10.8 ms (median; region means 10.8 to 14.0 over both runs) | 10.3 to 51.7 ms |

Inside a `FULL` call the 48 x 48 sampling is 98% of the time (about 4.7 us per
`getNoiseBiome` call). The passes (snow add and remove, surface blend) take about 0.1 ms in total.
Summed over the run, the mixin spent about 2.2 s: 1.7 s in the `FULL` sampling, 0.5 s in
the `HEAD` check (0.10 s, 0.05 s and 0.35 s by region), 0.05 s in `EARLY`.

### Wall time to generate the five counted regions (about 1,125 chunks forced, seconds)

| Run | `on` | `off` (vanilla) | `headonly` |
| --- | ---: | ---: | ---: |
| round 1 (first run on a cold JVM and a cold build) | 17.8 | 14.8 | 11.7 |
| round 2 | 13.2 | 12.0 | 10.6 |

Per region (round 2, warm-up, snowy, ne, nw, se, sw): `on` 2.6 3.6 2.3 2.3 1.9 3.1,
`off` 2.7 3.2 2.1 2.1 1.8 2.8, `headonly` 2.5 2.6 1.7 1.9 1.9 2.5.

Reading: the run to run noise is about 2 s, so only the gaps larger than that are meaningful. The
`on` runs also pay for the recording itself (string building and a CSV flush on the worker
thread), so the `on` gaps are an upper bound.

- `headonly` is the fastest, about 1.4 to 3.1 s faster than `off`. The `HEAD` skip costs 0.1 to
  0.3 ms per call, but it saves the vanilla freeze work in 89% of the chunks.
- `on` is 2.6 s (round 2) to 6.1 s (round 1) slower than `headonly`. This is more than the
  1.7 s of summed worker time that the `RETURN` extension used (spread over 9 threads), so the
  gap is partly noise, the cold first run and the recording overhead. Read it as "visible, but
  at most this large". The snowy region shows it most (3.6 s against 2.6 s), the far squares only a little (0 to 0.6 s).
- Against vanilla (`off`), the whole mixin is +1.2 s (+10%) in round 2 and +3.0 s (+20%) in
  round 1. It is a net cost, smaller than the `RETURN` part alone, since the skip pays
  part of it back.

## Limits

- Measured on 26.3 NeoForge (2 runs per mode) and, after the quart change, on 1.21.1 NeoForge
  (see the last section), one machine.
- `if loaded` on the corners and the center is a proxy for "the square is generated". Features of
  the edge chunks may still run after it, so a part of the cost can fall into the next region.
- A player moving through the world forces chunks one ring at a time, not 225 at once. The
  per-call costs above apply to that case too, but the wall-time share does not.
- The vanilla `SnowAndFreezeFeature.place` itself was not timed.

## Decision

There is no threshold in the task, so this is a proposal for the owner:

- Per chunk the extra cost is tiny (0.2 ms) in most chunks and about 11 ms in the 6% of chunks that
  have a snow boundary (21% around the snowy biome). That is worker-thread time, so it does not
  stall the tick, but it is the largest single mixin cost, and in boundary-heavy areas the
  summed worker time of the `FULL` sampling is about 1.7 s per 1,125 chunks (the measured wall
  gap is at most 2.6 to 6.1 s, see above).
- The cost is easy to remove without changing any output. `Biome` lookups go through
  `QuartPos.fromBlock`, so the 48 x 48 block samples hit only 12 x 12 = 144 distinct biome cells
  (each cell is hit 16 times). Sampling once per 4 blocks (and indexing by block through the cell)
  gives the same `snowySamples` and `precipitationSamples` at about 1/16 of the cost (about
  0.7 ms per `FULL` call). Calling `createUncachedResolver` once per `place` instead of twice
  would save a little more.
- Recommendation: fix it (a small change with identical output), then measure the 1.21.x copy
  with the same patch when porting (done, see the 1.21.1 section).

## After the fix: one lookup per quart (2026-11-29)

`FreezeTopLayerMixin` (`common/26.3`, `26.2`, `26.1.2`, `shared`) now calls `getNoiseBiome` once per
4 x 4 block cell (12 x 12 = 144 lookups) and fills the 16 block samples of each cell from it. The
window starts at `startX - 16`, which is a multiple of 4, so the cells line up with the quarts.

Measured the same way as above (same patch, same scenario, same seed, 26.3 NeoForge, `on` mode,
the mixin built from the same base commit plus this change). The old code was run once (`base`)
and the new code twice (`new-1`, `new-2`). All three runs saw the same 151 `FULL` calls.

| Run | `FULL` total, median | `FULL` total, mean | Summed 48 x 48 sampling |
| --- | ---: | ---: | ---: |
| old (`base`) | 12.8 ms | 14.3 ms | 2.13 s |
| new (`new-1`) | 1.0 ms | 1.4 ms | 0.16 s |
| new (`new-2`) | 1.8 ms | 2.5 ms | 0.27 s |

The sampling part falls from a median of 12.7 ms to 0.7 to 1.5 ms per `FULL` call, about 1/9 to
1/17 as predicted. Wall time of the five counted regions was 19.5 s (old), 18.1 s (`new-1`) and
30.6 s (`new-2`). The last run was slowed by other work on the machine (it was also slower in
the warm-up and in regions that never reach `FULL`), so the wall time does not support a
conclusion in either direction. Use the per-call figures.

### Output is not byte-identical in 3 of 151 chunks

Each `FULL` call also recorded a hash of `snowySamples` and `precipitationSamples`. The two new
runs agree in all 151 chunks. The old code differs in 3 chunks at `z = -5968`
(`x = -6256, -6240, -6224`).

A diagnostic run computed the old per-block loop and the new per-cell loop in the same call, on
the same thread. They differ at 12 samples in each of those chunks, always in cells where the
old loop returns different biomes for blocks that share one quart (for example `z` offsets 0 to 2
of a cell differ from offset 3, with the same arguments to `getNoiseBiome`). So the old per-block
result was not a function of the quart alone. The multi-noise lookup keeps the last matched leaf
as a search hint, and an exact tie between two biomes is resolved by the previous query. The new
code keeps the answer of the first lookup of each quart. This changes at most 12 of 2,304 samples
in 2% of the `FULL` chunks (a tie on a biome border), and only one side of such a tie.

## Minecraft 1.21.1 (`common/shared`), NeoForge (2026-11-29)

`common/shared` is the copy that 1.21.x modules compile (Forge 1.20.1 does too), so this run
measures that code on 1.21.1 NeoForge. It uses `biomeSource.getNoiseBiome` with `Climate.Sampler` instead of
the 26.x `BiomeResolver`, but the loop and the constants are the same.

`scripts/freeze_profile/freeze-profile-shared.patch` is the port of the 26.3 patch. It applies
to the code before and after the quart change. It also records the two array hashes at the end of
a `FULL` call. Steps, `on` mode only:

```bash
git apply scripts/freeze_profile/freeze-profile-shared.patch
W=$PWD; mkdir -p build/freeze-profile
SCENARIO_CHECK_SCENARIOS_DIR=$W/scripts/freeze_profile/scenarios \
JAVA_TOOL_OPTIONS="-Dchronodawn.freezeProfile=on -Dchronodawn.freezeProfile.out=$W/build/freeze-profile/new-on.csv" \
./gradlew :neoforge:scenarioCheck -Ptarget_mc_version=1.21.1 -Pscenario_check_scenarios=freeze-profile-far
```

For the old code, first check out `common/shared/.../FreezeTopLayerMixin.java` from the parent of
the quart commit (`95907e2e7~1`), then apply the same patch and run again with another csv name.
Revert both files afterwards. Same scenario, same seed: `locate` found the snowy biome at `-352 1616`, as on
26.3, and the number of calls is identical to 26.3 (2,646 `place` calls, 2,368 skipped at `HEAD`,
127 `EARLY`, 151 `FULL`).

| Run | `FULL` sampling, median | `FULL` sampling, mean | Max | Summed mixin time |
| --- | ---: | ---: | ---: | ---: |
| old | 22.2 ms | 22.8 ms | 41.9 ms | 4.41 s |
| new | 1.6 ms | 1.7 ms | 4.3 ms | 1.39 s |

The sampling part of a `FULL` call falls to about 1/14 (the snowy region and the far squares
agree: 22.8 and 21.8 ms before, 1.62 and 1.64 ms after). The boundary check (0.13 to 0.15 ms)
and the passes (0.14 ms) did not change. The old per-call cost is higher than on 26.3 (12.7 ms)
because the 1.21.1 lookup goes through `Climate.Sampler` for each block.

Wall time of the five counted regions was 42.9 s (old) and 44.3 s (new), one run each. The wall
time is dominated by the rest of chunk generation, and the difference is inside the noise, so it
does not show an effect in either direction. Use the per-call figures. An earlier run of the old
code (a repeat of the same scenario) gave the same sample hashes in all 151 chunks, so the old
code is deterministic for this seed.

Output: the sample hashes agree in 148 of 151 chunks. The 3 that differ are `x = -6256, -6240,
-6224` at `z = -5968`, the same chunks as on 26.3. A dump of the `snowySamples` arrays shows 12
samples that differ in each (3 block columns of one quart row, old `non-snowy`, new `snowy`), and
`precipitationSamples` agree. The first lookup of the quart gives `snowy` there, so this matches the
tie-by-previous-query case described above, not a new kind of difference.

## Not measured

- Fabric 1.21.1 and the 1.21.2 to 1.21.11 modules. They compile the same `common/shared` code, but
  only 1.21.1 NeoForge was run, so the per-call figures are not confirmed for the later versions.
- Forge 1.20.1 and the Fabric 26.x loaders (the mixin code is the same as the measured copies).
