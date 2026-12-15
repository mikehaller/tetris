# tetris

LWJGL-based Tetris sandbox (`de.mhaller.tetris`): the game plus a
`ModPlayer` (AI/mod playback) and a custom bitmap font.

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
holes-below, new holes plus bumpiness and covered-well depth (weights in
`Penalties`, tunable via `--weights`); `--lookahead 1` adds a next-piece
simulation for the top candidates. `scripts/param-search.py` breeds penalty
weights across parallel lineages.

The legacy Slick GUI (`src/de/mhaller/tetris/Tetris.java`) and the module
music player (`ModPlayer.java`, needs the unavailable JModPlayer library)
are kept untouched as archive sources and are **not** part of the Maven
build; the old Ant `build.xml` is likewise legacy-only.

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

> **Notice:** Unfinished sandbox project, imported as-is from the Smartwerkz
> "sandboxes" workspace archive (~2010). Not maintained. **Not legally cleared**
> for reuse or redistribution — it may contain third-party code or material
> whose licensing has not been reviewed. Private archive copy only.

Imported 2026-12-15 from `panatailz/sandboxes/sandboxes/tetris`. The archive
contained no recoverable VCS history (CVS working-copy metadata only) — this
repo is a single import commit.
