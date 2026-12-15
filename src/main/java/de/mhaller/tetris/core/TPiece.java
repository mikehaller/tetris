package de.mhaller.tetris.core;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * A tetromino: four {@link TBlock}s positioned by a bounding-box origin
 * ({@code x}, {@code y}), a tetromino type (0..6) and a {@link Rotation}.
 * <p>
 * Core extraction of the former {@code Tetris.TPiece} inner class, without
 * rendering concerns.
 */
public class TPiece implements Iterable<TBlock> {

	final List<TBlock> blocks = new ArrayList<TBlock>();
	private final Rotation rotation;
	private final int tetromino;
	int x;
	int y;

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

	public int getTetromino() {
		return tetromino;
	}

	public int getX() {
		return x;
	}

	public int getY() {
		return y;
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
		return maxX - minX + 1;
	}

	public void moveLeft() {
		if (x <= 0) {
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
		if (y <= 0) {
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

	public TPiece rotateClockwise() {
		return rotation.rotate(this);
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

	@Override
	public Iterator<TBlock> iterator() {
		return blocks.iterator();
	}

	@Override
	public String toString() {
		return "TPiece[tetromino=" + tetromino + ", x=" + x + ", y=" + y + ", blocks=" + blocks.size() + "]";
	}
}