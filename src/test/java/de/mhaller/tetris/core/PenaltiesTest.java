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
				&& s.contains("Boardmass") && s.contains("HolesBelow") && s.contains("NewHoles"));
	}

	private static boolean inRangeBelow(float value, float base) {
		return value <= base && value > base - 1.0f;
	}

	private static boolean inRangeAbove(float value, float base) {
		return value >= base && value < base + 1.0f;
	}
}