package de.mhaller.tetris.core;

/** Strategy for rotating a {@link TPiece} inside its bounding box. */
public interface Rotation {
	TPiece rotate(TPiece other);
}