package org.cis1200;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.*;

import org.cis1200.GameState;
import org.cis1200.Piece;
import org.junit.Test;

public class PieceTest {
    @Test

    public void testRotation() {
        Piece t = Piece.create(2); // T shape
        int[][] original = t.getBlocks();
        t.rotate();
        int[][] expected = {
                {1, 0},
                {1, 1},
                {1, 0}
        };
        assertTrue(Arrays.deepEquals(expected, t.blocks));
        t.rotate();
        t.rotate();
        t.rotate();
        assertTrue(Arrays.deepEquals(original, t.blocks));
    }

    @Test
    public void testSquareRotation() {
        Piece o = Piece.create(1);
        int[][] before = {{0, 0}, {0, 1}, {1, 0}, {1, 1}};
        o.rotate();
        assertTrue(Arrays.deepEquals(before, o.blocks));
    }

    @Test
    public void testInvalidRotation() {
        GameState g = new GameState();
        Piece s = Piece.create(3); // s shaped
        s.rotate(); // vertical
        s.col = 8;
        s.row = 5;
        g.current = s;
        int[][] original = s.getBlocks();
        g.rotate();
        assertTrue(Arrays.deepEquals(original, s.blocks));
    }

    @Test
    public void testBomb() {
        Board board = new Board();
        // making a U shaped full of blocks that the bomb should clear
        board.grid[19][4] = 1;
        board.grid[19][5] = 1;
        board.grid[19][6] = 1;
        board.grid[18][4] = 1;
        board.grid[18][6] = 1;
        // outside explosion area
        board.grid[18][3] = 1;
        Piece bomb = Piece.create(7);
        bomb.row = 18;
        bomb.col = 5;
        board.lock(bomb);
        // check that the entire 3x3 area was cleared
        for (int r = 18; r <= 19; r++) {
            for (int c = 4; c <= 6; c++) {
                assertEquals(0, board.grid[r][c]);
            }
        }
        // check that the outside block is still there
        assertEquals(1, board.grid[18][3]);
    }

    @Test
    public void testSpecialPiece() {
        Board board = new Board();
        // fill column 5 with blocks
        for (int r = 0; r < Board.ROWS; r++) {
            board.grid[r][5] = 1;
        }
        board.grid[10][4] = 2;
        board.grid[10][6] = 3;
        Piece special = Piece.create(8);
        special.row = 10;
        special.col = 5;
        board.lock(special);
        // check that the entire column was cleared
        for (int r = 0; r < Board.ROWS; r++) {
            assertEquals(0, board.grid[r][5]);
        }
        // check that other columns aren't changed
        assertEquals(2, board.grid[10][4]);
        assertEquals(3, board.grid[10][6]);
    }

    @Test
    public void testPieceReachesBottom() {
        Board board = new Board();
        Piece o = Piece.create(1);
        o.row = 18;
        o.col = 4;
        board.lock(o);
        assertEquals(2, board.grid[18][4]);
        assertEquals(2, board.grid[19][5]);
    }
}
