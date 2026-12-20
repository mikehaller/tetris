package de.mhaller.tetris.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

class PenaltiesTest {

	@Test
	void defaultsArePreservedWithinMutationRange() {
		// generative() may only mutate each weight by less than 1.0: holes and
		// height are decremented, all other weights incremented.
		Penalties penalties = new Penalties(Collections.<Run>emptyList());

		assertTrue(inRangeBelow(penalties.holes, -3.73f));
		assertTrue(inRangeBelow(penalties.height, -2.31f));
		assertTrue(inRangeAbove(penalties.holesBelow, -1.0f));
		assertTrue(inRangeAbove(penalties.newHoles, -1.0f));
		assertTrue(inRangeAbove(penalties.completedRows, 3.60f));
		assertTrue(inRangeAbove(penalties.highY, 2.33f));
		assertTrue(inRangeAbove(penalties.boardmass, 1.63f));
		assertTrue(inRangeBelow(penalties.bumpiness, -0.5f));
		assertTrue(inRangeBelow(penalties.wellSum, -0.5f));
		assertTrue(inRangeAbove(penalties.landingWidth, 0.5f));
		assertTrue(inRangeBelow(penalties.erosion, -0.3f));
		assertTrue(inRangeAbove(penalties.tetris, 1.5f));
		assertTrue(inRangeBelow(penalties.tetrisWaste, -0.8f));
	}

	@Test
	void recombinationDrawsFromParentRuns() {
		Penalties parentA = new Penalties();
		parentA.holes = -100.0f;
		Penalties parentB = new Penalties();
		parentB.holes = -200.0f;

		List<Run> runs = new ArrayList<Run>();
		runs.add(new Run(parentA, 10));
		runs.add(new Run(parentB, 5));

		Penalties child = new Penalties(runs);
		// Either parent's value or that value minus a mutation in [0, 1).
		boolean fromA = inRangeBelow(child.holes, -100.0f);
		boolean fromB = inRangeBelow(child.holes, -200.0f);
		assertTrue(fromA || fromB, "holes weight " + child.holes + " not derived from a parent run");
	}

	@Test
	void toStringMentionsAllWeights() {
		String s = new Penalties().toString();
		assertTrue(s.contains("Holes") && s.contains("Height") && s.contains("Completion") && s.contains("HighY")
				&& s.contains("Boardmass") && s.contains("HolesBelow") && s.contains("NewHoles")
				&& s.contains("Bumpiness") && s.contains("WellSum") && s.contains("Landing")
				&& s.contains("Erosion") && s.contains("Tetris"));
	}

	@Test
	void csvRoundTrip() {
		Penalties original = new Penalties(1.5f, -2.5f, 3.5f, 4.5f, 5.5f, -6.5f, 7.5f);
		Penalties parsed = Penalties.parse(original.toCsv());

		assertEquals(original.holes, parsed.holes, 1e-4f);
		assertEquals(original.height, parsed.height, 1e-4f);
		assertEquals(original.completedRows, parsed.completedRows, 1e-4f);
		assertEquals(original.highY, parsed.highY, 1e-4f);
		assertEquals(original.boardmass, parsed.boardmass, 1e-4f);
		assertEquals(original.holesBelow, parsed.holesBelow, 1e-4f);
		assertEquals(original.newHoles, parsed.newHoles, 1e-4f);
		assertEquals(original.landingWidth, parsed.landingWidth, 1e-4f);
		assertEquals(original.erosion, parsed.erosion, 1e-4f);
		assertEquals(original.tetris, parsed.tetris, 1e-4f);
		assertEquals(original.tetrisWaste, parsed.tetrisWaste, 1e-4f);
	}

	@Test
	void seededEvolutionIsReproducible() {
		List<Run> runs = new ArrayList<Run>();
		runs.add(new Run(new Penalties(), 10));
		runs.add(new Run(new Penalties(), 5));

		Penalties.setRandomSeed(42L);
		Penalties first = new Penalties(runs);
		Penalties.setRandomSeed(42L);
		Penalties second = new Penalties(runs);
		Penalties.setRandomSeed(System.nanoTime()); // restore non-determinism

		assertEquals(first.toCsv(), second.toCsv());
	}

	private static boolean inRangeBelow(float value, float base) {
		return value <= base && value > base - 1.0f;
	}

	private static boolean inRangeAbove(float value, float base) {
		return value >= base && value < base + 1.0f;
	}
}