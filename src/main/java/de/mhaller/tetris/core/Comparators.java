package de.mhaller.tetris.core;

import java.util.Comparator;

/**
 * Placement comparators extracted from the former {@code Tetris} inner
 * classes. All sort "worst first" (the caller picks the last element, or
 * sorts and takes the head of an inverted comparator); the legacy
 * {@code GameEngine} path sorts with {@link ScoreComparator} and takes the
 * first element.
 */
public final class Comparators {

	private Comparators() {
	}

	/** Prefer placements with fewer new holes, then more completed rows. */
	public static class StackingComparator implements Comparator<Statistics> {
		@Override
		public int compare(Statistics o1, Statistics o2) {
			if (o1.getNumberOfNewHoles() > o2.getNumberOfNewHoles()) {
				return +1;
			}
			if (o1.getNumberOfNewHoles() < o2.getNumberOfNewHoles()) {
				return -1;
			}
			if (o1.getCompleteRows() > o2.getCompleteRows()) {
				return -1;
			}
			if (o1.getCompleteRows() < o2.getCompleteRows()) {
				return +1;
			}
			return 0;
		}
	}

	/** Prefer completed rows, then low stacks, then few new holes. */
	public static class PreferCompleteRowsComparator implements Comparator<Statistics> {
		@Override
		public int compare(Statistics o1, Statistics o2) {
			if (o1.getCompleteRows() > o2.getCompleteRows()) {
				return -1;
			}
			if (o1.getCompleteRows() < o2.getCompleteRows()) {
				return +1;
			}
			if (o1.getHeight() > o2.getHeight()) {
				return +1;
			}
			if (o1.getHeight() < o2.getHeight()) {
				return -1;
			}
			if (o1.getNumberOfNewHoles() > o2.getNumberOfNewHoles()) {
				return +1;
			}
			if (o1.getNumberOfNewHoles() < o2.getNumberOfNewHoles()) {
				return -1;
			}
			return 0;
		}
	}

	/** Prefer placements that don't dig holes below the tile. */
	public static class PreventGapsComparator implements Comparator<Statistics> {
		@Override
		public int compare(Statistics o1, Statistics o2) {

			// Only if there are more than 1 gaps below
			if (o1.getNumberOfHolesBelowTile() > 1 || o2.getNumberOfHolesBelowTile() > 1) {
				if (o1.getNumberOfHolesBelowTile() > o2.getNumberOfHolesBelowTile()) {
					return +1;
				}
				if (o1.getNumberOfHolesBelowTile() < o2.getNumberOfHolesBelowTile()) {
					return -1;
				}
			}

			if (o1.getNumberOfNewHoles() > o2.getNumberOfNewHoles()) {
				return +1;
			}
			if (o1.getNumberOfNewHoles() < o2.getNumberOfNewHoles()) {
				return -1;
			}

			if (o1.getHeight() > o2.getHeight()) {
				return +1;
			}
			if (o1.getHeight() < o2.getHeight()) {
				return -1;
			}

			if (o1.getHighY() > o2.getHighY()) {
				return -1;
			}
			if (o1.getHighY() < o2.getHighY()) {
				return +1;
			}

			if (o1.getHoles() > o2.getHoles()) {
				return +1;
			}
			if (o1.getHoles() < o2.getHoles()) {
				return -1;
			}

			return 0;
		}
	}

	/** Prefer the highest weighted score. */
	public static class ScoreComparator implements Comparator<Statistics> {
		@Override
		public int compare(Statistics o1, Statistics o2) {
			if (o1.getScore() > o2.getScore())
				return -1;
			if (o1.getScore() < o2.getScore())
				return +1;
			return 0;
		}
	}
}