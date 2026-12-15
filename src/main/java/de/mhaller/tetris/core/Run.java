package de.mhaller.tetris.core;

/**
 * One finished game, recorded with the {@link Penalties} that produced it and
 * the total number of lines cleared, so the best runs can seed the next
 * generation of penalties. Sorted descending by {@code totalLines}.
 * <p>
 * Core extraction of the former {@code Tetris.Run} inner class.
 */
public class Run implements Comparable<Run> {

	final Penalties penalties;
	private final int totalLines;

	public Run(Penalties penalties, int totalLines) {
		this.penalties = penalties;
		this.totalLines = totalLines;
	}

	public Penalties getPenalties() {
		return penalties;
	}

	public int getTotalLines() {
		return totalLines;
	}

	@Override
	public int compareTo(Run o) {
		if (totalLines > o.totalLines)
			return -1;
		if (totalLines < o.totalLines)
			return +1;
		return 0;
	}

	@Override
	public String toString() {
		return String.format("Run[lines=%d penalties=%s]", totalLines, penalties);
	}
}