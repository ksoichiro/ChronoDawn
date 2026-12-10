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

The single 3 s portal fade window was inconclusive: its 1% low rests on about 7 frames and the
Chrono Dawn average moved 19% between two runs (257.4 and 207.9 FPS). The repeated measurement
below replaces it.

Limits of this run:

- The crowd uses the mod's passive animals with `NoAI`. The hostile mobs and their special
  renderers (for example the boss models) are covered only by the boss scene.
- Fabric 1.21.1 was run only for the portal fade scenes below. 26.3 gave no usable numbers
  (see below).

## Result: portal fade, repeated (2026-12-09)

`frame-time-fade-repeat-chronodawn` and `frame-time-fade-repeat-nether` go to the dimension once
without measuring, so its chunks are cached. Then they measure 6 windows of about 2 s, each right
after a dimension change from the Overworld (the fade lasts 20 ticks = 1 s), and one `steady`
window after settling in the dimension. The Nether has no fade overlay, so it is the baseline for
a dimension change. The `fade` rows are the mean of the 6 windows.

| Loader (1.21.1) | Scene | Avg FPS (min-max) | 1% low FPS (mean) | Max ms (mean of window maxima / longest) | Steady avg / 1% low / max ms |
|-----------------|-------|------------------:|------------------:|-----------------------------------------:|-----------------------------:|
| NeoForge | Chrono Dawn fade | 216.5 (184-244) | 74.9 | 15.2 / 18.2 | 191.3 / 90.3 / 11.7 |
| NeoForge | Nether | 201.7 (178-226) | 88.3 | 12.3 / 14.6 | 224.0 / 96.6 / 11.4 |
| Fabric | Chrono Dawn fade | 219.8 (190-261) | 84.9 | 15.1 / 28.9 | 291.4 / 100.0 / 11.9 |
| Fabric | Nether | 205.0 (170-230) | 90.2 | 12.5 / 13.3 | 206.3 / 95.3 / 10.8 |

Reading: the average FPS of the fade windows is equal to or higher than the Nether's, and the
window to window spread (about 25%) is larger than any difference between the scenes. The tail
is slightly worse in Chrono Dawn: the 1% low is 5 to 13 FPS lower and the typical window
maximum about 3 ms longer (15 ms against 12 ms), on both loaders. One Fabric window (fade3) had a
28.9 ms frame, against 13.3 ms at most in the Nether. One such frame in 6 windows is not enough
to call it a regression. It is worst in the first windows (NeoForge
fade1 to fade3: 1% low 59 to 72 FPS) and falls back to 80 to 88 later. The overlay itself is a
single full-screen fill (`GuiGraphics.fill`), so the likely cause is the first frames of the new
dimension (chunk meshing, sky and fog), not the fade. A 3 ms worse window maximum is not a
visible stutter, so no follow-up task is registered for the fade.

Limits:

- The fade cannot be switched off, so the measurement compares dimension changes and cannot
  isolate the 20 ticks of fade drawing.
- 26.3 (Fabric and NeoForge) is not used for the comparison. Both loaders ran at about
  102 to 109 FPS (longest frames 17 to 54 ms) for the first 4 to 5 Chrono Dawn windows, then
  collapsed to 6 to 9 FPS with 180 ms frames from `fade5` or `fade6` of the Chrono Dawn scene
  (NeoForge `fade5`: 40 FPS). It stayed there for the `steady` window and for every window of
  the Nether scene that ran after it, so the client degraded over the run and did not recover
  after a dimension change. The cause is investigated in the 26.3 section below: it is not the mod.

## Minecraft 26.3: frame rate collapse during a run (2026-12-10)

On 26.3 the client frame rate falls from about 100 FPS to 6 to 9 FPS (p50 100 to 130 ms, longest
frame about 180 ms) after a minute or more in the world, and it never recovers. 1.21.1
does not do this. A first measurement (the portal fade repeat scenarios) saw it after 5 to 6
dimension changes. The runs below show that it is not caused by Chrono Dawn, by dimension changes,
or by one loader.

All runs are on NeoForge 26.3.0.89 unless stated, with `SCENARIO_CHECK_MAX_FPS=260`:

| Run | Result |
|-----|--------|
| Portal fade repeat, Chrono Dawn then Nether (3 runs) | about 100 FPS for 5 or 6 windows, then 8 to 9 |
| 14 Overworld to Nether round trips | 103 to 114 FPS for 4 windows, then 7 to 8 FPS from `trip5` |
| 14 idle windows (`frame-time-idle-long`) | 104 to 112 FPS for 8 windows, 81 in `idle9`, then 7 to 10 |
| Idle, Chrono Dawn and Architectury not loaded | about 105 FPS for 9 windows, then 8 from `idle10` |
| Idle, Fabric 26.3, no mod and no Fabric API | about 100 FPS for 9 windows, then 8 from `idle10` |

Reading:

- The drop does not need a dimension change. The idle scenario never changes dimension and drops
  in the same window (`idle10`), with and without Chrono Dawn, on both loaders. In the Fabric
  idle run the player joined at 10:29:28 and the scenario ended at 10:30:49, so the collapse came
  about 1 minute after joining. The dimension change runs lasted longer before it came, so no
  fixed time is known. Whether the trigger is time, frames drawn or something else is open. A
  scenario that runs right after a degraded one starts degraded, because the game keeps running.
- A JFR recording (`-XX:StartFlightRecording` through `JAVA_TOOL_OPTIONS`, with `%p` in the file
  name, because every JVM Gradle starts writes the same file otherwise and corrupts it) shows the
  render thread (`main`) mostly inside `SDL_GL_SwapWindow`, called from
  `GlSurface.present`. Java code on that thread is not the cost, and the garbage collector is not
  the cause (57 collections in 172 s, each pause under about 10 ms). The frames are slow in
  the swap and not in game logic.
- The frame-time agent only queues one task per frame, so it is unlikely to cause this, but it
  was not run without the agent. A check by eye with F3 during a degraded window is still open.
- The cause is therefore most likely in vanilla 26.3 with SDL on this machine (macOS, the window
  the scenario runner opens), or in the window system. It is not in the mod, and no fix belongs
  in this repository.

Do not compare 26.3 windows after the collapse with 1.21.1 numbers. The windows before it ran at
about 100 FPS. Keep a 26.3 scenario short (the idle run collapsed about 1 minute after joining,
the dimension change runs later), or check every window for the 6 to 9 FPS state before you
use its numbers.

To isolate the mod when a frame-time problem is in doubt, run the same scenario without it. A
temporary local change to `scripts/scenario_check/run.py` that sets `mods = []` was enough
(not committed).

