# Client Frame Time

How to measure what rendering costs on the client, and the result of the first
measurement (2026-12-09, Minecraft 1.21.1, NeoForge, base commit `9f69fb287`). The
server side is in `tick_profile.md`. The suspects for the client are
`PortalEffectHandler`, `PortalFadeHandler`, `LeafColorProvider`, `CobwebColorProvider`, the
mod's particles and its entity renderers.

## Method

The `scenarioCheck` client agent (`scripts/scenario_check/agent/ScenarioShotAgent.java`) gets a
`frames` operation, and scenarios get a `{"frames": <seconds>, "label": "<name>"}` step
(`scripts/scenario_check/scenario.py`). The agent queues one task on the render thread, which
runs the task queue once per frame, and queues the next one after the first ran. The gap between
two runs is the frame time, including the frame cap and VSync waits. It needs no Minecraft name,
so it works on every loader and version the agent supports. The step writes one `FRAMES` line to
`report.txt` and judges nothing:

```
FRAMES <scenario>/frames:<label>: frames=<n> seconds=<s> avg_fps=<f> p50_ms=<ms> p99_ms=<ms> low1_fps=<f> max_ms=<ms>
```

- `avg_fps`: frames divided by the window.
- `p50_ms`, `p99_ms`: median and 99th percentile of the gaps.
- `low1_fps`: the average FPS of the slowest 1% of frames ("1% low").
- `max_ms`: the longest gap.

Limits:

- A frame shorter than about 1 ms is counted together with the next one, so the method is for
  scenes below about 500 FPS.
- The frame cap hides the difference, so the run lifts it with `SCENARIO_CHECK_MAX_FPS=260`
  (Minecraft's "Unlimited"). The default stays 60 for every other scenario check.
- GPU time is inside the gap but is not split from CPU time. Treat a difference between scenes
  as "the client took longer", not as proof that mod code is the cause.
- One run on one machine is noisy. Compare scenes from the same session and repeat before
  acting on a small difference.

## Procedure

Run it outside the sandbox with the repository on a volume that has at least 20 GB free. A game
window opens for about 3 minutes.

```bash
W=$PWD
SCENARIO_CHECK_SCENARIOS_DIR=$W/scripts/frame_time/scenarios \
SCENARIO_CHECK_MAX_FPS=260 \
./gradlew :neoforge:scenarioCheck -Ptarget_mc_version=1.21.1 \
    -Pscenario_check_scenarios=frame-time-overworld,frame-time-chronodawn
```

Read the `FRAMES` lines in `neoforge/1.21.1/build/scenario-check/report.txt`. Use the line
without `-warmup` in its label. Each scenario stands one player at 0,0 on the surface facing
north with the same render distance (8 chunks, from the driver's `options.txt`) and settles
before it measures 10 s of warm-up and 30 s of measurement. Add a scenario to
`scripts/frame_time/scenarios/` for another scene, for example a structure, a crowd of mobs or
particles, and keep the same two-step shape.

## Result (1.21.1 NeoForge, one player standing still)

| Scene | Frames | Avg FPS | p50 ms | p99 ms | 1% low FPS | Max ms |
|-------|-------:|--------:|-------:|-------:|-----------:|-------:|
| Overworld surface | 7862 | 260.2 | 2.19 | 9.95 | 92.9 | 17.6 |
| Chrono Dawn surface | 8145 | 269.1 | 2.10 | 9.95 | 96.3 | 12.9 |

The warm-up windows (10 s each) gave 257.3 / 91.7 (Overworld) and 231.4 / 84.6 (Chrono Dawn) for
average FPS / 1% low, so the 3% gap between the two measurement windows is inside the run to run
noise. Standing still in Chrono Dawn costs the client no more than in the Overworld.

## Result under load (1.21.1 NeoForge, 2026-12-09)

One run per scene, 30 s after a 10 s warm-up, same session, same render distance. Each scene has
a vanilla counterpart (`scripts/frame_time/scenarios/frame-time-<scene>-*.json`).

| Scene | Chrono Dawn avg / 1% low FPS | Vanilla avg / 1% low FPS | Vanilla scene |
|-------|-----------------------------:|-------------------------:|---------------|
| Idle (rerun) | 226.9 / 95.9 | 226.0 / 89.2 | Overworld surface |
| 60 NoAI animals in view | 241.2 / 92.2 | 229.2 / 95.2 | sheep, cow, goat, pig, chicken, rabbit |
| 12 particle clouds | 229.1 / 90.6 | 241.2 / 82.5 | `portal` particle vs `chrono_dawn_portal` |
| Boss fight, player cannot die | 238.3 / 88.7 | 226.4 / 91.7 | `time_tyrant` vs `wither` |
| 3 s after a dimension change (portal fade), run 1 | 257.4 / 89.4 | 195.9 / 65.9 | Nether |
| 3 s after a dimension change (portal fade), rerun | 207.9 / 57.8 | 180.6 / 63.0 | Nether |

In the idle, crowd, particle and boss scenes no Chrono Dawn scene is clearly worse than its
vanilla counterpart: the differences are about 5% to 10% and point both ways. A rerun of the
crowd scene moved 11% between its warm-up and measurement windows, so treat anything under
about 10% as noise. The single `max_ms` spikes (50.5 ms in the animal crowd, 54.4 ms in the
vanilla particle scene) happened once each.

The portal fade scene is inconclusive. Its 3 s window holds about 7 frames in the 1% low, and
the Chrono Dawn average moved 19% between two runs of the same scenario (257.4 and 207.9 FPS).
In the rerun the 1% low (57.8 vs 63.0 FPS) and the longest frame (30.1 vs 25.0 ms) were
slightly worse than the Nether, the opposite of run 1. Nothing shows the fade overlay costs
frames, but this run cannot rule it out either. No follow-up task is registered from it.

Limits of this run:

- The crowd uses the mod's passive animals with `NoAI`. The hostile mobs and their special
  renderers (for example the boss models) are covered only by the boss scene.
- The portal fade lasts 20 ticks and sits inside a 3 s window that is mostly chunk loading,
  so it cannot be told apart from the dimension change itself.
- Fabric 1.21.1 and 26.3 were not run.

## Minecraft 26.3: manual check for the frame rate collapse (open)

On 26.3 the client has been measured to fall from about 100 FPS to 6 to 9 FPS some 2.5 minutes
after joining, with no mod loaded, on Fabric and NeoForge (runs of the `frame-time-idle-long`
scenario and a JFR recording, kept in the separate investigation change on branch
`shiny-rabbit`, which adds the runs table to this file when it merges). A JFR recording puts the render thread
in `SDL_GL_SwapWindow`. Every measurement so far went through the `scenarioCheck` client agent,
and nobody has looked at the F3 FPS by eye. The two questions that stay open are whether the
agent causes the drop, and whether the window state (occlusion, App Nap) or the GPU driver does.
An agent cannot answer either, because it is the thing under test and cannot see the screen the
way a player does, so this is a manual check.

Steps (macOS, no agent, no mod):

1. Start a plain 26.3 client: `./gradlew runClientFabric26_3 -Ptarget_mc_version=26.3`, and remove
   the mod from the run (a temporary local change that leaves the mod jars out is enough).
   Do not use `scenarioCheck`. Open or create a singleplayer world, leave the player standing,
   and press F3.
2. Leave the window in front and do nothing for 5 minutes or more. Note the FPS at 1, 2, 3, 4
   and 5 minutes (a phone photo or a screenshot of the F3 text is enough).
3. If it drops, repeat with the window in front and the Mac awake (`caffeinate -d` in another
   terminal), then with other apps closed, and note whether the time to the drop changes.
4. Record the result here: dropped or not, the minute it dropped, and which of the changes in
   step 3 moved it.

Reading the result:

- No drop without the agent: the agent or the scenario window causes it. Follow up in
  `scripts/scenario_check/agent/`.
- Drop with the window in front: it is in 26.3 rendering or the driver on this Mac. No fix
  belongs in this repository. Report it to Mojang if it reproduces on a clean install.
- Drop only when the window is not in front or the Mac sleeps its display: it is the macOS window
  state. Keep the window in front and awake for 26.3 measurements.
