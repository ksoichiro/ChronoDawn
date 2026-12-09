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

This is the idle case only. Nothing in it triggers the portal fade, the Time Distortion effects,
the mod's particles or its entity renderers, so it does not clear those suspects. They need their
own scenes. A scene that adds mobs or a structure belongs in a follow-up task.
