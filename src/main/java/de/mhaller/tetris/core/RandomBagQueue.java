package de.mhaller.tetris.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Standard 7-bag randomizer: every group of 7 pieces contains each
 * tetromino exactly once. Extracted from the former
 * {@code Tetris.TestrisRandomBagQueue} (renamed, behavior unchanged,
 * including the shuffle hack that keeps the first piece of a fresh bag from
 * being an S or Z).
 */
public class RandomBagQueue implements TetrisQueue {

	private final Random random;

	private final List<Integer> bag = new ArrayList<Integer>();
	private boolean first = true;

	public RandomBagQueue() {
		this(new Random());
	}

	public RandomBagQueue(Random random) {
		this.random = random;
	}

	@Override
	public int nextPiece() {
		if (bag.size() < 7) {
			produce();
		}
		if (first) {
			first = false;
			while (bag.get(0) == Tetrominos.S || bag.get(0) == Tetrominos.Z) {
				Collections.shuffle(bag, random);
			}
		}
		return bag.remove(0);
	}

	private void produce() {
		List<Integer> newBag = new ArrayList<Integer>();
		for (int i = 0; i < 7; i++) {
			newBag.add(Integer.valueOf(i));
		}
		Collections.shuffle(newBag, random);
		bag.addAll(newBag);
	}

	@Override
	public int[] lookAhead(int count) {
		if (count > 7)
			throw new IllegalArgumentException("Look-Ahead must not be greater than 7: " + count);
		if (count > bag.size())
			throw new IllegalArgumentException("Look-Ahead larger than available pieces in bag: " + count + " > "
					+ bag.size());
		int[] result = new int[count];
		for (int i = 0; i < result.length; i++) {
			result[i] = bag.get(i);
		}
		return result;
	}
}