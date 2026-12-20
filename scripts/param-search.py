#!/usr/bin/env python3
"""Parallel parameter search for the Tetris AI penalty weights.

Runs a population of headless simulator lineages concurrently (each with its
own seed and a copy of the current weights), ranks them by the best single
run (lines cleared), then breeds the next generation with one-point-style
crossover plus uniform mutation — mirroring the in-engine genetic operator
in de.mhaller.tetris.core.Penalties, but persisting survivors across
generations.

Weight order (matches Penalties.toCsv/toString):
    holes, height, completedRows, highY, boardmass, holesBelow, newHoles,
    bumpiness, wellSum

Sign conventions for mutation (same as Penalties.generative):
    holes/height/bumpiness/wellSum are decremented,
    completedRows/highY/boardmass incremented,
    holesBelow/newHoles either way.

Example:
    ./scripts/param-search.py --pop 8 --gens 5 --duration 30

Run sizes (Raspberry Pi 4, 4 cores; wall clock ~ pop*gens*duration/parallel).
Default --parallel is 1 (single core); pass --parallel 4 to use all cores:

    smoke test   --pop 4  --gens 2  --duration 8     (~1 min, script check)
    short run    --pop 8  --gens 5  --duration 30    (~6 min, direction)
    long run     --pop 8  --gens 20 --duration 300   (~half a day)

"Long" means: per-lineage durations long enough for deep games (level 10+
takes minutes at AI speed), enough generations that survivor weights drift
away from the defaults, and low ranking variance. Watch for the Best
overall CSV stabilizing and top-survivor lines trending upward across
generations, then validate the weights with fixed --seed runs against the
defaults.
"""

import argparse
import concurrent.futures
import os
import random
import re
import subprocess
import sys

WEIGHT_ORDER = ["holes", "height", "completedRows", "highY", "boardmass", "holesBelow", "newHoles",
               "bumpiness", "wellSum", "landingWidth", "erosion", "tetris", "tetrisWaste"]
DEFAULT_WEIGHTS = [-3.73, -2.31, 3.60, 2.33, 1.63, -1.0, -1.0, -0.5, -0.5, 0.5, -0.3, 1.5, -0.8]
# Mutation direction: -1 = decrement, +1 = increment, 0 = either.
MUTATION_SIGN = [-1, -1, 1, 1, 1, 0, 0, -1, -1, 1, -1, 1, -1]

BEST_LINE_RE = re.compile(r"#0:\s+Lines:\s+(\d+)")
MAX_LEVEL_RE = re.compile(r"Maximum game level reached:\s+(\d+)")


def run_individual(jar, java, weights, seed, duration, legacy_demo):
    """Run one simulator lineage; return (best_lines, max_level, weights, seed)."""
    cmd = [java, "-jar", jar, "--games", "0", "--timeout", str(duration),
           "--seed", str(seed)]
    if legacy_demo:
        cmd.append("--legacy-demo")
    if weights is not None:
        cmd += ["--weights", ",".join(f"{w:.4f}" for w in weights)]
    proc = subprocess.run(cmd, capture_output=True, text=True)
    out = proc.stdout
    best = BEST_LINE_RE.search(out)
    level = MAX_LEVEL_RE.search(out)
    return (
        int(best.group(1)) if best else 0,
        int(level.group(1)) if level else 0,
        weights,
        seed,
    )


def crossover(a, b, rng):
    """Per-gene choice between the two parents (like Penalties.generative)."""
    return [a[i] if rng.random() < 0.5 else b[i] for i in range(len(a))]


def mutate(w, rng, scale=1.0):
    out = list(w)
    for i in range(len(out)):
        if rng.random() < 0.5:
            delta = rng.random() * scale
            sign = MUTATION_SIGN[i]
            if sign == 0:
                sign = 1 if rng.random() < 0.5 else -1
            out[i] += sign * delta
    return out


def main():
    ap = argparse.ArgumentParser(description=__doc__,
                                 formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--jar", default="target/tetris-1.0.0-SNAPSHOT.jar")
    ap.add_argument("--java", default="java")
    ap.add_argument("--pop", type=int, default=8, help="population size per generation")
    ap.add_argument("--gens", type=int, default=5, help="number of generations")
    ap.add_argument("--duration", type=float, default=30.0, help="seconds per lineage")
    ap.add_argument("--parallel", type=int, default=1,
                    help="concurrent lineage processes (default 1 = single core; "
                         "raise to use more cores)")
    ap.add_argument("--seed", type=int, default=1, help="base RNG seed for the search itself")
    ap.add_argument("--weights", help="starting weights CSV (default: engine defaults)")
    ap.add_argument("--legacy-demo", action="store_true")
    ap.add_argument("--mutation-scale", type=float, default=1.0)
    args = ap.parse_args()

    if not os.path.exists(args.jar):
        sys.exit(f"jar not found: {args.jar} (run mvn package first)")

    search_rng = random.Random(args.seed)
    if args.weights:
        population = [[float(x) for x in args.weights.split(",")]]
    else:
        population = [list(DEFAULT_WEIGHTS)]

    best_overall = (0, 0, None, None)
    with concurrent.futures.ThreadPoolExecutor(max_workers=args.parallel) as pool:
        for gen in range(1, args.gens + 1):
            individuals = []
            for i in range(args.pop):
                weights = population[i % len(population)]
                # Vary mutation scale across the population for diversity.
                w = weights if i < len(population) else mutate(weights, search_rng, args.mutation_scale)
                seed = args.seed * 1000 + gen * 100 + i
                individuals.append(pool.submit(run_individual, args.jar, args.java, w, seed,
                                               args.duration, args.legacy_demo))

            results = [f.result() for f in individuals]
            results.sort(key=lambda r: (r[0], r[1]), reverse=True)
            print(f"\n=== Generation {gen}/{args.gens} "
                  f"({args.pop} lineages x {args.duration:.0f}s, parallel={args.parallel}) ===")
            for best_lines, max_level, w, seed in results:
                csv = ",".join(f"{x:.2f}" for x in w)
                print(f"  lines={best_lines:3d} level={max_level:2d} seed={seed} weights=[{csv}]")
                if (best_lines, max_level) > (best_overall[0], best_overall[1]):
                    best_overall = (best_lines, max_level, w, seed)

            # Breed: keep the top half, crossover + mutate into the full population.
            keep = max(2, args.pop // 2)
            survivors = [r[2] for r in results[:keep]]
            population = list(survivors)
            while len(population) < args.pop:
                a, b = search_rng.sample(survivors, 2)
                population.append(mutate(crossover(a, b, search_rng), search_rng, args.mutation_scale))

    lines, level, w, seed = best_overall
    print(f"\nBest overall: lines={lines} level={level} seed={seed}")
    if w:
        print("Weights CSV:", ",".join(f"{x:.4f}" for x in w))


if __name__ == "__main__":
    main()