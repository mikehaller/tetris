package de.mhaller.tetris;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

import org.newdawn.slick.AngelCodeFont;
import org.newdawn.slick.AppGameContainer;
import org.newdawn.slick.BasicGame;
import org.newdawn.slick.Color;
import org.newdawn.slick.GameContainer;
import org.newdawn.slick.Graphics;
import org.newdawn.slick.Input;
import org.newdawn.slick.SlickException;
import org.newdawn.slick.TrueTypeFont;

public class Tetris extends BasicGame {

	private static final Color DARK_WHITE = Color.white.darker();
	private static final Color PAUSE_FILL_COLOR = new Color(0.0f, 0.0f, 0.0f, 0.6f);

	public class StackingComparator implements Comparator<Statistics> {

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

	public class PreferCompleteRowsComparator implements Comparator<Statistics> {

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

	public class PreventGapsComparator implements Comparator<Statistics> {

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

	public class ScoreComparator implements Comparator<Statistics> {

		public int compare(Statistics o1, Statistics o2) {
			if (o1.getScore() > o2.getScore())
				return -1;
			if (o1.getScore() < o2.getScore())
				return +1;
			return 0;
		}

	}

	public class Run implements Comparable<Run> {

		private final Penalties penalties;
		private final int totalLines;

		public Run(Penalties penalties, int totalLines) {
			this.penalties = penalties;
			this.totalLines = totalLines;
		}

		public int compareTo(Run o) {
			if (totalLines > o.totalLines)
				return -1;
			if (totalLines < o.totalLines)
				return +1;
			return 0;
		}

	}

	public static class Penalties {
		private static final Random random = new Random();

		// #0: Score: 59822 Lines: 305 Penalty Settings: [Holes:-4,20
		// Height:-0,11 Completion:0,53 HighY:2,61]

		// #0: Lines: 278 Penalty Settings: [Holes:-3,73 Height:-2,31
		// Completion:3,60 HighY:2,33 Boardmass:1,63]

		// #0: Score: 28197 Lines: 195 Penalty Settings: [Holes:-4,20
		// Height:-0,11 Completion:0,53 HighY:2,61 Boardmass:1,00]

		public float holes = -3.73f;
		public float height = -2.31f;
		public float holesBelow = -1.0f;
		public float newHoles = -1.0f;

		public float completedRows = 3.60f;
		public float highY = 2.33f;
		public float boardmass = 1.63f;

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
			return String
					.format("[Holes:%.2f Height:%.2f Completion:%.2f HighY:%.2f Boardmass:%.2f HolesBelow:%.2f NewHoles:%.2f]",
							holes, height, completedRows, highY, boardmass, holesBelow, newHoles);
		}
	}

	public Tetris() {
		super("Tetris");
	}

	public static void main(String[] argv) throws SlickException {
		AppGameContainer container = new AppGameContainer(new Tetris());
		container.setDisplayMode(FIELD_WIDTH * BLOCK_SIZE + STATUS_AREA, FIELD_HEIGHT * BLOCK_SIZE,
				false);
		container.start();
	}

	private static final int BLOCK_SIZE = 20;
	private static final int FIELD_WIDTH = 10;
	private static final int FIELD_HEIGHT = 30;
	private static final int STATUS_AREA = 6 * BLOCK_SIZE; // 4 blocks for I and
															// 2 extra for
															// margin on each
															// side

	private List<Run> runs = new ArrayList<Run>();

	private Penalties penalties;

	private volatile TField field;
	private GameContainer container;
	private volatile TPiece piece;
	private long time;
	private float timeout;
	private int totalLines;
	private int lines;
	private boolean auto;
	private AngelCodeFont tetrisBigFont;
	private TrueTypeFont tetrisSmallFont;
	private ModPlayer modPlayer;

	public static class Statistics {
		private final Penalties penalties;
		private final int rotation;
		private final int move;
		private final TPiece piece;

		private final int _completeRows;
		private final int _holes;
		private final int highestY;
		private final int _boardMass;
		private final int _numberOfHolesBelowTile;
		private final int _numberOfNewHoles;
		private final int _height;

		private final boolean[][] hasAt = new boolean[FIELD_HEIGHT][FIELD_WIDTH];

		public Statistics(Penalties penalties, int rotation, int move, List<TBlock> existingBlocks,
				TPiece piece) {

			for (int row = 0; row < FIELD_HEIGHT; row++) {
				hasAt[row] = new boolean[FIELD_WIDTH];
			}

			this.penalties = penalties;
			this.rotation = rotation;
			this.move = move;
			this.highestY = piece.getHighestY();
			this.piece = piece;

			for (TBlock existing : existingBlocks) {
				hasAt[existing.y + existing.rowId][existing.x + existing.cellId] = true;
			}
			int holesBefore = calculateHolesBelowNewTile();
			for (TBlock existing : piece.blocks) {
				hasAt[existing.y + existing.rowId][existing.x + existing.cellId] = true;
			}
			int holesAfter = calculateHolesBelowNewTile();

			int holes = 0;
			int boardMass = 0;
			int height = 0;
			for (int column = 0; column < FIELD_WIDTH; column++) {
				int startRow = -1;
				for (int row = 0; row < FIELD_HEIGHT; row++) {
					if (startRow == -1 && hasAt[row][column]) {
						startRow = row;
					}
					if (startRow != -1 && !hasAt[row][column]) {
						holes++;
					}
					// Height
					if (FIELD_HEIGHT - startRow > height) {
						height = FIELD_HEIGHT - startRow;
					}
					boardMass += row * row * row;
				}

			}

			_height = height;
			_boardMass = boardMass - (100000 * holes);
			_holes = holes;
			_completeRows = checkForCompletedRows();
			_numberOfHolesBelowTile = calculateHolesBelowNewTile();
			_numberOfNewHoles = holesAfter - holesBefore;
		}

		public int getNumberOfNewHoles() {
			return _numberOfNewHoles;
		}

		private int calculateHolesBelowNewTile() {
			int holes = 0;
			for (int column = piece.getMinX(); column <= piece.getMaxX(); column++) {
				for (int row = piece.getMaxY(); row < FIELD_HEIGHT; row++) {
					if (!hasAt[row][column]) {
						holes++;
					}
				}
			}
			return holes;
		}

		public int getNumberOfHolesBelowTile() {
			return _numberOfHolesBelowTile;
		}

		public int getHighY() {
			return highestY;
		}

		public int getCompleteRows() {
			return _completeRows;
		}

		private int checkForCompletedRows() {
			int rowsDestroyed = 0;
			for (int row = 0; row < FIELD_HEIGHT; row++) {
				if (checkForCompletedRow(row)) {
					rowsDestroyed++;
				}
			}
			return rowsDestroyed;
		}

		private boolean checkForCompletedRow(int row) {
			for (int cell = 0; cell < FIELD_WIDTH; cell++) {
				if (!hasAt[row][cell]) {
					return false;
				}
			}
			return true;
		}

		public int getHoles() {
			return _holes;
		}

		public int getScore() {
			int score = 0;

			score += penalties.holes * getHoles();
			score += penalties.height * getHeight();
			score += penalties.completedRows * getCompleteRows();
			score += penalties.highY * getHighY();
			score += penalties.holesBelow * getNumberOfHolesBelowTile();
			score += penalties.newHoles * getNumberOfNewHoles();

			// score += getAlignedment();

			// VERY large numbers :(
			// score += penalties.boardmass * getBoardMass();

			// score += getHoles() * -1;
			// score += getHeight() * -1;
			// score += getCompleteRows()*100;
			return score;
		}

		private int getBoardMass() {
			return _boardMass;
		}

		public int getHeight() {
			return _height;
		}

		public int getMove() {
			return move;
		}

		public int getRotation() {
			return rotation;
		}

		@Override
		public String toString() {
			return "Statistics [_completeRows=" + _completeRows + ", _holes=" + _holes
					+ ", _height=" + _height + ", highestY=" + highestY + ", _boardMass="
					+ _boardMass + ", _numberOfHolesBelowTile=" + _numberOfHolesBelowTile
					+ ", _numberOfNewHoles=" + _numberOfNewHoles + "]";
		}

	}

	public static class TField {
		private final List<TBlock> finishedBlocks = new ArrayList<TBlock>();
		private boolean[][] hasAt = new boolean[FIELD_HEIGHT][FIELD_WIDTH];
		private int height;

		public TField() {
			for (int row = 0; row < FIELD_HEIGHT; row++) {
				hasAt[row] = new boolean[FIELD_WIDTH];
			}
		}

		public void render(GameContainer container, Graphics g) {
			for (TBlock block : finishedBlocks) {
				block.render(container, g);
			}
		}

		private void recalculateHasAt() {
			for (int row = 0; row < FIELD_HEIGHT; row++) {
				Arrays.fill(hasAt[row], false);
			}
			height = 0;
			for (TBlock existing : finishedBlocks) {
				hasAt[existing.y + existing.rowId][existing.x + existing.cellId] = true;
				if (FIELD_HEIGHT - (existing.y + existing.rowId) > height) {
					height = FIELD_HEIGHT - (existing.y + existing.rowId);
				}
			}
		}

		public boolean canMoveLeft(TPiece piece) {
			for (TBlock block : piece) {
				if (piece.x <= 0) {
					return false;
				}
				if (block.cellId + piece.x <= 0) {
					return false;
				}
				if (hasAt[piece.y + block.rowId][piece.x + block.cellId - 1]) {
					return false;
				}
			}
			return true;
		}

		public boolean canMoveRight(TPiece piece) {
			for (TBlock block : piece) {
				if (block.cellId + piece.x >= FIELD_WIDTH - 1) {
					return false;
				}
				if (hasAt[piece.y + block.rowId][piece.x + block.cellId + 1]) {
					return false;
				}
			}
			return true;
		}

		public boolean canMoveUp(TPiece piece) {
			for (TBlock block : piece) {
				if (block.rowId + piece.y <= 0) {
					return false;
				}
				if (hasAt[piece.y + block.rowId - 1][piece.x + block.cellId]) {
					return false;
				}
			}
			return true;
		}

		public boolean canMoveDown(TPiece piece) {
			for (TBlock block : piece) {
				if (block.rowId + piece.y >= FIELD_HEIGHT - 1) {
					return false;
				}
				if (hasAt[piece.y + block.rowId + 1][piece.x + block.cellId]) {
					return false;
				}
			}
			return true;
		}

		// public boolean hasAt(int rowId, int cellId) {
		// for (TBlock existing : finishedBlocks) {
		// if (cellId == existing.x + existing.cellId) {
		// if (rowId == existing.y + existing.rowId) {
		// return true;
		// }
		// }
		// }
		// return false;
		// }

		public boolean hasSpaceFor(TPiece piece) {
			for (TBlock block : piece) {
				if (block.cellId + piece.x < 0) {
					return false;
				}
				if (block.cellId + piece.x >= FIELD_WIDTH - 1) {
					return false;
				}
				if (block.rowId + piece.y < 0) {
					return false;
				}
				if (block.rowId + piece.y >= FIELD_HEIGHT - 1) {
					return false;
				}
				if (hasAt[block.rowId + piece.y][block.cellId + piece.x]) {
					return false;
				}
			}
			return true;
		}

		public int checkForCompletedRows() {
			int rowsDestroyed = 0;
			for (int row = 0; row < FIELD_HEIGHT; row++) {
				if (checkForCompletetRow(row)) {
					rowsDestroyed++;
				}
			}
			return rowsDestroyed;
		}

		private boolean checkForCompletetRow(int row) {
			for (int cell = 0; cell < FIELD_WIDTH; cell++) {
				if (!hasAt[row][cell]) {
					return false;
				}
			}
			// Row complete:
			removeRow(row);

			return true;
		}

		private final List<TBlock> toBeRemoved = new ArrayList<TBlock>();

		private void removeRow(int row) {
			synchronized (finishedBlocks) {
				toBeRemoved.clear();
				for (TBlock block : finishedBlocks) {
					if (block.y + block.rowId == row) {
						toBeRemoved.add(block);
						block.fgColor = Color.white;
					}
				}
				if (toBeRemoved.size() != FIELD_WIDTH) {
					System.err.println("Wanted to remove more blocks than the field width: "
							+ toBeRemoved.size());
				}
				finishedBlocks.removeAll(toBeRemoved);
				for (TBlock block : finishedBlocks) {
					if (block.y + block.rowId < row) {
						block.y++;
					}
				}
				recalculateHasAt();
			}
		}

		public void freeze(TPiece piece) {
			for (TBlock block : piece) {
				block.bgColor = block.bgColor.darker();
				block.fgColor = block.fgColor.darker();
				finishedBlocks.add(block);
			}
			recalculateHasAt();
		}

		public int getHeight() {
			return height;
		}

		public void dropNoFreeze(TPiece piece) {
			while (canMoveDown(piece)) {
				piece.moveDown();
			}
		}

	}

	public static class TBlock {
		private static final Color BORDER_COLOR_BRIGHT = new Color(1.0f, 1.0f, 1.0f, 0.5f);
		private static final Color BORDER_COLOR_DARK = new Color(0.5f, 0.3f, 0.3f, 0.5f);
		public int y;
		public int x;
		private int cellId;
		private int rowId;
		private Color bgColor;
		public Color fgColor;

		public TBlock(int x, int y, int rowId, int cellId, Color color) {
			this.x = x;
			this.y = y;
			this.rowId = rowId;
			this.cellId = cellId;
			this.bgColor = color;
			this.fgColor = color.darker();
		}

		public TBlock(TBlock block) {
			this.x = block.x;
			this.y = block.y;
			this.rowId = block.rowId;
			this.cellId = block.cellId;
			this.bgColor = block.bgColor;
		}

		public void render(GameContainer container, Graphics g) {
			float posX = (x + cellId) * BLOCK_SIZE;
			float posY = (y + rowId) * BLOCK_SIZE;

			g.setColor(bgColor);
			g.fillRect(posX, posY, BLOCK_SIZE, BLOCK_SIZE);

			g.setLineWidth(2.0f);
			g.setColor(BORDER_COLOR_BRIGHT);
			g.drawLine(posX, posY, posX + BLOCK_SIZE, posY);
			g.drawLine(posX, posY, posX, posY + BLOCK_SIZE);

			g.setColor(BORDER_COLOR_DARK);
			g.drawLine(posX + BLOCK_SIZE, posY + BLOCK_SIZE, posX + BLOCK_SIZE, posY);
			g.drawLine(posX + BLOCK_SIZE, posY + BLOCK_SIZE, posX, posY + BLOCK_SIZE);
		}

	}

	public static class TPiece implements Iterable<TBlock> {
		private final List<TBlock> blocks = new ArrayList<TBlock>();
		private final Rotation rotation;
		private final int tetromino;
		private int x;
		private int y;

		public TPiece(int tetromino, int x, int y, Rotation rotation) {
			this.tetromino = tetromino;
			this.x = x;
			this.y = y;
			this.rotation = rotation;
		}

		public TPiece(TPiece other) {
			this.tetromino = other.tetromino;
			this.x = other.x;
			this.y = other.y;
			this.rotation = other.rotation;
			for (TBlock block : other) {
				blocks.add(new TBlock(block));
			}
		}

		public int getMaxX() {
			int maxX = 0;
			for (TBlock block : blocks) {
				if (block.x + block.cellId > maxX) {
					maxX = block.x + block.cellId;
				}
			}
			return maxX;
		}

		public int getMaxY() {
			int maxY = 0;
			for (TBlock block : blocks) {
				if (block.y + block.rowId > maxY) {
					maxY = block.y + block.rowId;
				}
			}
			return maxY;
		}

		public int getMinX() {
			int minX = -1;
			for (TBlock block : blocks) {
				if (minX == -1 || block.x + block.cellId < minX) {
					minX = block.x + block.cellId;
				}
			}
			return minX;
		}

		public int getWidth() {
			int minX = -1;
			int maxX = -1;
			for (TBlock block : blocks) {
				if (minX == -1 || block.x + block.cellId < minX) {
					minX = block.x + block.cellId;
				}
				if (maxX == -1 || block.x + block.cellId > maxX) {
					maxX = block.x + block.cellId;
				}
			}
			int width = maxX - minX + 1;
			return width;
		}

		public void render(GameContainer container, Graphics g) {
			for (TBlock block : blocks) {
				block.render(container, g);
			}
		}

		public void moveLeft() {
			if (x<=0) {
				throw new IllegalStateException();
			}
			x--;
			for (TBlock block : blocks) {
				block.x--;
			}
		}

		public void moveRight() {
			x++;
			for (TBlock block : blocks) {
				block.x++;
			}
		}

		public void moveUp() {
			if (y<=0) {
				throw new IllegalStateException();
			}
			y--;
			for (TBlock block : blocks) {
				block.y--;
			}
		}

		public void moveDown() {
			y++;
			for (TBlock block : blocks) {
				block.y++;
			}
		}

		public Iterator<TBlock> iterator() {
			return blocks.iterator();
		}

		public TPiece rotateClockwise() {
			return rotation.rotate(this);
		}

		public void renderGhost(GameContainer container, Graphics g, TField field) {
			TPiece copy = new TPiece(this);
			// while (field.canMoveDown(copy))
			// copy.moveDown();
			field.dropNoFreeze(copy);
			for (TBlock block : copy) {
				block.bgColor = Color.black;
				block.fgColor = Color.black;
				block.render(container, g);
			}
		}

		public int getHighestY() {
			int highY = 0;
			for (TBlock block : blocks) {
				if (block.y + block.rowId > highY) {
					highY = block.y + block.rowId;
				}
			}
			return highY;
		}

	}

	public static interface Rotation {
		TPiece rotate(TPiece other);
	}

	public static class Clockwise4x4Rotation implements Rotation {
		public TPiece rotate(TPiece other) {
			TPiece piece = new TPiece(other);
			piece.blocks.clear();
			int x = piece.x;
			int y = piece.y;
			for (TBlock block : other) {
				if (block.rowId == 0) {
					if (block.cellId == 0) {
						piece.blocks.add(new TBlock(x, y, 0, 3, block.bgColor));
					} else if (block.cellId == 1) {
						piece.blocks.add(new TBlock(x, y, 1, 3, block.bgColor));
					} else if (block.cellId == 2) {
						piece.blocks.add(new TBlock(x, y, 2, 3, block.bgColor));
					} else if (block.cellId == 3) {
						piece.blocks.add(new TBlock(x, y, 3, 3, block.bgColor));
					} else {
						throw new IllegalStateException("block.rowId=" + block.rowId
								+ " block.cellId=" + block.cellId);
					}
				} else if (block.rowId == 1) {
					if (block.cellId == 0) {
						piece.blocks.add(new TBlock(x, y, 0, 2, block.bgColor));
					} else if (block.cellId == 1) {
						piece.blocks.add(new TBlock(x, y, 1, 2, block.bgColor));
					} else if (block.cellId == 2) {
						piece.blocks.add(new TBlock(x, y, 2, 2, block.bgColor));
					} else if (block.cellId == 3) {
						piece.blocks.add(new TBlock(x, y, 3, 2, block.bgColor));
					} else {
						throw new IllegalStateException("block.rowId=" + block.rowId
								+ " block.cellId=" + block.cellId);
					}
				} else if (block.rowId == 2) {
					if (block.cellId == 0) {
						piece.blocks.add(new TBlock(x, y, 0, 1, block.bgColor));
					} else if (block.cellId == 1) {
						piece.blocks.add(new TBlock(x, y, 1, 1, block.bgColor));
					} else if (block.cellId == 2) {
						piece.blocks.add(new TBlock(x, y, 2, 1, block.bgColor));
					} else if (block.cellId == 3) {
						piece.blocks.add(new TBlock(x, y, 3, 1, block.bgColor));
					} else {
						throw new IllegalStateException("block.rowId=" + block.rowId
								+ " block.cellId=" + block.cellId);
					}
				} else if (block.rowId == 3) {
					if (block.cellId == 0) {
						piece.blocks.add(new TBlock(x, y, 0, 0, block.bgColor));
					} else if (block.cellId == 1) {
						piece.blocks.add(new TBlock(x, y, 1, 0, block.bgColor));
					} else if (block.cellId == 2) {
						piece.blocks.add(new TBlock(x, y, 2, 0, block.bgColor));
					} else if (block.cellId == 3) {
						piece.blocks.add(new TBlock(x, y, 3, 0, block.bgColor));
					} else {
						throw new IllegalStateException("block.rowId=" + block.rowId
								+ " block.cellId=" + block.cellId);
					}
				} else {
					throw new IllegalStateException("block.rowId=" + block.rowId + " block.cellId="
							+ block.cellId);
				}
			}
			return piece;
		}
	}

	public static class Clockwise3x3Rotation implements Rotation {
		public TPiece rotate(TPiece other) {
			TPiece piece = new TPiece(other);
			piece.blocks.clear();
			int x = piece.x;
			int y = piece.y;
			for (TBlock block : other) {
				if (block.rowId == 0) {
					if (block.cellId == 0) {
						piece.blocks.add(new TBlock(x, y, 0, 2, block.bgColor));
					} else if (block.cellId == 1) {
						piece.blocks.add(new TBlock(x, y, 1, 2, block.bgColor));
					} else if (block.cellId == 2) {
						piece.blocks.add(new TBlock(x, y, 2, 2, block.bgColor));
					} else {
						throw new IllegalStateException("block.rowId=" + block.rowId
								+ " block.cellId=" + block.cellId);
					}
				} else if (block.rowId == 1) {
					if (block.cellId == 0) {
						piece.blocks.add(new TBlock(x, y, 0, 1, block.bgColor));
					} else if (block.cellId == 1) {
						piece.blocks.add(new TBlock(x, y, 1, 1, block.bgColor));
					} else if (block.cellId == 2) {
						piece.blocks.add(new TBlock(x, y, 2, 1, block.bgColor));
					} else {
						throw new IllegalStateException("block.rowId=" + block.rowId
								+ " block.cellId=" + block.cellId);
					}
				} else if (block.rowId == 2) {
					if (block.cellId == 0) {
						piece.blocks.add(new TBlock(x, y, 0, 0, block.bgColor));
					} else if (block.cellId == 1) {
						piece.blocks.add(new TBlock(x, y, 1, 0, block.bgColor));
					} else if (block.cellId == 2) {
						piece.blocks.add(new TBlock(x, y, 2, 0, block.bgColor));
					} else {
						throw new IllegalStateException("block.rowId=" + block.rowId
								+ " block.cellId=" + block.cellId);
					}
				} else {
					throw new IllegalStateException("block.rowId=" + block.rowId + " block.cellId="
							+ block.cellId);
				}
			}
			return piece;

		}
	}

	public void render(GameContainer container, Graphics g) throws SlickException {
		field.render(container, g);
		if (piece != null) {
			piece.renderGhost(container, g, field);
			piece.render(container, g);
		}

		drawBorder(container, g);

		drawScore(container, g);
		int y = tetrisBigFont.getLineHeight() + 2;

		drawRight(y += 15, "Highscore:", String.format("%.0f", highscore), container, g);
		drawRight(y += 15, "Highest level:", String.format("%d", highlevel), container, g);
		drawRight(y += 15, "Games:", String.format("%d", gameCounter), container, g);
		y += 15;
		drawRight(y += 15, "Level:", String.format("%d", level), container, g);
		drawRight(y += 15, "Goal:", String.format("%d", goal), container, g);
		drawRight(y += 15, "Lines Cleared:", Integer.toString(totalLines), container, g);
		drawRight(y += 15, "Remaining:", String.format("%d", remaining), container, g);
		drawRight(y += 15, "Current Height: ", Integer.toString(lines), container, g);
		drawLookAhead(y += 5 * BLOCK_SIZE, container, g);
		drawHelp(container, g);

		if (container.isPaused()) {
			g.setColor(PAUSE_FILL_COLOR);
			g.fillRect(0, 0, container.getWidth(), container.getHeight());

			String text = ">> PAUSE <<";
			int textLength = tetrisBigFont.getWidth(text);
			int textHeight = tetrisBigFont.getHeight(text);
			tetrisBigFont.drawString(container.getWidth() / 2 - textLength / 2,
					container.getHeight() / 3 - textHeight / 2, text);

			String text2 = "Press ESCAPE to resume";
			int textLength2 = tetrisSmallFont.getWidth(text2);
			int textHeight2 = tetrisSmallFont.getHeight(text2);
			tetrisSmallFont.drawString(container.getWidth() / 2 - textLength2 / 2,
					container.getHeight() / 2 - textHeight2 / 2, text2);
		}

	}

	private void drawScore(GameContainer container, Graphics g) {
		String strScore = score <= 99999.0f ? String.format("%05.0f", score) : String.format(
				"%.0fk", score / 1000);
		int textWidth = tetrisBigFont.getWidth(strScore);
		int diff = STATUS_AREA - textWidth;
		tetrisBigFont.drawString(container.getWidth() - STATUS_AREA + diff / 2 + 4, 0, strScore);
	}

	private void drawHelp(GameContainer container, Graphics g) {
		int lineHeight = tetrisSmallFont.getLineHeight() + 2;
		int y = container.getHeight();

		drawRight(y -= lineHeight, "", "v1.0|2010 mhaller", container, g);
		drawRight(y -= lineHeight, "R", "Reset", container, g);
		drawRight(y -= lineHeight, "Escape", "(Un)Pause", container, g);
		drawRight(y -= lineHeight, "Enter", "Demo-Mode", container, g);
		drawRight(y -= lineHeight, "Space", "Hard-Drop", container, g);
		drawRight(y -= lineHeight, "Down", "Soft-Drop", container, g);
		drawRight(y -= lineHeight, "A/D/Up", "Rotate", container, g);
		drawRight(y -= lineHeight, "Left/Right", "Move", container, g);
	}

	private void drawBorder(GameContainer container, Graphics g) {
		g.setLineWidth(2.0f);
		g.setColor(Color.white);
		g.drawLine(container.getWidth() - STATUS_AREA, 0, container.getWidth() - STATUS_AREA,
				container.getHeight());
		g.setColor(DARK_WHITE);
		g.drawLine(container.getWidth() - STATUS_AREA + 2, 0, container.getWidth() - STATUS_AREA
				+ 2, container.getHeight());
	}

	private void drawLookAhead(int y, GameContainer container, Graphics g) {
		int x = container.getWidth() - STATUS_AREA + BLOCK_SIZE;
		g.pushTransform();
		g.translate(x, y);
		for (int i = 0; i < lookAheadPieces.length; i++) {
			TPiece piece = lookAheadPieces[i];
			piece.render(container, g);
			g.translate(0, 3 * BLOCK_SIZE);
		}
		g.popTransform();
	}

	public void drawRight(int y, String text1, String text2, GameContainer container, Graphics g) {
		int leftRightPadding = 6;
		tetrisSmallFont.drawString(container.getWidth() - STATUS_AREA + leftRightPadding, y, text1,
				Color.gray);
		int textWidth = tetrisSmallFont.getWidth(text2);
		tetrisSmallFont.drawString(container.getWidth() - textWidth - leftRightPadding, y, text2,
				Color.white);
	}

	public void makeMoreDifficult() {
		timeout = timeout * 0.95f;
	}

	@Override
	public void init(GameContainer container) throws SlickException {
		this.container = container;

		this.container.setShowFPS(true);
		this.container.getInput().enableKeyRepeat();

		startModPlayer();

		initFont();

		reset();
		newPiece();
	}

	private void startModPlayer() {
		modPlayer = new ModPlayer();
		Thread thread = new Thread(modPlayer);
		thread.setDaemon(true);
		thread.start();
	}

	private void initFont() {
		try {
			tetrisBigFont = new AngelCodeFont("de/mhaller/tetris/small-font-unselected.fnt",
					"de/mhaller/tetris/small-font-unselected.png");
			tetrisSmallFont = new TrueTypeFont(
					new java.awt.Font("Verdana", java.awt.Font.BOLD, 10), true);
		} catch (SlickException e) {
			e.printStackTrace();
		}
	}

	@Override
	public void keyPressed(int key, char c) {
		if (key == Input.KEY_ESCAPE) {
			if (container.isPaused()) {
				container.resume();
				startModPlayer();
			} else {
				modPlayer.stop();
				container.pause();
			}
		}
		if (key == Input.KEY_R) {
			reset();
			newPiece();
		}
		if (key == Input.KEY_LEFT) {
			if (field.canMoveLeft(piece)) {
				piece.moveLeft();
			}
		}
		if (key == Input.KEY_RIGHT) {
			if (field.canMoveRight(piece)) {
				piece.moveRight();
			}
		}
		if (key == Input.KEY_DOWN) {
			if (field.canMoveDown(piece)) {
				piece.moveDown();
				score += 1.0f;
			} else {
				freeze(piece);
				time = System.currentTimeMillis();
				newPiece();
			}
		}
		if (key == Input.KEY_ENTER) {
			auto = !auto;
			// if (auto) timeout = 50.0f;
			// else timeout=1000.0f;
		}
		if (key == Input.KEY_D || key == Input.KEY_UP) {
			TPiece rotated = piece.rotateClockwise();
			performEasySpinRotation(rotated);
			time = System.currentTimeMillis();
		}
		if (key == Input.KEY_A) {
			TPiece rotated = piece.rotateClockwise().rotateClockwise().rotateClockwise();
			performEasySpinRotation(rotated);
			time = System.currentTimeMillis();
		}
		if (key == Input.KEY_SPACE) {
			// Statistics best = calculateBestStrategy();
			// apply(best);
			performDown();
		}

		TPiece copy = new TPiece(piece);
		// while (field.canMoveDown(copy))
		// copy.moveDown();
		field.dropNoFreeze(copy);
		Statistics statistics = new Statistics(penalties, -1, -1, field.finishedBlocks, copy);
		System.out.println("User: " + statistics);
	}

	private void freeze(TPiece piece2) {
		field.freeze(piece);

		int rowsDestroyed = field.checkForCompletedRows();
		if (rowsDestroyed > 0) {
			timeout = timeout * 0.97f;
			totalLines += rowsDestroyed;
			switch (rowsDestroyed) {
			case 1:
				score += 100.0f * level;
				remaining -= 1;
				break;
			case 2:
				score += 300.0f * level;
				remaining -= 3;
				break;
			case 3:
				score += 500.0f * level;
				remaining -= 5;
				break;
			case 4:
				score += 800.0f * level;
				remaining -= 8;
				break;
			}
		}
		if (score > highscore) {
			highscore = score;
		}
		if (level > highlevel) {
			highlevel = level;
		}

		if (remaining <= 0) {
			remaining = 0;

			// VICTORY!!

			nextLevel();
		}
	}

	private Statistics calculateBestStrategy() {
		List<Statistics> allStats = new ArrayList<Statistics>();
		for (int move = -1 * FIELD_WIDTH; move < FIELD_WIDTH; move++) {
			for (int i = 0; i < 4; i++) {
				TPiece copy = new TPiece(piece);
				for (int j = 0; j < i; j++) {
					copy = copy.rotateClockwise();
				}
				if (move < 0) {
					for (int l = move; l < 0; l++) {
						if (field.canMoveLeft(copy)) {
							copy.moveLeft();
						}
					}
				} else if (move > 0) {
					for (int r = 0; r < move; r++) {
						if (field.canMoveRight(copy)) {
							copy.moveRight();
						}
					}
				}
				// while (field.canMoveDown(copy)) {
				// copy.moveDown();
				// }
				System.out.println(move +  " piece.x:" + piece.x + " piece.y:"+piece.y);
				field.dropNoFreeze(copy);
				allStats.add(new Statistics(penalties, i, move, field.finishedBlocks, copy));
			}
		}

		// Panic Mode
		// if (lines > FIELD_HEIGHT / 3) {
		// // Collections.sort(allStats, new PanicComparator());
		// Collections.sort(allStats, new PreferCompleteRowsComparator());
		// } else if (lines > FIELD_HEIGHT / 4) {
		// Collections.sort(allStats, new ScoreComparator());
		// } else {
		// Collections.sort(allStats, new StackingComparator());
		// }

		Collections.sort(allStats, new ScoreComparator());

		// System.out.println("Top-Ten Strategies:");
		// for (int i = 0; i < Math.min(10, allStats.size()); i++) {
		// System.out.printf("%d: %s\n", i, allStats.get(i));
		// }

		return allStats.get(0);
	}

	private void performDown() {
		// while (field.canMoveDown(piece)) {
		// piece.moveDown();
		// }
		field.dropNoFreeze(piece);
		score += 2.0f;
		freeze(piece);
		time = System.currentTimeMillis();
		newPiece();
	}

	private void apply(Statistics best) {
		int move = best.getMove();
		int rotation = best.getRotation();
		for (int j = 0; j < rotation; j++) {
			piece = piece.rotateClockwise();
		}
		if (move < 0) {
			for (int l = move; l < 0; l++) {
				if (field.canMoveLeft(piece))
					piece.moveLeft();
			}
		} else if (move > 0) {
			for (int r = 0; r < move; r++) {
				if (field.canMoveRight(piece))
					piece.moveRight();
			}
		}
	}

	private void performEasySpinRotation(TPiece rotated) {
		for (int i = 0; i < 4; i++) {
			if (field.hasSpaceFor(rotated)) {
				this.piece = rotated;
				return;
			} else {
				rotated.moveRight();
			}
		}
		for (int i = 0; i < 8; i++) {
			if (field.hasSpaceFor(rotated)) {
				this.piece = rotated;
				return;
			} else {
				rotated.moveLeft();
			}
		}
	}

	public static interface TetrisQueue {
		int nextPiece();

		int[] lookAhead(int count);
	}

	public static class TestrisRandomBagQueue implements TetrisQueue {
		private List<Integer> bag = new ArrayList<Integer>();
		private boolean first = true;

		public int nextPiece() {
			if (bag.size() < 7) {
				produce(bag);
			}
			if (first) {
				first = false;
				while (bag.get(0) == 4 || bag.get(0) == 6) {
					Collections.shuffle(bag);
				}
			}
			return bag.remove(0);
		}

		private void produce(List<Integer> bag) {
			List<Integer> newBag = new ArrayList<Integer>();
			for (int i = 0; i < 7; i++) {
				newBag.add(Integer.valueOf(i));
			}
			Collections.shuffle(newBag);
			bag.addAll(newBag);
		}

		public int[] lookAhead(int count) {
			if (count > 7)
				throw new IllegalArgumentException("Look-Ahead must not be greater than 7: "
						+ count);
			if (count > bag.size())
				throw new IllegalArgumentException(
						"Look-Ahead larger than available pieces in bag: " + count + " > "
								+ bag.size());
			int[] result = new int[count];
			for (int i = 0; i < result.length; i++) {
				result[i] = bag.get(i);
			}
			return result;
		}
	}

	public static class TetrisRandomQueueWithHistory implements TetrisQueue {
		private final Random random = new Random();
		private int[] history = new int[] { 6, 4, 6, 4 };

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

		public int[] lookAhead(int count) {
			return new int[0];
		}
	}

	private final TetrisQueue tetrisQueue = new TestrisRandomBagQueue();
	private float score;
	private float highscore;
	private int gameCounter;
	private int level;
	private int goal;
	private int remaining;
	private int highlevel;
	private TPiece[] lookAheadPieces;

	private void newPiece() {
		lines = field.getHeight();

		int x = Math.min(FIELD_WIDTH / 2 - 2, FIELD_WIDTH - 4);
		int y = 0;
		int nextInt = tetrisQueue.nextPiece();
		TPiece newPiece = populatePiece(x, y, nextInt);

		if (field.hasSpaceFor(newPiece)) {
			this.piece = newPiece;
		} else {
			reset();
		}

		// DEBUG: Auto-Select best position initially
		if (auto) {
			Statistics best = calculateBestStrategy();
			apply(best);
		}
		
		refreshLookAheadPieces();
	}

	private void refreshLookAheadPieces() {
		int[] lookAhead = tetrisQueue.lookAhead(3);
		lookAheadPieces = new TPiece[lookAhead.length];
		for (int i = 0; i < lookAhead.length; i++) {
			lookAheadPieces[i] = populatePiece(0, 0, lookAhead[i]);
		}
	}

	private TPiece populatePiece(int x, int y, int tetrominoType) {
		TPiece newPiece;
		switch (tetrominoType) {
		case 0:
			addBlocksI(newPiece = new TPiece(0, x, y, new Clockwise4x4Rotation()));
			break;
		case 1:
			addBlocksJ(newPiece = new TPiece(1, x, y, new Clockwise3x3Rotation()));
			break;
		case 2:
			addBlocksL(newPiece = new TPiece(2, x, y, new Clockwise3x3Rotation()));
			break;
		case 3:
			addBlocksO(newPiece = new TPiece(3, x, y, new Clockwise3x3Rotation()));
			break;
		case 4:
			addBlocksS(newPiece = new TPiece(4, x, y, new Clockwise3x3Rotation()));
			break;
		case 5:
			addBlocksT(newPiece = new TPiece(5, x, y, new Clockwise3x3Rotation()));
			break;
		case 6:
			addBlocksZ(newPiece = new TPiece(6, x, y, new Clockwise3x3Rotation()));
			break;
		default:
			throw new RuntimeException();
		}
		return newPiece;
	}

	private void reset() {
		if (penalties != null) {
			runs.add(new Run(penalties, totalLines));
		}
		if (!runs.isEmpty()) {
			Collections.sort(runs);
			System.out.println("\nBest runs out of " + runs.size());
			for (int i = 0; i < Math.min(runs.size(), 10); i++) {
				Run run = runs.get(i);
				System.out.printf("#%d: Lines: %3d Penalty Settings: %s\n", i, run.totalLines,
						run.penalties);
			}
		}

		penalties = new Penalties(runs);

		field = new TField();
		timeout = 1000.0f;
		lines = 0;
		totalLines = 0;
		score = 0;

		level = 1;
		goal = 5;
		remaining = 5;
	}

	private void nextLevel() {
		field = new TField();
		gameCounter++;
		timeout = 1000.0f;
		for (int i = 0; i < level; i++) {
			timeout *= 0.9f;
		}
		lines = 0;
		totalLines = 0;

		level++;
		goal = 5 * level;
		remaining = goal;
	}

	private static void addBlocksI(TPiece piece) {
		Color color = Color.cyan;
		int x = piece.x;
		int y = piece.y;
		piece.blocks.add(new TBlock(x, y, 1, 0, color));
		piece.blocks.add(new TBlock(x, y, 1, 1, color));
		piece.blocks.add(new TBlock(x, y, 1, 2, color));
		piece.blocks.add(new TBlock(x, y, 1, 3, color));
	}

	private static void addBlocksJ(TPiece piece) {
		Color color = Color.blue;
		int x = piece.x;
		int y = piece.y;
		piece.blocks.add(new TBlock(x, y, 0, 2, color));
		piece.blocks.add(new TBlock(x, y, 1, 0, color));
		piece.blocks.add(new TBlock(x, y, 1, 1, color));
		piece.blocks.add(new TBlock(x, y, 1, 2, color));
	}

	private static void addBlocksL(TPiece piece) {
		Color color = Color.orange;
		int x = piece.x;
		int y = piece.y;
		piece.blocks.add(new TBlock(x, y, 0, 0, color));
		piece.blocks.add(new TBlock(x, y, 1, 0, color));
		piece.blocks.add(new TBlock(x, y, 1, 1, color));
		piece.blocks.add(new TBlock(x, y, 1, 2, color));
	}

	private static void addBlocksO(TPiece piece) {
		Color color = Color.yellow;
		int x = piece.x;
		int y = piece.y;
		piece.blocks.add(new TBlock(x, y, 0, 0, color));
		piece.blocks.add(new TBlock(x, y, 0, 1, color));
		piece.blocks.add(new TBlock(x, y, 1, 0, color));
		piece.blocks.add(new TBlock(x, y, 1, 1, color));
	}

	private static void addBlocksS(TPiece piece) {
		Color color = Color.green;
		int x = piece.x;
		int y = piece.y;
		piece.blocks.add(new TBlock(x, y, 0, 1, color));
		piece.blocks.add(new TBlock(x, y, 0, 2, color));
		piece.blocks.add(new TBlock(x, y, 1, 0, color));
		piece.blocks.add(new TBlock(x, y, 1, 1, color));
	}

	private static void addBlocksT(TPiece piece) {
		Color color = Color.magenta;
		int x = piece.x;
		int y = piece.y;
		piece.blocks.add(new TBlock(x, y, 0, 1, color));
		piece.blocks.add(new TBlock(x, y, 1, 0, color));
		piece.blocks.add(new TBlock(x, y, 1, 1, color));
		piece.blocks.add(new TBlock(x, y, 1, 2, color));
	}

	private static void addBlocksZ(TPiece piece) {
		Color color = Color.red;
		int x = piece.x;
		int y = piece.y;
		piece.blocks.add(new TBlock(x, y, 0, 0, color));
		piece.blocks.add(new TBlock(x, y, 0, 1, color));
		piece.blocks.add(new TBlock(x, y, 1, 1, color));
		piece.blocks.add(new TBlock(x, y, 1, 2, color));
	}

	@Override
	public void update(GameContainer container, int delta) throws SlickException {
		if (container.isPaused()) {
			return;
		}

		long elapsed = System.currentTimeMillis() - time;

		// Auto
		if (auto) {
			apply(calculateBestStrategy());
			performDown();
		} else {
			if (elapsed > timeout) {
				if (field.canMoveDown(piece)) {
					piece.moveDown();
				} else {
					freeze(piece);
					newPiece();
				}
				time = System.currentTimeMillis();
			}
		}

	}

}
