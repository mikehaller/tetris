package de.mhaller.tetris.core;

import java.util.List;
import java.util.Random;

/**
 * Weights used by {@link Statistics#getScore()} to evaluate placements.
 * <p>
 * Core extraction of the former {@code Tetris.Penalties} inner class, with
 * unchanged semantics: when previous {@link Run}s are known, the weights are
 * recombined from the two best runs (a one-point crossover) plus small
 * random mutations — a simple genetic algorithm evolving better play styles
 * across games.
 */
public class Penalties {

	private static final Random random = new Random();

	public float holes = -3.73f;
	public float height = -2.31f;
	public float holesBelow = -1.0f;
	public float newHoles = -1.0f;

	public float completedRows = 3.60f;
	public float highY = 2.33f;
	public float boardmass = 1.63f;

	public Penalties() {
	}

	public Penalties(List<Run> runs) {
		generative(runs);
	}

	private void generative(List<Run> runs) {
		if (runs.size() > 1) {
			Penalties first = runs.get(0).penalties;
			Penalties second = runs.get(1).penalties;
			if (first == null) {
				throw new NullPointerException();
			}
			if (second == null) {
				throw new NullPointerException();
			}
			holes = random.nextBoolean() ? first.holes : second.holes;
			height = random.nextBoolean() ? first.height : second.height;
			completedRows = random.nextBoolean() ? first.completedRows : second.completedRows;
			highY = random.nextBoolean() ? first.highY : second.highY;
			boardmass = random.nextBoolean() ? first.boardmass : second.boardmass;
			holesBelow = random.nextBoolean() ? first.holesBelow : second.holesBelow;
			newHoles = random.nextBoolean() ? first.newHoles : second.newHoles;
		}

		if (random.nextBoolean()) {
			holes -= random.nextFloat();
		}
		if (random.nextBoolean()) {
			height -= random.nextFloat();
		}

		if (random.nextBoolean()) {
			completedRows += random.nextFloat();
		}
		if (random.nextBoolean()) {
			highY += random.nextFloat();
		}
		if (random.nextBoolean()) {
			boardmass += random.nextFloat();
		}
		if (random.nextBoolean()) {
			holesBelow += random.nextFloat();
		}
		if (random.nextBoolean()) {
			newHoles += random.nextFloat();
		}
	}

	@Override
	public String toString() {
		return String.format(
				"[Holes:%.2f Height:%.2f Completion:%.2f HighY:%.2f Boardmass:%.2f HolesBelow:%.2f NewHoles:%.2f]",
				holes, height, completedRows, highY, boardmass, holesBelow, newHoles);
	}
}