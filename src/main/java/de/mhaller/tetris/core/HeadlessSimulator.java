package de.mhaller.tetris.core;

import java.util.List;

/**
 * Headless CLI that runs the Tetris simulator (AI "demo mode") without GUI
 * and audio.
 * <p>
 * Usage:
 *
 * <pre>
 * mvn -q exec:java                        # 100 games via the default
 * java -jar target/tetris-*.jar
 *
 * java -jar target/tetris-*.jar --games 0 --timeout 600   # run 10 minutes
 * </pre>
 */
public final class HeadlessSimulator {

	private HeadlessSimulator() {
	}

	public static void main(String[] args) {
		int games = 100;
		long maxPieces = 0; // 0 = unlimited
		double timeoutSeconds = 600; // 10 minutes; 0 = no timeout
		boolean verbose = false;
		boolean legacyDemo = false;
		long seed = -1; // -1 = unspecified (non-deterministic)
		Penalties initialPenalties = null;
		int lookahead = 0;

		for (int i = 0; i < args.length; i++) {
			switch (args[i]) {
			case "--games":
				games = Integer.parseInt(args[++i]);
				break;
			case "--max-pieces":
				maxPieces = Long.parseLong(args[++i]);
				break;
			case "--timeout":
				timeoutSeconds = Double.parseDouble(args[++i]);
				break;
			case "--seed":
				seed = Long.parseLong(args[++i]);
				break;
			case "--weights":
				initialPenalties = Penalties.parse(args[++i]);
				break;
			case "--lookahead":
				lookahead = Integer.parseInt(args[++i]);
				break;
			case "--verbose":
				verbose = true;
				break;
			case "--legacy-demo":
				// Replicate the 2010 GUI demo mode: the best strategy is applied
				// twice per piece (once at spawn, once before the drop).
				legacyDemo = true;
				break;
			case "--help":
				usage();
				return;
			default:
				System.err.println("Unknown option: " + args[i]);
				usage();
				System.exit(2);
			}
		}
		if (games < 0 || timeoutSeconds < 0 || maxPieces < 0 || lookahead < 0) {
			System.err.println("--games, --max-pieces, --timeout and --lookahead must be >= 0");
			System.exit(2);
		}
		if (seed >= 0) {
			Penalties.setRandomSeed(seed);
			System.out.printf("Seed: %d%s%n", seed,
					initialPenalties == null ? "" : " Initial weights: " + initialPenalties.toCsv());
		}

		GameEngine engine = new GameEngine(new RandomBagQueue(seed >= 0 ? new java.util.Random(seed)
				: new java.util.Random()), initialPenalties);
		engine.setLookahead(lookahead);
		long startNanos = System.nanoTime();
		long deadlineNanos = timeoutSeconds > 0 ? startNanos + (long) (timeoutSeconds * 1e9) : Long.MAX_VALUE;
		long pieces = 0;
		int finishedGames = 0;
		int maxLevel = engine.getLevel();
		boolean capped = false;
		boolean timedOut = false;

		while (games == 0 || finishedGames < games) {
			int ended = engine.getGamesOver() + engine.getGamesWon();
			if (ended > finishedGames) {
				finishedGames = ended;
				printGameSummary(finishedGames, engine);
			}
			if (System.nanoTime() >= deadlineNanos) {
				timedOut = true;
				break;
			}
			if (maxPieces > 0 && pieces >= maxPieces) {
				capped = true;
				break;
			}
			if (legacyDemo) {
				engine.playLegacyAutoTurn();
			} else {
				engine.playAutoTurn();
			}
			pieces++;
			if (engine.getLevel() > maxLevel) {
				maxLevel = engine.getLevel();
			}
			if (verbose) {
				System.out.printf("piece %d: score=%.0f lines=%d height=%d level=%d%n", pieces, engine.getScore(),
						engine.getTotalLines(), engine.getLines(), engine.getLevel());
			}
		}

		double seconds = (System.nanoTime() - startNanos) / 1e9;
		System.out.printf("%nDone: %d game(s) finished, %d pieces placed in %.1fs (%.0f pieces/s)%n", finishedGames,
				pieces, seconds, pieces / Math.max(seconds, 1e-9));
		System.out.printf("Maximum game level reached: %d%n", maxLevel);
		if (timedOut) {
			System.out.printf("Stopped after --timeout %.0fs.%n", timeoutSeconds);
		}
		if (capped) {
			System.out.printf("Stopped at --max-pieces=%d.%n", maxPieces);
		}

		printBestRuns(engine);
	}

	private static void printGameSummary(int gameNumber, GameEngine engine) {
		GameEngine.GameResult result = engine.getLastGameResult();
		if (result == null) {
			return;
		}
		System.out.printf("Game %d finished (%s): score=%.0f lines=%d level=%d penalties=%s%n", gameNumber,
				result.isWon() ? "won" : "game over", result.getScore(), result.getTotalLines(), result.getLevel(),
				engine.getPenalties());
	}

	private static void printBestRuns(GameEngine engine) {
		List<Run> runs = engine.getRuns();
		if (runs.isEmpty()) {
			return;
		}
		System.out.printf("%nBest runs out of %d:%n", runs.size());
		for (int i = 0; i < Math.min(runs.size(), 10); i++) {
			Run run = runs.get(i);
			System.out.printf("#%d: Lines: %3d Penalty Settings: %s%n", i, run.getTotalLines(), run.getPenalties());
		}
	}

	private static void usage() {
		System.out
				.println("Usage: java -jar tetris.jar [--games N] [--timeout SECONDS] [--max-pieces N] [--verbose] [--legacy-demo] [--seed N] [--weights CSV] [--lookahead N]");
		System.out.println("  --games N        number of finished games to simulate, 0 = unlimited (default 100)");
		System.out.println("  --timeout SECS   stop after this many seconds, 0 = no timeout (default 600)");
		System.out.println("  --max-pieces N   cap on total pieces placed, 0 = unlimited (default 0)");
		System.out.println("  --verbose        print a line per placed piece");
		System.out
				.println("  --legacy-demo    replicate the 2010 GUI demo mode (best strategy applied twice per piece)");
		System.out.println("  --seed N         seed piece RNG and penalty evolution (reproducible runs)");
		System.out.println(
				"  --weights CSV    initial penalties: holes,height,completedRows,highY,boardmass,"
						+ "holesBelow,newHoles,bumpiness,wellSum");
		System.out
				.println("  --lookahead N    pair lookahead: simulate the next piece for the top candidates"
						+ " (0 = off, default 0)");
	}
}