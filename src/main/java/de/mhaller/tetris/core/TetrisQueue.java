package de.mhaller.tetris.core;

/** Source of the next tetromino type (0..6, see {@link Tetrominos}). */
public interface TetrisQueue {

	int nextPiece();

	int[] lookAhead(int count);
}