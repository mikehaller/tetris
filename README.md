# tetris

[![CI](https://github.com/mikehaller/tetris/actions/workflows/ci.yml/badge.svg)](https://github.com/mikehaller/tetris/actions/workflows/ci.yml)

LWJGL-based Tetris sandbox (`de.mhaller.tetris`): the game plus a
`ModPlayer` (AI/mod playback) and a custom bitmap font. Watch the 2010
AI auto-play demo: <https://youtu.be/zgr7mQhcQTw>

![Mid-game AI demo, level 23 — frame from the 2010 recording](docs/teaser.png)

*Mid-game AI auto-play at level 23 — frame from the author's 2010
[recording](#reference-recording-2010) (cropped).*

The vendored LWJGL applet distribution (`lwjgl_applet-2.5/`, its `.zip` and
the `html/` applet jars), compiled `bin/` output and Eclipse files are
excluded — the legacy Slick GUI and its dependencies are not in this repo.

## Build (Maven)

The dependency-free core game logic and the headless simulator live in
`src/main/java/de/mhaller/tetris/core` and build with Maven (JDK 17+):

```
mvn test        # compile + run unit tests
mvn package     # build target/tetris-1.0.0-SNAPSHOT.jar

# run the AI simulator (no GUI, no audio; defaults: 100 games,
# 10-minute timeout)
java -jar target/tetris-1.0.0-SNAPSHOT.jar
# or: mvn exec:java
# options: --games N (0 = unlimited), --timeout SECONDS (0 = off),
#          --max-pieces N (0 = unlimited), --verbose, --legacy-demo,
#          --seed N, --weights CSV, --lookahead N
```

The evaluator scores placements with holes, height, completed rows, high-Y,
holes-below, new holes plus bumpiness, covered-well depth, landing width,
erosion and a tetris-seeking bonus (13 weights in
`Penalties`, tunable via `--weights`); `--lookahead 1` adds a next-piece
simulation for the top candidates. `scripts/param-search.py` breeds penalty
weights across parallel lineages (see "Parameter search" below).

## Parameter search

`scripts/param-search.py` evolves the 9 penalty weights across parallel
game lineages: each generation runs a population of seeded lineages, ranks
them by best-run lines, then breeds the survivors (per-gene crossover plus
uniform mutation) into the next generation. Wall clock is roughly
`pop x gens x duration / parallel` plus JVM startup. `--parallel`
defaults to 1 (a single core, one lineage process at a time); pass
`--parallel 4` on the Pi to use all cores.

Run sizes on a Raspberry Pi 4 (4 cores):

| kind | example | wall clock | answers |
|---|---|---|---|
| smoke test | `--pop 4 --gens 2 --duration 8` | ~1 min | does the script work |
| short run | `--pop 8 --gens 5 --duration 30` | ~6 min | rough weight direction |
| long run | `--pop 8 --gens 20 --duration 300 --parallel 4` | ~half a day | real convergence |

What "long" buys:

- **Per-lineage duration** matters for late-game quality: deep games
  (level 10+) take minutes of wall clock at AI speed, so short lineages
  mostly measure early-game skill.
- **Generations** matter because the genetic signal per generation is a
  noisy scalar (best-run lines); the search needs repeated sampling of the
  9-weight space before survivor weights drift away from the defaults.
- **Long durations shrink ranking variance**: with brief lineages the
  generation ranking is partly luck.

Signs a long run is working: the `Best overall` weights CSV drifts from the
defaults and stabilizes over the last generations; top-survivor `lines=`
trend upward generation-over-generation. Validate the result with a fixed
`--seed` run against the defaults over several seeds (lookahead off).

Note: a long search run has **not** been performed yet — the table above is
the planned configuration.

The legacy Slick GUI (`src/de/mhaller/tetris/Tetris.java`) and the module
music player (`ModPlayer.java`, needs the unavailable JModPlayer library)
are kept untouched as archive sources and are **not** part of the Maven
build; the old Ant `build.xml` is likewise legacy-only.

## History

### December 2026 — cleanup and modernization

The ~2010 Smartwerkz sandbox was imported as-is (single commit, no
recoverable VCS history), then cleaned up and extended with the help of
**Qwen4-35b-a3b** and **pi.dev**:

- Dependency-free core extracted into `de.mhaller.tetris.core` with a Maven
  build, 40 unit tests and a headless CLI simulator; legacy Slick GUI and
  Ant build kept untouched as archive sources.
- Strategy handicaps fixed (issue #1): off-by-one board bounds, height noise
  on empty columns, illegal placements scored.
- `--legacy-demo` mode replicating the 2010 GUI demo turn (issue #2), plus
  seedable RNG and a parallel penalty-weight search (issue #4).
- Evaluator upgraded (issue #3): bumpiness, covered wells, landing width,
  erosion, tetris-seeking bias and optional next-piece lookahead; 60s runs
  went from best runs of ~12 lines / level 3-4 to ~20-35 lines / level 5-10.
- Apache-2.0 license, GitHub Actions CI, teaser screenshot from the 2010
  recording.

## Reference recording (2010)

A screen recording of the GUI "Demo-Mode" (AI auto-play) published by the
author in 2010: <https://youtu.be/zgr7mQhcQTw>

What the video shows (frame analysis, recording dated 2010-08-12):

- Title card: "Tetris AI Demo plays up to level 25" (#java, #slick2d, #tetris).
- Mid-game (t≈10s): level 20, goal 100, highscore 1,357,338 after 36 games.
- Late game (t≈88s): **level 25**, goal 125, 31 lines cleared in that game,
  highscore 2,714,516 after 41 games, stack height 25/30.
- End card: the AI is described as a "Weighted Scoring Algorithm" with
  weights *total gaps −3.73, new gaps −1.0, holes below tetrimino −1.0,
  total height −2.31, cleared rows +3.60, highest Y-pos +2.33* — exactly the
  default `Penalties` values in `GameEngine`/`Statistics` today, i.e. the
  `ScoreComparator` one-ply heuristic with genetically evolved weights.
- The pace (36→41 games across ~90s of recording) is far above real-time
  demo speed, so the recording is sped up or cut.

For comparison, a 10-minute headless run of the pre-2026 core
(~576k pieces, ~11.3k games) reached **level 4** at most, with a best
single run of **13 lines**; with the upgraded evaluator (bumpiness/well
features, issue #3) 60-second runs already reach levels 5-9 with best runs
of 20-32 lines. Differences vs. the 2010 recording:
untuned RNG, and the legacy GUI's demo mode applied the best strategy twice
per piece (once at spawn, once per gravity tick) while the headless
simulator applies it once — plus the recording covered an unknown, likely
long, session.

> **License:** Apache License 2.0 — see [LICENSE](LICENSE). Legacy assets
> imported as-is from the ~2010 archive (`tetris.mod` module music, the
> bitmap font) have not had their provenance independently reviewed
> (tracked in #6 and #7).
>
> **Notice:** Unfinished sandbox project, imported as-is from the Smartwerkz
> "sandboxes" workspace archive (~2010). Not maintained.

Imported 2026-12-15 from `panatailz/sandboxes/sandboxes/tetris`. The archive
contained no recoverable VCS history (CVS working-copy metadata only) — this
repo is a single import commit.
