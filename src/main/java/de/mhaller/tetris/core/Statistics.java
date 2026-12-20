package de.mhaller.tetris.core;

import java.util.Arrays;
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
	private final int _bumpiness;
	private final int _wellSum;
	private final int _landingWidth;
	private final int _erosion;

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
		int[] columnHeights = new int[Board.FIELD_WIDTH];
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
			columnHeights[column] = startRow == -1 ? 0 : Board.FIELD_HEIGHT - startRow;
		}

		_height = height;
		_boardMass = boardMass - (100000 * holes);
		_holes = holes;
		_completeRows = checkForCompletedRows();
		_numberOfHolesBelowTile = calculateHolesBelowNewTile();
		_numberOfNewHoles = holesAfter - holesBefore;
		_bumpiness = calculateBumpiness(columnHeights);
		_wellSum = calculateWellSum(columnHeights);

		// Landing width / erosion (issue #3): the piece is passed at its resting
		// position (GameEngine drops before constructing Statistics). A footprint
		// column counts as "landed" when its bottom cell rests directly on the
		// support below (or the floor); columns whose bottom cell hovers above a
		// lower support contribute the cavity between them to erosion.
		int[] pieceBottom = new int[Board.FIELD_WIDTH];
		int[] supportTop = new int[Board.FIELD_WIDTH];
		Arrays.fill(pieceBottom, -1);
		Arrays.fill(supportTop, Board.FIELD_HEIGHT);
		for (TBlock existing : existingBlocks) {
			supportTop[existing.x + existing.cellId] = Math.min(supportTop[existing.x + existing.cellId],
					existing.y + existing.rowId);
		}
		for (TBlock block : piece.blocks) {
			pieceBottom[block.x + block.cellId] = Math.max(pieceBottom[block.x + block.cellId],
					block.y + block.rowId);
		}
		int landingWidth = 0;
		int erosion = 0;
		for (int column = 0; column < Board.FIELD_WIDTH; column++) {
			if (pieceBottom[column] == -1) {
				continue;
			}
			if (pieceBottom[column] == Board.FIELD_HEIGHT - 1) {
				landingWidth++;
				continue;
			}
			if (supportTop[column] == Board.FIELD_HEIGHT) {
				continue; // still dropping over an empty column: no cavity yet
			}
			int gap = supportTop[column] - pieceBottom[column] - 1;
			if (gap == 0) {
				landingWidth++;
			} else if (gap > 0) {
				erosion += gap;
			}
		}
		_landingWidth = landingWidth;
		_erosion = erosion;
	}

	/** Sum of absolute height differences between adjacent columns. */
	static int calculateBumpiness(int[] columnHeights) {
		int bumpiness = 0;
		for (int c = 0; c < columnHeights.length - 1; c++) {
			bumpiness += Math.abs(columnHeights[c] - columnHeights[c + 1]);
		}
		return bumpiness;
	}

	/**
	 * Number of empty cells covered on both sides ("wells"): for each column,
	 * the cells above its own surface up to the lower of its two neighbours'
	 * surfaces are covered by blocks on both sides. Out-of-board neighbours
	 * never count.
	 */
	static int calculateWellSum(int[] columnHeights) {
		int wells = 0;
		for (int c = 1; c < columnHeights.length - 1; c++) {
			int covered = Math.min(columnHeights[c - 1], columnHeights[c + 1]) - columnHeights[c];
			if (covered > 0) {
				wells += covered;
			}
		}
		return wells;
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
		score += penalties.bumpiness * getBumpiness();
		score += penalties.wellSum * getWellSum();
		score += penalties.landingWidth * getLandingWidth();
		score += penalties.erosion * getErosion();

		// Tetris-seeking bias (issue #3): reward real tetris clears, and
		// penalize spending rows on partial clears while a tetris well is open.
		int rows = getCompleteRows();
		if (rows == 4) {
			score += penalties.tetris;
		} else if (rows > 0 && getWellSum() >= 4) {
			score += penalties.tetrisWaste * rows;
		}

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

	public int getBumpiness() {
		return _bumpiness;
	}

	public int getWellSum() {
		return _wellSum;
	}

	public int getLandingWidth() {
		return _landingWidth;
	}

	public int getErosion() {
		return _erosion;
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