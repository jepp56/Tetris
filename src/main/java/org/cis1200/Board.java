package org.cis1200;

public class Board {
    public static final int ROWS = 20;
    public static final int COLS = 10;
    int[][] grid = new int[ROWS][COLS];

    public boolean isValid(Piece p) {
        for (int r = 0; r < p.blocks.length; r++) {
            for (int c = 0; c < p.blocks[r].length; c++) {
                if (p.blocks[r][c] == 1) {
                    int boardRow = p.row + r;
                    int boardCol = p.col + c;
                    if (boardCol < 0 || boardCol >= COLS || boardRow >= ROWS || boardRow < 0 || grid[boardRow][boardCol] != 0) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    public void lock(Piece p) {
        for (int r = 0; r < p.blocks.length; r++) {
            for (int c = 0; c < p.blocks[r].length; c++) {
                if (p.blocks[r][c] == 1) {
                    int boardRow = p.row + r;
                    int boardCol = p.col + c;
                    if (boardRow >= 0 && boardRow < ROWS && boardCol >= 0 && boardCol < COLS) {
                        grid[boardRow][boardCol] = p.getColor();
                    }
                }
            }
        }
        p.reachedBottom(this);
    }

    public void clearCell(int r, int c) {
        if (r >= 0 && r < ROWS && c >= 0 && c < COLS) {
            grid[r][c] = 0;
        }
    }

    public int clearLines() {
        int cleared = 0;
        int r = ROWS - 1;
        while (r >= 0) {
            boolean full = true;
            for (int c = 0; c < COLS; c++) {
                if (grid[r][c] == 0) {
                    full = false;
                    break;
                }
            }
            if (full) {
                for (int i = r; i > 0; i--) {
                    grid[i] = grid[i - 1].clone();
                }
                grid[0] = new int[COLS];
                cleared++;
            } else {
                r--;
            }
        }
        return cleared;
    }
}
