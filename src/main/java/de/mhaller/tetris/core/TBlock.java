package de.mhaller.tetris.core;

/**
 * A single 1x1 cell of a tetromino, or of the settled board.
 * <p>
 * Core extraction of the former {@code Tetris.TBlock} inner class, without
 * rendering/color concerns. {@code rowId}/{@code cellId} are the block's
 * position inside its 3x3 or 4x4 bounding box; {@code x}/{@code y} are the
 * piece's top-left position on the board and change while the piece moves.
 */
public class TBlock {

	public final int rowId;
	public final int cellId;

	/** Board column of this cell ({@code x + cellId}). */
	public int x;
	/** Board row of this cell ({@code y + rowId}). */
	public int y;

	public TBlock(int x, int y, int rowId, int cellId) {
		this.x = x;
		this.y = y;
		this.rowId = rowId;
		this.cellId = cellId;
	}

	public TBlock(TBlock other) {
		this(other.x, other.y, other.rowId, other.cellId);
	}

	public int boardX() {
		return x + cellId;
	}

	public int boardY() {
		return y + rowId;
	}
}