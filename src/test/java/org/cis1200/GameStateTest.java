package org.cis1200;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.cis1200.GameState;
import org.cis1200.Piece;
import org.junit.Test;

public class GameStateTest {
    private GameState g = new GameState();

    @Test
    public void testMovingIntoWalls() {
        g.current.col = 0;
        assertFalse(g.move(0, -1));
        assertEquals(0, g.current.col);
        assertTrue(g.move(0, 1));
        assertEquals(1, g.current.col);
    }

    @Test
    public void testHardDrop() {
        g.current = Piece.create(1); // square piece
        g.current.row = 0;
        g.current.col = 4;
        g.hardDrop();
        assertEquals(2, g.board.grid[Board.ROWS - 1][4]);
        assertEquals(2, g.board.grid[Board.ROWS - 1][5]);
    }

    @Test
    public void testIncreasingSpeed() {
        int slowDelay = g.getDelay();
        g.lines = 9;
        // gap at column 0
        for (int c = 1; c < Board.COLS; c++) {
            g.board.grid[Board.ROWS - 1][c] = 1;
        }
        // place I piece in the hole
        Piece vertical = Piece.create(0);
        vertical.rotate();
        vertical.row = 0;
        vertical.col = 0;
        g.current = vertical;
        g.hardDrop();
        assertEquals(10, g.lines);
        assertTrue(g.getDelay() < slowDelay);
    }

    @Test
    public void testGameEnds() {
        assertFalse(g.gameOver);
        for (int c = 0; c < Board.COLS; c++) {
            g.board.grid[0][c] = 1;
            g.board.grid[1][c] = 1;
        }
        g.spawn();
        assertTrue(g.gameOver);
        assertFalse(g.move(1, 0));
    }
}
