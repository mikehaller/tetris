package de.mhaller.tetris.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * The playfield: settled blocks plus collision/movement rules.
 * <p>
 * Core extraction of the former {@code Tetris.TField} inner class; rendering
 * and color-tweaking ({@code render}, the flash-on-clear colors) were left
 * behind in the legacy GUI.
 */
public class Board {

	public static final int FIELD_WIDTH = 10;
	public static final int FIELD_HEIGHT = 30;

	private final List<TBlock> settledBlocks = new ArrayList<TBlock>();
	private final boolean[][] hasAt = new boolean[FIELD_HEIGHT][FIELD_WIDTH];
	private int height;

	public boolean canMoveLeft(TPiece piece) {
		for (TBlock block : piece) {
			if (piece.x <= 0) {
				return false;
			}
			if (block.cellId + piece.x <= 0) {
				return false;
			}
			if (hasAt[piece.y + block.rowId][piece.x + block.cellId - 1]) {
				return false;
			}
		}
		return true;
	}

	public boolean canMoveRight(TPiece piece) {
		for (TBlock block : piece) {
			if (block.cellId + piece.x >= FIELD_WIDTH - 1) {
				return false;
			}
			if (hasAt[piece.y + block.rowId][block.cellId + piece.x + 1]) {
				return false;
			}
		}
		return true;
	}

	public boolean canMoveUp(TPiece piece) {
		for (TBlock block : piece) {
			if (block.rowId + piece.y <= 0) {
				return false;
			}
			if (hasAt[piece.y + block.rowId - 1][piece.x + block.cellId]) {
				return false;
			}
		}
		return true;
	}

	public boolean canMoveDown(TPiece piece) {
		for (TBlock block : piece) {
			if (block.rowId + piece.y >= FIELD_HEIGHT - 1) {
				return false;
			}
			if (hasAt[piece.y + block.rowId + 1][piece.x + block.cellId]) {
				return false;
			}
		}
		return true;
	}

	public boolean hasSpaceFor(TPiece piece) {
		for (TBlock block : piece) {
			if (block.cellId + piece.x < 0) {
				return false;
			}
			if (block.cellId + piece.x >= FIELD_WIDTH) {
				return false;
			}
			if (block.rowId + piece.y < 0) {
				return false;
			}
			if (block.rowId + piece.y >= FIELD_HEIGHT) {
				return false;
			}
			if (hasAt[block.rowId + piece.y][block.cellId + piece.x]) {
				return false;
			}
		}
		return true;
	}

	/** Move the piece down until it cannot move any further (does not freeze it). */
	public void dropNoFreeze(TPiece piece) {
		while (canMoveDown(piece)) {
			piece.moveDown();
		}
	}

	/** Add the piece's blocks to the settled field and recompute the occupancy grid. */
	public void freeze(TPiece piece) {
		for (TBlock block : piece) {
			settledBlocks.add(block);
		}
		recalculateHasAt();
	}

	/** Deep copy with independent block objects (row shifts must not leak). */
	public Board copy() {
		Board copy = new Board();
		for (TBlock block : settledBlocks) {
			copy.settledBlocks.add(new TBlock(block));
		}
		copy.recalculateHasAt();
		return copy;
	}

	/**
	 * Remove all completed rows (shifting everything above them down) and
	 * return how many rows were destroyed.
	 */
	public int checkForCompletedRows() {
		int rowsDestroyed = 0;
		for (int row = 0; row < FIELD_HEIGHT; row++) {
			if (checkForCompletedRow(row)) {
				rowsDestroyed++;
			}
		}
		return rowsDestroyed;
	}

	private boolean checkForCompletedRow(int row) {
		for (int cell = 0; cell < FIELD_WIDTH; cell++) {
			if (!hasAt[row][cell]) {
				return false;
			}
		}
		removeRow(row);
		return true;
	}

	private final List<TBlock> toBeRemoved = new ArrayList<TBlock>();

	private void removeRow(int row) {
		synchronized (settledBlocks) {
			toBeRemoved.clear();
			for (TBlock block : settledBlocks) {
				if (block.y + block.rowId == row) {
					toBeRemoved.add(block);
				}
			}
			if (toBeRemoved.size() != FIELD_WIDTH) {
				System.err.println("Wanted to remove more blocks than the field width: " + toBeRemoved.size());
			}
			settledBlocks.removeAll(toBeRemoved);
			for (TBlock block : settledBlocks) {
				if (block.y + block.rowId < row) {
					block.y++;
				}
			}
			recalculateHasAt();
		}
	}

	private void recalculateHasAt() {
		for (int row = 0; row < FIELD_HEIGHT; row++) {
			Arrays.fill(hasAt[row], false);
		}
		height = 0;
		for (TBlock block : settledBlocks) {
			hasAt[block.y + block.rowId][block.x + block.cellId] = true;
			if (FIELD_HEIGHT - (block.y + block.rowId) > height) {
				height = FIELD_HEIGHT - (block.y + block.rowId);
			}
		}
	}

	/**
	 * Place a single settled block directly (test/diagnostic helper; used by
	 * unit tests to construct board states).
	 */
	public void lockBlock(int x, int y, int rowId, int cellId) {
		settledBlocks.add(new TBlock(x, y, rowId, cellId));
		recalculateHasAt();
	}

	/** Height of the settled stack, measured from the bottom of the field. */
	public int getHeight() {
		return height;
	}

	/** Immutable view of the settled blocks. */
	public List<TBlock> getSettledBlocks() {
		return Collections.unmodifiableList(settledBlocks);
	}

	/** Whether the given board cell is occupied. */
	public boolean isOccupied(int x, int y) {
		if (x < 0 || x >= FIELD_WIDTH || y < 0 || y >= FIELD_HEIGHT) {
			return false;
		}
		return hasAt[y][x];
	}
}