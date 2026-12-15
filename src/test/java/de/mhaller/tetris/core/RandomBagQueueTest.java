package de.mhaller.tetris.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.Test;

class RandomBagQueueTest {

	@Test
	void seededQueuesAreReproducible() {
		RandomBagQueue a = new RandomBagQueue(new Random(7L));
		RandomBagQueue b = new RandomBagQueue(new Random(7L));

		for (int i = 0; i < 70; i++) {
			assertEquals(a.nextPiece(), b.nextPiece(), "piece " + i);
		}
	}

	@Test
	void everyBagContainsEachTetrominoExactlyOnce() {
		RandomBagQueue queue = new RandomBagQueue();
		for (int bag = 0; bag < 5; bag++) {
			Set<Integer> seen = new HashSet<Integer>();
			for (int i = 0; i < 7; i++) {
				int piece = queue.nextPiece();
				assertTrue(piece >= 0 && piece <= 6, "piece out of range: " + piece);
				assertTrue(seen.add(piece), "duplicate piece " + piece + " within one bag");
			}
			assertEquals(7, seen.size());
		}
	}

	@Test
	void firstPieceOfFreshBagIsNeverSOrZ() {
		// The legacy queue reshuffles until the first piece isn't S (4) or Z (6).
		RandomBagQueue queue = new RandomBagQueue();
		int first = queue.nextPiece();
		assertTrue(first != Tetrominos.S && first != Tetrominos.Z, "first piece was " + first);
	}

	@Test
	void lookAheadReturnsNextPiecesOfTheBag() {
		RandomBagQueue queue = new RandomBagQueue();
		queue.nextPiece(); // fills and drains the first bag

		int[] ahead = queue.lookAhead(3);
		Set<Integer> distinct = new HashSet<Integer>();
		for (int value : ahead) {
			distinct.add(value);
		}
		assertEquals(3, distinct.size());
		assertEquals(ahead[0], queue.nextPiece());
	}

	@Test
	void lookAheadIsValidatesCount() {
		RandomBagQueue queue = new RandomBagQueue();
		assertThrows(IllegalArgumentException.class, () -> queue.lookAhead(8));
	}
}