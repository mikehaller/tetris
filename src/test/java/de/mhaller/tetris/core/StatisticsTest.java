package de.mhaller.tetris.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class StatisticsTest {

	@Test
	void countsHolesUnderAndAroundThePiece() {
		Board board = new Board();
		// Column 0 filled at the bottom, column 1 has a 2-cell gap below it.
		board.lockBlock(0, 29, 0, 0);
		board.lockBlock(1, 27, 0, 0);

		// O piece at (7, 20): occupies columns 7+8, rows 20+21.
		TPiece piece = Tetrominos.create(Tetrominos.O, 7, 20);

		Statistics stats = new Statistics(new Penalties(), 0, 0, board.getSettledBlocks(), piece);

		// Column 1: rows 28+29 empty -> 2 holes.
		// Columns 7 and 8: piece tops at row 20, rows 22..29 empty -> 8 holes each.
		assertEquals(2 + 2 * 8, stats.getHoles());
		assertEquals(21, stats.getHighY());
		assertEquals(0, stats.getCompleteRows());
	}

	@Test
	void detectsCompletedRowUnderThePiece() {
		Board board = new Board();
		// Bottom row cells 0..7 filled; O piece at (8, 28) covers cells 8+9 of
		// the bottom row via its lower blocks.
		for (int x = 0; x < 8; x++) {
			board.lockBlock(x, 29, 0, 0);
		}
		TPiece piece = Tetrominos.create(Tetrominos.O, 8, 28);

		Statistics stats = new Statistics(new Penalties(), 0, 0, board.getSettledBlocks(), piece);

		assertEquals(1, stats.getCompleteRows());
	}

	@Test
	void scoreUsesPenaltyWeights() {
		Penalties penalties = new Penalties();
		penalties.holes = 0;
		penalties.height = 0;
		penalties.completedRows = 100;
		penalties.highY = 0;
		penalties.holesBelow = 0;
		penalties.newHoles = 0;
		penalties.bumpiness = 0;
		penalties.wellSum = 0;

		Board board = new Board();
		for (int x = 0; x < 8; x++) {
			board.lockBlock(x, 29, 0, 0);
		}
		TPiece piece = Tetrominos.create(Tetrominos.O, 8, 28);

		Statistics stats = new Statistics(penalties, 0, 0, board.getSettledBlocks(), piece);

		assertEquals(100, stats.getScore());
	}

	@Test
	void negativeHoleWeightLowersScore() {
		Penalties clean = new Penalties();
		clean.holes = -10;
		clean.height = 0;
		clean.completedRows = 0;
		clean.highY = 0;
		clean.holesBelow = 0;
		clean.newHoles = 0;

		Board board = new Board();
		board.lockBlock(1, 27, 0, 0); // creates holes under nothing else
		TPiece piece = Tetrominos.create(Tetrominos.O, 7, 20);

		int scoreWithHoles = new Statistics(clean, 0, 0, board.getSettledBlocks(), piece).getScore();

		Board empty = new Board();
		int scoreWithoutHoles = new Statistics(clean, 0, 0, empty.getSettledBlocks(), piece).getScore();

		assertTrue(scoreWithHoles < scoreWithoutHoles,
				"holes should reduce the score with a negative weight");
	}

	@Test
	void bumpinessAndWellSumFeatures() {
		// Heights per column: a 1-wide well of depth 4 between two towers.
		int[] heights = { 5, 1, 5, 0, 0, 0, 0, 0, 0, 0 };

		assertEquals(13, Statistics.calculateBumpiness(heights)); // |5-1| + |1-5| + |5-0|
		assertEquals(4, Statistics.calculateWellSum(heights)); // min(5,5) - 1

		// Flat board: no bumpiness, no wells.
		int[] flat = new int[10];
		assertEquals(0, Statistics.calculateBumpiness(flat));
		assertEquals(0, Statistics.calculateWellSum(flat));

		// Edge columns are never covered.
		int[] edges = { 9, 0, 0, 0, 0, 0, 0, 0, 0, 3 };
		assertEquals(0, Statistics.calculateWellSum(edges));
	}

	@Test
	void exposesMoveAndRotation() {
		Statistics stats = new Statistics(new Penalties(), 2, -3, new ArrayList<TBlock>(),
				Tetrominos.create(Tetrominos.T, 3, 0));
		assertEquals(2, stats.getRotation());
		assertEquals(-3, stats.getMove());
	}

	@Test
	void emptyColumnsDoNotInflateHeight() {
		// Piece O at (7, 20) on an otherwise empty board: only columns 7+8 have
		// blocks, top at row 20 -> height 10. The legacy code counted the eight
		// empty columns as height 31 each.
		TPiece piece = Tetrominos.create(Tetrominos.O, 7, 20);
		Statistics stats = new Statistics(new Penalties(), 0, 0, new ArrayList<TBlock>(), piece);

		assertEquals(10, stats.getHeight());
	}
}