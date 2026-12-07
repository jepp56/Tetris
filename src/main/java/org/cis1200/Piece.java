package org.cis1200;

public class Piece {

    static final int[][][] SHAPES = {
            {{1, 1, 1, 1}},           // I
            {{1, 1}, {1, 1}},         // O
            {{0, 1, 0}, {1, 1, 1}},   // T
            {{0, 1, 1}, {1, 1, 0}},   // S
            {{1, 1, 0}, {0, 1, 1}},   // Z
            {{1, 0, 0}, {1, 1, 1}},   // J
            {{0, 0, 1}, {1, 1, 1}}    // L
    };

    // type = number b/w 0 and 6 which correlates to an index of SHAPES; 7 = bomb piece; 8 = special piece
    int type;
    // row and col of the top left most coordinate of the piece
    int row;
    int col;
    // a copy of the shape
    int[][] blocks;

    public Piece(int type) {
        this.type = type;
        // bomb piece or special piece
        if (type == 7 || type == 8) {
            blocks = new int[][]{{1}};
        } else {
            blocks = copyShape(SHAPES[type]);
        }
    }

    public int[][] copyShape(int[][] shape) {
        int[][] copy = new int[shape.length][];
        for (int i = 0; i < shape.length; i++) {
            copy[i] = shape[i].clone();
        }
        return copy;
    }

    public int getColor() {
        return type + 1;
    }

    public int[][] getBlocks() {
        return copyShape(blocks);
    }

    public void rotate() {
        // type = 1 = a square
        if (type != 1) {
            int rows = blocks.length;
            int cols = blocks[0].length;
            int[][] rotated = new int[cols][rows];
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    rotated[c][rows - 1 - r] = blocks[r][c];
                }
            }
            blocks = rotated;
        }
    }

    // normal pieces don't do anything once they are placed
    public void reachedBottom(Board board) {
    }

    public static Piece create(int type) {
        if (type == 7) {
            return new BombPiece();
        }
        else if (type == 8) {
            return new SpecialPiece();
        } else {
            return new Piece(type);
        }
    }
}
