package org.cis1200;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.cis1200.Piece;
import org.junit.Test;

public class BoardTest {
    private Board board = new Board();

    private void fillRow(int r) {
        for (int c = 0; c < Board.COLS; c++) {
            board.grid[r][c] = 1;
        }
    }

    @Test
    public void testClearLinesRemovesSingleRow() {
        fillRow(Board.ROWS - 1);
        // adding a block above the row
        board.grid[Board.ROWS - 2][3] = 5;
        assertEquals(1, board.clearLines());
        assertEquals(5, board.grid[Board.ROWS - 1][3]);
        assertEquals(0, board.grid[Board.ROWS - 1][0]);
        assertEquals(0, board.grid[Board.ROWS - 2][3]);
    }

    @Test
    public void testClearLinesRemovesMultipleRows() {
        fillRow(Board.ROWS - 1);
        fillRow(Board.ROWS - 2);
        fillRow(Board.ROWS - 3);
        assertEquals(3, board.clearLines());
        for (int c = 0; c < Board.COLS; c++) {
            assertEquals(0, board.grid[Board.ROWS - 1][c]);
        }
    }

    @Test
    public void testIncompleteRowsAreNotCleared() {
        fillRow(Board.ROWS - 1);
        board.grid[Board.ROWS - 1][4] = 0; // one hole
        assertEquals(0, board.clearLines());
        assertEquals(1, board.grid[Board.ROWS - 1][0]);
    }

    @Test
    public void testIsValid() {
        Piece p = Piece.create(0); // I piece covers columns col-1 .. col+2
        p.row = 5;
        p.col = 5;
        assertTrue(board.isValid(p));
        p.col = 0; // would stick out of the left wall
        assertFalse(board.isValid(p));
        p.col = 8; // would stick out of the right wall
        assertFalse(board.isValid(p));
        p.col = 5;
        p.row = Board.ROWS; // below the floor
        assertFalse(board.isValid(p));
        p.row = 5;
        board.grid[5][6] = 2; // something already there
        assertFalse(board.isValid(p));
    }

    @Test
    public void testInvalidPiecePositions() {
        Piece p = new Piece(0); //  I shape piece
        // test left edge
        p.row = 5;
        p.col = -1;
        assertFalse(board.isValid(p));
        // test right edge
        p.col = Board.COLS - 1;
        assertFalse(board.isValid(p));
        // test bottom
        p.row = Board.ROWS - 1;
        p.col = 3;
        assertFalse(board.isValid(p));
        // test if something is already there
        p.row = 5;
        p.col = 5;
        board.grid[5][6] = 5;
        assertFalse(board.isValid(p));
    }
}
