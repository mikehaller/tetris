package de.mhaller.tetris.core;

import java.util.List;

/**
 * Evaluation of a candidate placement of the current piece: board features
 * (holes, height, completed rows, ...) weighted by {@link Penalties} into a
 * score used to pick the best move.
 * <p>
 * Core extraction of the former {@code Tetris.Statistics} inner class, with
 * unchanged semantics.
 */
public class Statistics {

	private final Penalties penalties;
	private final int rotation;
	private final int move;
	private final TPiece piece;

	private final int _completeRows;
	private final int _holes;
	private final int highestY;
	private final int _boardMass;
	private final int _numberOfHolesBelowTile;
	private final int _numberOfNewHoles;
	private final int _height;

	private final boolean[][] hasAt = new boolean[Board.FIELD_HEIGHT][Board.FIELD_WIDTH];

	public Statistics(Penalties penalties, int rotation, int move, List<TBlock> existingBlocks, TPiece piece) {
		for (int row = 0; row < Board.FIELD_HEIGHT; row++) {
			hasAt[row] = new boolean[Board.FIELD_WIDTH];
		}

		this.penalties = penalties;
		this.rotation = rotation;
		this.move = move;
		this.highestY = piece.getHighestY();
		this.piece = piece;

		for (TBlock existing : existingBlocks) {
			hasAt[existing.y + existing.rowId][existing.x + existing.cellId] = true;
		}
		int holesBefore = calculateHolesBelowNewTile();
		for (TBlock existing : piece.blocks) {
			hasAt[existing.y + existing.rowId][existing.x + existing.cellId] = true;
		}
		int holesAfter = calculateHolesBelowNewTile();

		int holes = 0;
		int boardMass = 0;
		int height = 0;
		for (int column = 0; column < Board.FIELD_WIDTH; column++) {
			int startRow = -1;
			for (int row = 0; row < Board.FIELD_HEIGHT; row++) {
				if (startRow == -1 && hasAt[row][column]) {
					startRow = row;
				}
				if (startRow != -1 && !hasAt[row][column]) {
					holes++;
				}
				// Height (only columns that actually have blocks; the legacy
				// code also counted empty columns, reporting height 31 for
				// them and drowning the feature in noise).
				if (startRow != -1 && Board.FIELD_HEIGHT - startRow > height) {
					height = Board.FIELD_HEIGHT - startRow;
				}
				boardMass += row * row * row;
			}
		}

		_height = height;
		_boardMass = boardMass - (100000 * holes);
		_holes = holes;
		_completeRows = checkForCompletedRows();
		_numberOfHolesBelowTile = calculateHolesBelowNewTile();
		_numberOfNewHoles = holesAfter - holesBefore;
	}

	private int calculateHolesBelowNewTile() {
		int holes = 0;
		for (int column = piece.getMinX(); column <= piece.getMaxX(); column++) {
			for (int row = piece.getMaxY(); row < Board.FIELD_HEIGHT; row++) {
				if (!hasAt[row][column]) {
					holes++;
				}
			}
		}
		return holes;
	}

	private int checkForCompletedRows() {
		int rowsDestroyed = 0;
		for (int row = 0; row < Board.FIELD_HEIGHT; row++) {
			if (checkForCompletedRow(row)) {
				rowsDestroyed++;
			}
		}
		return rowsDestroyed;
	}

	private boolean checkForCompletedRow(int row) {
		for (int cell = 0; cell < Board.FIELD_WIDTH; cell++) {
			if (!hasAt[row][cell]) {
				return false;
			}
		}
		return true;
	}

	public int getScore() {
		int score = 0;

		score += penalties.holes * getHoles();
		score += penalties.height * getHeight();
		score += penalties.completedRows * getCompleteRows();
		score += penalties.highY * getHighY();
		score += penalties.holesBelow * getNumberOfHolesBelowTile();
		score += penalties.newHoles * getNumberOfNewHoles();

		// score += getAlignedment();

		// VERY large numbers :(
		// score += penalties.boardmass * getBoardMass();

		return score;
	}

	public int getNumberOfNewHoles() {
		return _numberOfNewHoles;
	}

	public int getNumberOfHolesBelowTile() {
		return _numberOfHolesBelowTile;
	}

	public int getHighY() {
		return highestY;
	}

	public int getCompleteRows() {
		return _completeRows;
	}

	public int getHoles() {
		return _holes;
	}

	private int getBoardMass() {
		return _boardMass;
	}

	public int getHeight() {
		return _height;
	}

	public int getMove() {
		return move;
	}

	public int getRotation() {
		return rotation;
	}

	@Override
	public String toString() {
		return "Statistics [_completeRows=" + _completeRows + ", _holes=" + _holes + ", _height=" + _height
				+ ", highestY=" + highestY + ", _boardMass=" + _boardMass + ", _numberOfHolesBelowTile="
				+ _numberOfHolesBelowTile + ", _numberOfNewHoles=" + _numberOfNewHoles + "]";
	}
}