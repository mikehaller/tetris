package de.mhaller.tetris.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class BoardTest {

	@Test
	void frozenPieceIsSettledAndOccupiesCells() {
		Board board = new Board();
		TPiece piece = Tetrominos.create(Tetrominos.O, 3, 0);
		board.freeze(piece);

		assertEquals(4, board.getSettledBlocks().size());
		// O blocks: (rowId 0..1, cellId 0..1) at (3, 0)
		assertTrue(board.isOccupied(3, 0));
		assertTrue(board.isOccupied(4, 1));
		// Height is measured from the bottom: a piece at the top spans the
		// whole field height (legacy semantics).
		assertEquals(Board.FIELD_HEIGHT, board.getHeight());
	}

	@Test
	void completedRowIsRemovedAndBlocksAboveShiftDown() {
		Board board = new Board();
		// Bottom row cells 0..5 and 8..9, plus a block on row 28 column 0.
		for (int x = 0; x < 6; x++) {
			board.lockBlock(x, Board.FIELD_HEIGHT - 1, 0, 0);
		}
		for (int x = 8; x < Board.FIELD_WIDTH; x++) {
			board.lockBlock(x, Board.FIELD_HEIGHT - 1, 0, 0);
		}
		board.lockBlock(0, Board.FIELD_HEIGHT - 2, 0, 0);

		// Drop an S piece (blocks (0,1),(0,2),(1,0),(1,1)) so its lower row
		// covers columns 6 and 7 of the bottom row.
		TPiece piece = Tetrominos.create(Tetrominos.S, 6, 0);
		board.dropNoFreeze(piece);
		assertEquals(Board.FIELD_HEIGHT - 2, piece.getY());
		board.freeze(piece);

		int rowsDestroyed = board.checkForCompletedRows();
		assertEquals(1, rowsDestroyed);

		// The upper S blocks (row 28, columns 7+8) shifted down to row 29,
		// the old row-28 block shifted from row 28 to row 29.
		assertFalse(board.isOccupied(0, 28));
		assertTrue(board.isOccupied(0, 29));
		assertTrue(board.isOccupied(7, 29));
		assertTrue(board.isOccupied(8, 29));
	}

	@Test
	void cannotMoveDownAtBottom() {
		Board board = new Board();
		TPiece piece = Tetrominos.create(Tetrominos.I, 3, 0);
		while (board.canMoveDown(piece)) {
			piece.moveDown();
		}
		assertFalse(board.canMoveDown(piece));
		// I piece rowId is 1, so y + 1 == FIELD_HEIGHT - 1 at the bottom.
		assertEquals(Board.FIELD_HEIGHT - 2, piece.getY());
	}

	@Test
	void dropLandsOnTopOfStack() {
		Board board = new Board();
		board.lockBlock(4, Board.FIELD_HEIGHT - 1, 0, 0); // column 4, bottom row

		TPiece piece = Tetrominos.create(Tetrominos.O, 3, 0); // occupies columns 3+4
		board.dropNoFreeze(piece);

		// O is 2 rows tall; it must rest on top of the stack: bottom at row 28.
		assertEquals(Board.FIELD_HEIGHT - 3, piece.getY());
		assertFalse(board.canMoveDown(piece));
	}

	@Test
	void hasSpaceForRejectsOccupiedAndOutOfBounds() {
		Board board = new Board();
		board.lockBlock(5, 1, 0, 0);

		// I piece at x=3 occupies row 1, columns 3..6 -> overlaps column 5.
		assertFalse(board.hasSpaceFor(Tetrominos.create(Tetrominos.I, 3, 0)));

		// I piece at x=0 occupies row 1, columns 0..3 -> free.
		assertTrue(board.hasSpaceFor(Tetrominos.create(Tetrominos.I, 0, 0)));
		// Column 9 (rightmost) is a legal target: x=6 -> columns 6..9.
		assertTrue(board.hasSpaceFor(Tetrominos.create(Tetrominos.I, 6, 0)));
		// x=7 would put a block in column 10 -> out of bounds.
		assertFalse(board.hasSpaceFor(Tetrominos.create(Tetrominos.I, 7, 0)));
	}

	@Test
	void hasSpaceForAcceptsPieceRestingOnTheBottomRow() {
		Board board = new Board();
		// I piece (rowId 1) at y=28 rests with its blocks on row 29.
		assertTrue(board.hasSpaceFor(Tetrominos.create(Tetrominos.I, 3, 28)));
	}
}