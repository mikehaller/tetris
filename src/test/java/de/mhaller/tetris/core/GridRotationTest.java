package de.mhaller.tetris.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

class GridRotationTest {

	@Test
	void rotatesIpieceClockwiseIn4x4Box() {
		TPiece piece = Tetrominos.create(Tetrominos.I, 3, 0);
		TPiece rotated = piece.rotateClockwise();

		// (rowId, cellId) -> (cellId, 3 - rowId): the horizontal I bar becomes
		// a vertical bar in column 2 of the 4x4 box.
		Set<String> cells = cells(rotated);
		Set<String> expected = new HashSet<String>();
		for (int row = 0; row < 4; row++) {
			expected.add(row + ",2");
		}
		assertEquals(expected, cells);
	}

	@Test
	void rotatesTpieceClockwiseIn3x3Box() {
		TPiece piece = Tetrominos.create(Tetrominos.T, 3, 0);
		TPiece rotated = piece.rotateClockwise();

		// T at (0,1),(1,0),(1,1),(1,2) -> (1,2),(0,1),(1,1),(2,1)
		Set<String> cells = cells(rotated);
		Set<String> expected = new HashSet<String>();
		expected.add("1,2");
		expected.add("0,1");
		expected.add("1,1");
		expected.add("2,1");
		assertEquals(expected, cells);
	}

	@Test
	void fourRotationsReturnToStart() {
		TPiece piece = Tetrominos.create(Tetrominos.L, 3, 0);
		Set<String> original = cells(piece);

		TPiece current = piece;
		for (int i = 0; i < 4; i++) {
			current = current.rotateClockwise();
		}
		assertEquals(original, cells(current));
	}

	@Test
	void rotationKeepsPositionAndBlockCount() {
		TPiece piece = Tetrominos.create(Tetrominos.S, 4, 2);
		TPiece rotated = piece.rotateClockwise();

		assertEquals(4, count(rotated));
		assertEquals(piece.getX(), rotated.getX());
		assertEquals(piece.getY(), rotated.getY());
	}

	private static Set<String> cells(TPiece piece) {
		Set<String> cells = new HashSet<String>();
		for (TBlock block : piece) {
			cells.add(block.rowId + "," + block.cellId);
		}
		return cells;
	}

	private static int count(TPiece piece) {
		int n = 0;
		for (TBlock ignored : piece) {
			n++;
		}
		return n;
	}
}