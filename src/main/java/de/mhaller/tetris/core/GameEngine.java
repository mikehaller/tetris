package de.mhaller.tetris.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Headless game engine: board, current piece, scoring, levels and the
 * AI placement strategy ("demo mode"). Extracted from the Slick
 * {@code BasicGame} in the legacy {@code de.mhaller.tetris.Tetris} GUI so
 * the game can run without GUI, audio or any external dependency.
 * <p>
 * Scoring, level and penalty-evolution rules follow the legacy GUI
 * unchanged. One intentional difference: when the spawn position is
 * occupied the legacy code reset the field but left the stale piece
 * reference in place; here the new game immediately spawns a fresh piece.
 */
public class GameEngine {

	public static final float INITIAL_TIMEOUT_MS = 1000.0f;

	/** Pair lookahead: how many top candidates get a next-piece simulation. */
	private static final int LOOKAHEAD_CANDIDATES = 5;
	/** Discount factor for the simulated next-piece score. */
	private static final float NEXT_PIECE_WEIGHT = 0.25f;

	private final TetrisQueue queue;
	private int lookahead;

	private final List<Run> runs = new ArrayList<Run>();

	private Penalties penalties;
	private final Penalties initialPenalties;
	private Board board;
	private TPiece piece;

	private float score;
	private float highscore;
	private int highlevel;
	private int level = 1;
	private int goal;
	private int remaining;
	private float timeout;
	private int totalLines;
	private int lines;

	private int gamesOver;
	private int gamesWon;
	private long piecesPlaced;
	private GameResult lastGameResult;

	private long dropElapsed;

	public GameEngine() {
		this(new RandomBagQueue());
	}

	public GameEngine(TetrisQueue queue) {
		this(queue, null);
	}

	public GameEngine(TetrisQueue queue, Penalties initialPenalties) {
		this.queue = queue;
		this.initialPenalties = initialPenalties;
		reset();
		newPiece();
	}

	// ---------------------------------------------------------------- pieces

	private void newPiece() {
		lines = board.getHeight();

		int x = Math.min(Board.FIELD_WIDTH / 2 - 2, Board.FIELD_WIDTH - 4);
		int y = 0;
		int nextInt = queue.nextPiece();
		TPiece newPiece = Tetrominos.create(nextInt, x, y);

		if (board.hasSpaceFor(newPiece)) {
			this.piece = newPiece;
		} else {
			// Game over: record the run and start a new game with evolved
			// penalties.
			lastGameResult = new GameResult(false, score, totalLines, level);
			gamesOver++;
			reset();
			newPiece();
		}

		dropElapsed = 0;
	}

	private void reset() {
		if (penalties != null) {
			runs.add(new Run(penalties, totalLines));
		}

		penalties = runs.isEmpty() && initialPenalties != null ? initialPenalties : new Penalties(runs);

		board = new Board();
		timeout = INITIAL_TIMEOUT_MS;
		lines = 0;
		totalLines = 0;
		score = 0;

		level = 1;
		goal = 5;
		remaining = 5;
	}

	private void nextLevel() {
		lastGameResult = new GameResult(true, score, totalLines, level);
		board = new Board();
		timeout = INITIAL_TIMEOUT_MS;
		for (int i = 0; i < level; i++) {
			timeout *= 0.9f;
		}
		lines = 0;
		totalLines = 0;

		level++;
		goal = 5 * level;
		remaining = goal;
		gamesWon++;
	}

	private void freezeCurrent() {
		board.freeze(piece);

		int rowsDestroyed = board.checkForCompletedRows();
		if (rowsDestroyed > 0) {
			timeout = timeout * 0.97f;
			totalLines += rowsDestroyed;
			switch (rowsDestroyed) {
			case 1:
				score += 100.0f * level;
				remaining -= 1;
				break;
			case 2:
				score += 300.0f * level;
				remaining -= 3;
				break;
			case 3:
				score += 500.0f * level;
				remaining -= 5;
				break;
			case 4:
				score += 800.0f * level;
				remaining -= 8;
				break;
			default:
				break;
			}
		}
		if (score > highscore) {
			highscore = score;
		}
		if (level > highlevel) {
			highlevel = level;
		}

		if (remaining <= 0) {
			remaining = 0;

			// VICTORY!!
			nextLevel();
		}
	}

	// ------------------------------------------------------------- gameplay

	/** Gravity tick, mirroring the legacy {@code update()}: move or freeze. */
	public void update(long deltaMillis) {
		dropElapsed += deltaMillis;
		if (dropElapsed > timeout) {
			if (board.canMoveDown(piece)) {
				piece.moveDown();
			} else {
				freezeCurrent();
				newPiece();
			}
			dropElapsed = 0;
		}
	}

	public void softDrop() {
		if (board.canMoveDown(piece)) {
			piece.moveDown();
			score += 1.0f;
		} else {
			freezeCurrent();
			newPiece();
		}
	}

	public void hardDrop() {
		board.dropNoFreeze(piece);
		score += 2.0f;
		freezeCurrent();
		newPiece();
		piecesPlaced++;
	}

	public void moveLeft() {
		if (board.canMoveLeft(piece)) {
			piece.moveLeft();
		}
	}

	public void moveRight() {
		if (board.canMoveRight(piece)) {
			piece.moveRight();
		}
	}

	public void rotateClockwise() {
		TPiece rotated = piece.rotateClockwise();
		performEasySpinRotation(rotated);
	}

	private void performEasySpinRotation(TPiece rotated) {
		for (int i = 0; i < 4; i++) {
			if (board.hasSpaceFor(rotated)) {
				this.piece = rotated;
				return;
			} else {
				rotated.moveRight();
			}
		}
		for (int i = 0; i < 8; i++) {
			if (board.hasSpaceFor(rotated)) {
				this.piece = rotated;
				return;
			} else {
				rotated.moveLeft();
			}
		}
	}

	// ------------------------------------------------------------------- AI

	/** Evaluate every reachable placement and return the highest-scoring one. */
	public Statistics calculateBestStrategy() {
		return calculateBestStrategy(lookahead);
	}

	/**
	 * Best placement, optionally with one-ply pair lookahead: the top
	 * {@link #LOOKAHEAD_CANDIDATES} candidates by base score are replayed on a
	 * board copy, the next piece is placed with the base strategy on the
	 * result and the candidate score is discounted by that follow-up score
	 * ({@link #NEXT_PIECE_WEIGHT}). {@code lookahead <= 0} disables it.
	 */
	public Statistics calculateBestStrategy(int lookahead) {
		List<Statistics> allStats = evaluateAll(piece, board);
		if (lookahead <= 0 || allStats.size() <= LOOKAHEAD_CANDIDATES) {
			return allStats.get(0);
		}

		int[] nextPieces = queue.lookAhead(1);
		Statistics best = null;
		float bestScore = Float.NEGATIVE_INFINITY;
		for (int i = 0; i < LOOKAHEAD_CANDIDATES; i++) {
			Statistics candidate = allStats.get(i);
			Board copy = board.copy();
			TPiece placed = replayPlacement(candidate);
			copy.dropNoFreeze(placed);
			copy.freeze(placed);
			copy.checkForCompletedRows();

			float score = candidate.getScore();
			TPiece nextPiece = Tetrominos.create(nextPieces[0], Math.min(Board.FIELD_WIDTH / 2 - 2,
					Board.FIELD_WIDTH - 4), 0);
			if (copy.hasSpaceFor(nextPiece)) {
				score += NEXT_PIECE_WEIGHT * evaluateAll(nextPiece, copy).get(0).getScore();
			}
			if (score > bestScore) {
				bestScore = score;
				best = candidate;
			}
		}
		return best;
	}

	/** All reachable placements of the given piece, sorted by score (best first). */
	private List<Statistics> evaluateAll(TPiece piece, Board board) {
		List<Statistics> allStats = new ArrayList<Statistics>();
		for (int move = -1 * Board.FIELD_WIDTH; move < Board.FIELD_WIDTH; move++) {
			for (int i = 0; i < 4; i++) {
				TPiece copy = new TPiece(piece);
				boolean reachable = true;
				for (int j = 0; j < i; j++) {
					copy = copy.rotateClockwise();
					// Skip rotations that overlap the stack or leave the board:
					// the legacy code scored such illegal placements anyway.
					if (!board.hasSpaceFor(copy)) {
						reachable = false;
						break;
					}
				}
				if (!reachable) {
					continue;
				}
				if (move < 0) {
					for (int l = move; l < 0; l++) {
						if (board.canMoveLeft(copy)) {
							copy.moveLeft();
						}
					}
				} else if (move > 0) {
					for (int r = 0; r < move; r++) {
						if (board.canMoveRight(copy)) {
							copy.moveRight();
						}
					}
				}
				board.dropNoFreeze(copy);
				allStats.add(new Statistics(penalties, i, move, board.getSettledBlocks(), copy));
			}
		}

		Collections.sort(allStats, new Comparators.ScoreComparator());
		return allStats;
	}

	/** Recreate a candidate placement (rotation + wall-clamped move) from its Statistics. */
	private TPiece replayPlacement(Statistics best) {
		TPiece sim = new TPiece(piece);
		for (int j = 0; j < best.getRotation(); j++) {
			sim = sim.rotateClockwise();
		}
		int move = best.getMove();
		if (move < 0) {
			for (int l = move; l < 0; l++) {
				if (board.canMoveLeft(sim)) {
					sim.moveLeft();
				}
			}
		} else if (move > 0) {
			for (int r = 0; r < move; r++) {
				if (board.canMoveRight(sim)) {
					sim.moveRight();
				}
			}
		}
		return sim;
	}

	/** Rotate/shift the current piece into the given candidate placement. */
	public void apply(Statistics best) {
		int move = best.getMove();
		int rotation = best.getRotation();
		for (int j = 0; j < rotation; j++) {
			piece = piece.rotateClockwise();
		}
		if (move < 0) {
			for (int l = move; l < 0; l++) {
				if (board.canMoveLeft(piece))
					piece.moveLeft();
			}
		} else if (move > 0) {
			for (int r = 0; r < move; r++) {
				if (board.canMoveRight(piece))
					piece.moveRight();
			}
		}
	}

	/** One full automatic turn: place the piece by best strategy and drop it. */
	public void playAutoTurn() {
		apply(calculateBestStrategy());
		hardDrop();
	}

	/**
	 * One turn in the legacy GUI demo mode, which applied the best strategy
	 * <b>twice</b> per piece: once at spawn in {@code newPiece()} and once per
	 * gravity {@code update()} frame before the drop. The second application
	 * rotates/shifts the piece again from its already-placed state (clamped at
	 * walls), landing on a different placement than the one that was scored.
	 */
	public void playLegacyAutoTurn() {
		apply(calculateBestStrategy());
		apply(calculateBestStrategy());
		hardDrop();
	}

	public void makeMoreDifficult() {
		timeout = timeout * 0.95f;
	}

	/** 0 = base one-ply strategy; >= 1 enables pair lookahead (issue #3). */
	public void setLookahead(int lookahead) {
		this.lookahead = lookahead;
	}

	public int getLookahead() {
		return lookahead;
	}

	// ------------------------------------------------------------ accessors

	public Board getBoard() {
		return board;
	}

	public TPiece getPiece() {
		return piece;
	}

	public float getScore() {
		return score;
	}

	public float getHighscore() {
		return highscore;
	}

	public int getHighlevel() {
		return highlevel;
	}

	public int getLevel() {
		return level;
	}

	public int getGoal() {
		return goal;
	}

	public int getRemaining() {
		return remaining;
	}

	public int getTotalLines() {
		return totalLines;
	}

	public int getLines() {
		return lines;
	}

	public Penalties getPenalties() {
		return penalties;
	}

	/** Finished games, best first (see {@link Run#compareTo}). */
	public List<Run> getRuns() {
		List<Run> copy = new ArrayList<Run>(runs);
		Collections.sort(copy);
		return copy;
	}

	public int getGamesOver() {
		return gamesOver;
	}

	public int getGamesWon() {
		return gamesWon;
	}

	/** Stats of the most recently finished game (null before the first one). */
	public GameResult getLastGameResult() {
		return lastGameResult;
	}

	/** Outcome of a finished game. */
	public static class GameResult {
		private final boolean won;
		private final float score;
		private final int totalLines;
		private final int level;

		GameResult(boolean won, float score, int totalLines, int level) {
			this.won = won;
			this.score = score;
			this.totalLines = totalLines;
			this.level = level;
		}

		public boolean isWon() {
			return won;
		}

		public float getScore() {
			return score;
		}

		public int getTotalLines() {
			return totalLines;
		}

		public int getLevel() {
			return level;
		}
	}

	public long getPiecesPlaced() {
		return piecesPlaced;
	}
}