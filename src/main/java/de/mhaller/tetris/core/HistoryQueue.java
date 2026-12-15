package de.mhaller.tetris.core;

import java.util.Random;

/**
 * Naive random queue that only avoids repeating one of the last 4 pieces.
 * Extracted from the former {@code Tetris.TetrisRandomQueueWithHistory};
 * look-ahead is unsupported (returns empty), as in the legacy class.
 */
public class HistoryQueue implements TetrisQueue {

	private final Random random = new Random();
	private final int[] history = new int[] { 6, 4, 6, 4 };

	@Override
	public int nextPiece() {
		int suggestion = random.nextInt(7);
		for (int trial = 0; trial < 6; trial++) {
			boolean inHistory = false;
			for (int entry = 0; entry < history.length; entry++) {
				if (history[entry] == suggestion) {
					inHistory = true;
				}
			}
			if (inHistory) {
				suggestion = random.nextInt(7);
			} else {
				break;
			}
		}
		System.arraycopy(history, 0, history, 1, 3);
		history[0] = suggestion;
		return suggestion;
	}

	@Override
	public int[] lookAhead(int count) {
		return new int[0];
	}
}