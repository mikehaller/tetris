package de.mhaller.tetris.core;

/**
 * Factory for the seven tetromino shapes, extracted from the former
 * {@code Tetris.addBlocksX} methods (colors dropped; the legacy GUI kept
 * its own colored rendering).
 * <p>
 * Type indices follow the legacy {@code populatePiece} switch:
 * 0=I, 1=J, 2=L, 3=O, 4=S, 5=T, 6=Z.
 */
public final class Tetrominos {

	public static final int I = 0;
	public static final int J = 1;
	public static final int L = 2;
	public static final int O = 3;
	public static final int S = 4;
	public static final int T = 5;
	public static final int Z = 6;

	private Tetrominos() {
	}

	public static TPiece create(int tetrominoType, int x, int y) {
		TPiece piece;
		switch (tetrominoType) {
		case I:
			piece = new TPiece(I, x, y, GridRotation.clockwise4x4());
			addBlocksI(piece);
			break;
		case J:
			piece = new TPiece(J, x, y, GridRotation.clockwise3x3());
			addBlocksJ(piece);
			break;
		case L:
			piece = new TPiece(L, x, y, GridRotation.clockwise3x3());
			addBlocksL(piece);
			break;
		case O:
			piece = new TPiece(O, x, y, GridRotation.clockwise3x3());
			addBlocksO(piece);
			break;
		case S:
			piece = new TPiece(S, x, y, GridRotation.clockwise3x3());
			addBlocksS(piece);
			break;
		case T:
			piece = new TPiece(T, x, y, GridRotation.clockwise3x3());
			addBlocksT(piece);
			break;
		case Z:
			piece = new TPiece(Z, x, y, GridRotation.clockwise3x3());
			addBlocksZ(piece);
			break;
		default:
			throw new IllegalArgumentException("Unknown tetromino type: " + tetrominoType);
		}
		return piece;
	}

	private static void addBlocksI(TPiece piece) {
		int x = piece.x;
		int y = piece.y;
		piece.blocks.add(new TBlock(x, y, 1, 0));
		piece.blocks.add(new TBlock(x, y, 1, 1));
		piece.blocks.add(new TBlock(x, y, 1, 2));
		piece.blocks.add(new TBlock(x, y, 1, 3));
	}

	private static void addBlocksJ(TPiece piece) {
		int x = piece.x;
		int y = piece.y;
		piece.blocks.add(new TBlock(x, y, 0, 2));
		piece.blocks.add(new TBlock(x, y, 1, 0));
		piece.blocks.add(new TBlock(x, y, 1, 1));
		piece.blocks.add(new TBlock(x, y, 1, 2));
	}

	private static void addBlocksL(TPiece piece) {
		int x = piece.x;
		int y = piece.y;
		piece.blocks.add(new TBlock(x, y, 0, 0));
		piece.blocks.add(new TBlock(x, y, 1, 0));
		piece.blocks.add(new TBlock(x, y, 1, 1));
		piece.blocks.add(new TBlock(x, y, 1, 2));
	}

	private static void addBlocksO(TPiece piece) {
		int x = piece.x;
		int y = piece.y;
		piece.blocks.add(new TBlock(x, y, 0, 0));
		piece.blocks.add(new TBlock(x, y, 0, 1));
		piece.blocks.add(new TBlock(x, y, 1, 0));
		piece.blocks.add(new TBlock(x, y, 1, 1));
	}

	private static void addBlocksS(TPiece piece) {
		int x = piece.x;
		int y = piece.y;
		piece.blocks.add(new TBlock(x, y, 0, 1));
		piece.blocks.add(new TBlock(x, y, 0, 2));
		piece.blocks.add(new TBlock(x, y, 1, 0));
		piece.blocks.add(new TBlock(x, y, 1, 1));
	}

	private static void addBlocksT(TPiece piece) {
		int x = piece.x;
		int y = piece.y;
		piece.blocks.add(new TBlock(x, y, 0, 1));
		piece.blocks.add(new TBlock(x, y, 1, 0));
		piece.blocks.add(new TBlock(x, y, 1, 1));
		piece.blocks.add(new TBlock(x, y, 1, 2));
	}

	private static void addBlocksZ(TPiece piece) {
		int x = piece.x;
		int y = piece.y;
		piece.blocks.add(new TBlock(x, y, 0, 0));
		piece.blocks.add(new TBlock(x, y, 0, 1));
		piece.blocks.add(new TBlock(x, y, 1, 1));
		piece.blocks.add(new TBlock(x, y, 1, 2));
	}
}