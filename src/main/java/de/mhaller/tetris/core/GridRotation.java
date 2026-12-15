package de.mhaller.tetris.core;

/**
 * Generic clockwise rotation inside an n x n bounding box.
 * <p>
 * Replaces the former {@code Tetris.Clockwise4x4Rotation} and
 * {@code Tetris.Clockwise3x3Rotation} inner classes: both map a block at
 * {@code (rowId, cellId)} to {@code (cellId, n - 1 - rowId)}, they only
 * differed in the box size (and in the verbose per-cell dispatch, which
 * this collapses to the equivalent formula).
 */
public class GridRotation implements Rotation {

	private final int size;

	public GridRotation(int size) {
		this.size = size;
	}

	/** Rotation for 4x4 bounding boxes (I piece). */
	public static Rotation clockwise4x4() {
		return new GridRotation(4);
	}

	/** Rotation for 3x3 bounding boxes (J, L, O, S, T, Z pieces). */
	public static Rotation clockwise3x3() {
		return new GridRotation(3);
	}

	public TPiece rotate(TPiece other) {
		TPiece piece = new TPiece(other);
		piece.blocks.clear();
		for (TBlock block : other) {
			piece.blocks.add(new TBlock(piece.x, piece.y, block.cellId, size - 1 - block.rowId));
		}
		return piece;
	}
}