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

	private static Random random = new Random();

	public float holes = -3.73f;
	public float height = -2.31f;
	public float holesBelow = -1.0f;
	public float newHoles = -1.0f;

	public float completedRows = 3.60f;
	public float highY = 2.33f;
	public float boardmass = 1.63f;

	/** New features (issue #3): surface unevenness and covered wells. */
	public float bumpiness = -0.5f;
	public float wellSum = -0.5f;

	/** Issue #3: stable wide landings, overhang cavities, tetris-seeking bias. */
	public float landingWidth = 0.5f;
	public float erosion = -0.3f;
	public float tetris = 1.5f;
	public float tetrisWaste = -0.8f;

	public Penalties() {
	}

	public Penalties(List<Run> runs) {
		generative(runs);
	}

	public Penalties(float holes, float height, float completedRows, float highY, float boardmass,
			float holesBelow, float newHoles) {
		this.holes = holes;
		this.height = height;
		this.completedRows = completedRows;
		this.highY = highY;
		this.boardmass = boardmass;
		this.holesBelow = holesBelow;
		this.newHoles = newHoles;
	}

	public Penalties(float holes, float height, float completedRows, float highY, float boardmass,
			float holesBelow, float newHoles, float bumpiness, float wellSum) {
		this(holes, height, completedRows, highY, boardmass, holesBelow, newHoles);
		this.bumpiness = bumpiness;
		this.wellSum = wellSum;
	}

	public Penalties(float holes, float height, float completedRows, float highY, float boardmass,
			float holesBelow, float newHoles, float bumpiness, float wellSum, float landingWidth, float erosion,
			float tetris, float tetrisWaste) {
		this(holes, height, completedRows, highY, boardmass, holesBelow, newHoles, bumpiness, wellSum);
		this.landingWidth = landingWidth;
		this.erosion = erosion;
		this.tetris = tetris;
		this.tetrisWaste = tetrisWaste;
	}

	/** Seed the genetic operator RNG for reproducible runs. */
	public static void setRandomSeed(long seed) {
		random = new Random(seed);
	}

	/** Weights as CSV, in the order holes,height,completedRows,highY,boardmass,holesBelow,newHoles,bumpiness,wellSum,landingWidth,erosion,tetris,tetrisWaste. */
	public String toCsv() {
		return String.format(
				"%.4f,%.4f,%.4f,%.4f,%.4f,%.4f,%.4f,%.4f,%.4f,%.4f,%.4f,%.4f,%.4f",
				holes, height, completedRows, highY, boardmass, holesBelow, newHoles, bumpiness, wellSum,
				landingWidth, erosion, tetris, tetrisWaste);
	}

	/** Parse {@link #toCsv()} output. */
	public static Penalties parse(String csv) {
		String[] parts = csv.split(",");
		if (parts.length != 13) {
			throw new IllegalArgumentException("Expected 13 comma-separated weights: " + csv);
		}
		float[] w = new float[13];
		for (int i = 0; i < 13; i++) {
			w[i] = Float.parseFloat(parts[i].trim());
		}
		return new Penalties(w[0], w[1], w[2], w[3], w[4], w[5], w[6], w[7], w[8], w[9], w[10], w[11], w[12]);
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
			bumpiness = random.nextBoolean() ? first.bumpiness : second.bumpiness;
			wellSum = random.nextBoolean() ? first.wellSum : second.wellSum;
			landingWidth = random.nextBoolean() ? first.landingWidth : second.landingWidth;
			erosion = random.nextBoolean() ? first.erosion : second.erosion;
			tetris = random.nextBoolean() ? first.tetris : second.tetris;
			tetrisWaste = random.nextBoolean() ? first.tetrisWaste : second.tetrisWaste;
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
		if (random.nextBoolean()) {
			bumpiness -= random.nextFloat();
		}
		if (random.nextBoolean()) {
			wellSum -= random.nextFloat();
		}
		if (random.nextBoolean()) {
			landingWidth += random.nextFloat();
		}
		if (random.nextBoolean()) {
			erosion -= random.nextFloat();
		}
		if (random.nextBoolean()) {
			tetris += random.nextFloat();
		}
		if (random.nextBoolean()) {
			tetrisWaste -= random.nextFloat();
		}
	}

	@Override
	public String toString() {
		return String.format(
				"[Holes:%.2f Height:%.2f Completion:%.2f HighY:%.2f Boardmass:%.2f HolesBelow:%.2f NewHoles:%.2f"
						+ " Bumpiness:%.2f WellSum:%.2f Landing:%.2f Erosion:%.2f Tetris:%.2f TetrisWaste:%.2f]",
				holes, height, completedRows, highY, boardmass, holesBelow, newHoles, bumpiness, wellSum,
				landingWidth, erosion, tetris, tetrisWaste);
	}
}