package org.cis1200;

public class SpecialPiece extends Piece {
    public SpecialPiece() {
        super(8);
    }

    @Override
    public void reachedBottom(Board board) {
        for (int r = 0; r < Board.ROWS; r++) {
            board.clearCell(r, col);
        }
    }
}