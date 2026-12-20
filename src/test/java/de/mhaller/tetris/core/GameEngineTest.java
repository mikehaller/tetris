package de.mhaller.tetris.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GameEngineTest {

	/** Queue that always delivers the I piece, for deterministic tests. */
	private static class IFixedQueue implements TetrisQueue {
		@Override
		public int nextPiece() {
			return Tetrominos.I;
		}

		@Override
		public int[] lookAhead(int count) {
			return new int[count];
		}
	}

	private static GameEngine iPieceEngine() {
		return new GameEngine(new IFixedQueue());
	}

	private static GameEngine iPieceEngine(TetrisQueue queue, Penalties penalties) {
		return new GameEngine(queue, penalties);
	}

	@Test
	void spawnsIpieceAtTopCenter() {
		GameEngine engine = iPieceEngine();
		TPiece piece = engine.getPiece();

		assertEquals(Tetrominos.I, piece.getTetromino());
		assertEquals(3, piece.getX());
		assertEquals(0, piece.getY());
		assertTrue(engine.getBoard().getSettledBlocks().isEmpty());
	}

	@Test
	void gravityTickMovesPieceAndEventuallyFreezes() {
		GameEngine engine = iPieceEngine();

		engine.update((long) GameEngine.INITIAL_TIMEOUT_MS + 1);
		assertEquals(1, engine.getPiece().getY());

		// 28 more ticks: 27 moves bring the I piece (rowId 1) to y = 28, the
		// 28th freezes it and spawns the next piece.
		for (int i = 0; i < 28; i++) {
			engine.update((long) GameEngine.INITIAL_TIMEOUT_MS + 1);
		}
		assertEquals(4, engine.getBoard().getSettledBlocks().size());
		assertEquals(0, engine.getPiece().getY(), "a fresh piece spawned");
	}

	@Test
	void completingARowScoresAndCountsLines() {
		GameEngine engine = iPieceEngine();

		// Bottom row filled except columns 3..6, where the I piece lands.
		for (int x = 0; x < 3; x++) {
			engine.getBoard().lockBlock(x, Board.FIELD_HEIGHT - 1, 0, 0);
		}
		for (int x = 7; x < Board.FIELD_WIDTH; x++) {
			engine.getBoard().lockBlock(x, Board.FIELD_HEIGHT - 1, 0, 0);
		}

		engine.hardDrop();

		assertEquals(1, engine.getTotalLines());
		assertEquals(100.0f + 2.0f, engine.getScore(), 0.001f); // 100 * level + hard-drop bonus
		assertEquals(4, engine.getRemaining()); // goal 5, one line cleared
	}

	@Test
	void gameOverRecordsRunAndRestartsWithEvolvedPenalties() {
		GameEngine engine = iPieceEngine();

		// Block the I piece's spawn cells (row 1, columns 3..6).
		for (int x = 3; x <= 6; x++) {
			engine.getBoard().lockBlock(x, 1, 0, 0);
		}

		engine.hardDrop(); // triggers newPiece() -> no spawn space -> game over

		assertEquals(1, engine.getGamesOver());
		assertEquals(1, engine.getRuns().size());

		GameEngine.GameResult result = engine.getLastGameResult();
		assertFalse(result.isWon());
		assertEquals(0, result.getTotalLines());

		// Fresh game: empty board and a fresh piece.
		assertTrue(engine.getBoard().getSettledBlocks().isEmpty());
		assertEquals(Tetrominos.I, engine.getPiece().getTetromino());
		assertEquals(0, engine.getScore());
	}

	@Test
	void autoTurnPlacesEveryPiece() {
		GameEngine engine = new GameEngine();
		for (int i = 0; i < 50; i++) {
			engine.playAutoTurn();
		}
		assertEquals(50, engine.getPiecesPlaced());
		assertTrue(engine.getScore() >= 0);
	}

	@Test
	void bestStrategyUsesTheRightmostColumn() {
		GameEngine engine = iPieceEngine();
		// Gap at columns 6..9: only reachable by moving right into column 9.
		for (int x = 0; x < 6; x++) {
			engine.getBoard().lockBlock(x, Board.FIELD_HEIGHT - 1, 0, 0);
		}

		engine.playAutoTurn();

		assertEquals(1, engine.getTotalLines());
	}

	@Test
	void legacyAutoTurnPlacesExactlyOnePiece() {
		GameEngine engine = iPieceEngine();

		engine.playLegacyAutoTurn();

		assertEquals(1, engine.getPiecesPlaced());
		assertEquals(4, engine.getBoard().getSettledBlocks().size());
	}

	@Test
	void initialPenaltiesApplyUntilTheFirstGameOver() {
		Penalties initial = Penalties.parse("-3.73,-2.31,3.60,2.33,1.63,-1.00,-1.00,-0.50,-0.50,0.50,-0.30,1.50,-0.80");
		GameEngine engine = iPieceEngine(new RandomBagQueue(new java.util.Random(1L)), initial);

		assertEquals(initial.toCsv(), engine.getPenalties().toCsv());

		// Block the spawn -> game over -> the run is recorded and evolution takes over.
		for (int x = 3; x <= 6; x++) {
			engine.getBoard().lockBlock(x, 1, 0, 0);
		}
		engine.hardDrop();

		assertEquals(1, engine.getGamesOver());
	}

	@Test
	void lookaheadStillCompletesARow() {
		GameEngine engine = iPieceEngine();
		for (int x = 0; x < 6; x++) {
			engine.getBoard().lockBlock(x, Board.FIELD_HEIGHT - 1, 0, 0);
		}
		engine.setLookahead(1);

		engine.playAutoTurn();

		assertEquals(1, engine.getLookahead());
		assertEquals(1, engine.getTotalLines());
	}

	@Test
	void lookaheadRunsOnBusyBoards() {
		GameEngine engine = new GameEngine();
		engine.setLookahead(2);

		for (int i = 0; i < 30; i++) {
			engine.playAutoTurn();
		}

		assertEquals(30, engine.getPiecesPlaced());
	}

	@Test
	void bestStrategyPrefersCompletingARow() {
		GameEngine engine = iPieceEngine();

		// Fill the bottom row except columns 3..6, where the dropped I piece
		// lands: the AI must find that completion.
		for (int x = 0; x < 3; x++) {
			engine.getBoard().lockBlock(x, Board.FIELD_HEIGHT - 1, 0, 0);
		}
		for (int x = 7; x < Board.FIELD_WIDTH; x++) {
			engine.getBoard().lockBlock(x, Board.FIELD_HEIGHT - 1, 0, 0);
		}

		Statistics best = engine.calculateBestStrategy();
		assertEquals(1, best.getCompleteRows());

		engine.apply(best);
		engine.hardDrop();
		assertEquals(1, engine.getTotalLines());
	}
}