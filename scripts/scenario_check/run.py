"""Scenario check driver: boot a production server and client, run scenarios over RCON, take in-game screenshots.

Invoked by the scenarioCheck Gradle task with the env.json that
prepareUpgradeTest writes. See docs/scenario_check.md.
"""

import argparse
import copy
import dataclasses
import json
import os
import re
import shutil
import sys
from pathlib import Path

from scripts.scenario_check import capture, images
from scripts.scenario_check.scenario import Runner, Scenario, ScenarioError, load_scenarios
from scripts.upgrade_test import cleanup, compare, logcheck, processes
from scripts.upgrade_test.rcon import Rcon
from scripts.upgrade_test.run import PLAYER, Env, _end_session, _start_session

HERE = Path(__file__).resolve().parent
WINDOW_SIZE = (1280, 720)
# Keeps the RCON socket open through slow commands such as /locate.
RCON_TIMEOUT = 600
# The client joins before the world around it has loaded. Wait for that
# instead of a fixed time, so the first scenario starts from a rendered world.
SESSION_SETTLE = [{"settle": 120}]

# Chat is hidden so command feedback and join messages stay out of the shots.
# VSync is off because the 26.x client (SDL) blocks in SDL_GL_SwapWindow with
# VSync on while the Mac is locked, so it never gets past the loading screen.
# Clouds are off because the shots taken from high above a structure can land
# inside the cloud layer (y=192), which washes the whole frame out to white.
_CLIENT_OPTIONS = """onboardAccessibility:false
pauseOnLostFocus:false
skipMultiplayerWarning:true
joinedFirstServer:true
tutorialStep:none
renderDistance:8
simulationDistance:5
guiScale:2
chatVisibility:2
narrator:0
soundCategory_master:0.0
enableVsync:false
maxFps:{max_fps}
renderClouds:"false"
inactivityFpsLimit:"minimized"
"""

# Run before every scenario so each one starts from the same conditions.
# A screen a previous scenario opened (a trader, a chest) is closed first.
PREAMBLE = [
    {"input": "close"},
    "gamerule sendCommandFeedback false",
    "gamerule doDaylightCycle false",
    "gamerule doWeatherCycle false",
    "gamerule announceAdvancements false",
    # A scenario that turns mob spawning off may stop before it turns it back on.
    "gamerule doMobSpawning true",
    "weather clear",
    "time set noon",
    f"gamemode spectator {PLAYER}",
    f"execute in minecraft:overworld run tp {PLAYER} 0 120 0 0 30",
]


# The server rejects the client's position update that races a scenario's
# teleport (most often across dimensions). The harness causes it, not the mod.
HARNESS_LOG_NOISE = re.compile(r"moved too quickly!")


def _shot_results(shots, scenario_name):
    """Run the automatic checks on each shot, keep them on the shot for the summary, and FAIL on a miss."""
    results = []
    for shot in shots:
        shot.checks = images.check(shot.file, shot.expect)
        problems = [detail for _, ok, detail in shot.checks if not ok]
        if problems:
            results.append(("FAIL", f"{scenario_name}/shot:{shot.name}", "; ".join(problems)))
    return results


def write_summary(out_dir: Path, report: str, shots_by_scenario: dict, sheet: Path | None,
                  seconds_by_scenario: dict | None = None):
    lines = ["# Scenario check", "", "```", report.rstrip(), "```", ""]
    if sheet:
        lines += [f"Contact sheet: `{sheet}`", ""]
    if seconds_by_scenario:
        lines += ["## Time", "", "| Scenario | Seconds |", "|----------|---------|"]
        lines += [f"| {name} | {seconds:.0f} |" for name, seconds in seconds_by_scenario.items()]
        lines += [f"| total | {sum(seconds_by_scenario.values()):.0f} |", ""]
    for name, shots in shots_by_scenario.items():
        if not shots:
            continue
        lines += [f"## {name}", ""]
        for shot in shots:
            lines += [f"- `{shot.file}`"]
            lines += [f"  - Auto {'PASS' if ok else 'FAIL'} {name}: {detail}" for name, ok, detail in shot.checks]
            lines += [f"  - Human review: {shot.note or '(no note)'}"]
        lines.append("")
    (out_dir / "summary.md").write_text("\n".join(lines))


def run(env, scenarios, candidate_jar, out_dir, ports):
    if out_dir.exists():
        shutil.rmtree(out_dir)
    out_dir.mkdir(parents=True)
    server_dir = out_dir / "server"
    client_dir = out_dir / "client"
    processes.prepare_server_dir(env.server, server_dir, ports)
    client_dir.mkdir(parents=True)
    # SCENARIO_CHECK_MAX_FPS=260 lifts the frame cap for the frame time measurement (docs/frame_time.md).
    # With the default 60 every scene would report the cap, not what it costs.
    (client_dir / "options.txt").write_text(_CLIENT_OPTIONS.format(max_fps=int(os.environ.get("SCENARIO_CHECK_MAX_FPS") or 60)))
    request_dir = out_dir / "agent"
    agent_jar = capture.build_agent(env.client.java, out_dir)
    env = copy.copy(env)
    env.client = dataclasses.replace(
        env.client, jvm_args=[*env.client.jvm_args, capture.agent_jvm_arg(agent_jar, request_dir)])
    mods = [candidate_jar, *env.prod_mods]
    print(f"[{env.loader}] candidate: {candidate_jar.name}, scenarios: {', '.join(s.name for s in scenarios)}",
          flush=True)

    results = []
    shots_by_scenario = {}
    seconds_by_scenario = {}
    client_args = ["--width", str(WINDOW_SIZE[0]), "--height", str(WINDOW_SIZE[1])]
    server, client = _start_session(env, server_dir, client_dir, mods, ports, "scenario", out_dir, client_args)
    try:
        with Rcon("127.0.0.1", ports[1], processes.RCON_PASSWORD, timeout=RCON_TIMEOUT,
                  mc_version=env.mc_version) as rcon:
            settled = Runner(rcon, None, PLAYER, capture.Client(request_dir, client.alive)).run(
                Scenario("session", "", SESSION_SETTLE))
            results += settled.results
            for scenario in scenarios:
                scenario_dir = out_dir / scenario.name
                shots_dir = scenario_dir / "shots"

                def take(name, shots_dir=shots_dir):
                    if not client.alive():
                        raise processes.ProcessExited(client.exit_code, client.log_file)
                    return capture.take(request_dir, name, shots_dir / f"{name}.png", client.alive)

                print(f"[{env.loader}] scenario {scenario.name}", flush=True)
                runner = Runner(rcon, take, PLAYER, capture.Client(request_dir, client.alive))
                outcome = runner.run(Scenario(f"{scenario.name}/preamble", "", PREAMBLE))
                if not outcome.results:
                    main_part = runner.run(scenario)
                    outcome.results += main_part.results
                    outcome.shots += main_part.shots
                    outcome.transcript += main_part.transcript
                    outcome.timings += main_part.timings
                seconds_by_scenario[scenario.name] = outcome.seconds
                print(f"[{env.loader}] scenario {scenario.name} took {outcome.seconds:.0f}s", flush=True)
                scenario_dir.mkdir(parents=True, exist_ok=True)
                (scenario_dir / "transcript.txt").write_text("\n".join(outcome.transcript) + "\n")
                results += outcome.results + _shot_results(outcome.shots, scenario.name)
                shots_by_scenario[scenario.name] = outcome.shots
        _end_session(server, client, ports)
    finally:
        client.kill()
        server.kill()

    all_shots = [(f"{name}/{s.name}", s.file, s.note) for name, shots in shots_by_scenario.items() for s in shots]
    sheet = images.contact_sheet(all_shots, out_dir / "sheet.png", f"scenarioCheck {env.loader} {env.mc_version}, "
                                 f"{candidate_jar.name}") if all_shots else None

    server_problems = [line for line in logcheck.check_server_log(out_dir / "scenario-server.log",
                                                                  env.log_ignore_file)
                       if not HARNESS_LOG_NOISE.search(line)]
    results.append(("FAIL" if server_problems else "PASS", "server-log", "\n  ".join(server_problems[:30])))
    client_problems = logcheck.check_client_log(out_dir / "scenario-client.log", client_dir, env.log_ignore_file)
    results.append(("FAIL" if client_problems else "PASS", "client-log", "\n  ".join(client_problems[:30])))
    return results, shots_by_scenario, sheet, seconds_by_scenario


def main(argv=None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--env", required=True, type=Path)
    parser.add_argument("--out-dir", required=True, type=Path)
    parser.add_argument("--ports", help="server port and RCON port, comma-separated; default: reserve a free pair")
    parser.add_argument("--scenarios", help="comma-separated scenario names; default: all")
    parser.add_argument("--candidate-jar", type=Path)
    parser.add_argument("--keep-test-output", action="store_true")
    args = parser.parse_args(argv)

    env = Env(json.loads(args.env.read_text()))
    explicit_ports = tuple(int(p) for p in args.ports.split(",")) if args.ports else None
    names = [n.strip() for n in args.scenarios.split(",") if n.strip()] if args.scenarios else None
    try:
        # SCENARIO_CHECK_SCENARIOS_DIR lets a measurement run (docs/tick_profile.md) use scenarios
        # that must not run in every default scenarioCheck.
        scenarios = load_scenarios(Path(os.environ.get("SCENARIO_CHECK_SCENARIOS_DIR") or HERE / "scenarios"), names)
    except ScenarioError as e:
        print(f"Invalid scenario: {e}", file=sys.stderr)
        return 2
    candidate = args.candidate_jar or env.candidate_jar
    processes.install_signal_handlers()
    processes.acquire_run_slot()
    ports = processes.resolve_ports(explicit_ports)
    print(f"Using ports: server {ports[0]}, RCON {ports[1]}", flush=True)

    out_dir = args.out_dir.resolve()
    shots_by_scenario, sheet, seconds_by_scenario = {}, None, {}
    try:
        results, shots_by_scenario, sheet, seconds_by_scenario = run(env, scenarios, candidate, out_dir, ports)
    except Exception as e:
        results = [("FAIL", "harness", f"{type(e).__name__}: {e}")]

    report = f"scenarioCheck {env.loader} {env.mc_version}, candidate {candidate.name}\n" + compare.format_report(results)
    out_dir.mkdir(parents=True, exist_ok=True)
    (out_dir / "report.txt").write_text(report)
    write_summary(out_dir, report, shots_by_scenario, sheet, seconds_by_scenario)
    print(report, flush=True)
    failed = [r for r in results if r[0] in ("FAIL", "SETUP FAILED")]
    print(f"{len(failed)} failure(s). Report: {out_dir / 'report.txt'}, summary: {out_dir / 'summary.md'}"
          + (f", contact sheet: {sheet}" if sheet else ""), flush=True)
    if not failed and not args.keep_test_output:
        cleanup.scenario(out_dir)
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main())
