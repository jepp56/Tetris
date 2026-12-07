package org.cis1200;

/**
 * A single block that blows up the 3x3 area around it when it lands.
 */
public class BombPiece extends Piece {
    public BombPiece() {
        super(7);
    }

    @Override
    public void reachedBottom(Board board) {
        for (int r = row - 1; r <= row + 1; r++) {
            for (int c = col - 1; c <= col + 1; c++) {
                board.clearCell(r, c);
            }
        }
    }
}
