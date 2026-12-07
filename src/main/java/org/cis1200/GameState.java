package org.cis1200;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class GameState {
    public Board board = new Board();
    public Piece current;
    public Piece next;
    int lines;
    boolean gameOver;

    public GameState() {
        current = randomPiece();
        next = randomPiece();
        lines = 0;
        gameOver = false;
        spawn();
    }

    public Piece randomPiece() {
        double chance = Math.random();
        // 5% chance of bomb spawning
        if (chance < 0.05) {
            return Piece.create(7);
        }
        // 5% chance of special piece spawning
        if (chance < 0.10) {
            return Piece.create(8);
        }
        return Piece.create((int) (Math.random() * 7));
    }

    public void spawn() {
        current = next;
        current.row = 0;
        current.col = 4;
        next = randomPiece();
        if (!board.isValid(current)) {
            gameOver = true;
        }
    }

    public boolean move(int r, int c) {
        if (gameOver) {
            return false;
        }
        int oldRow = current.row;
        int oldCol = current.col;
        current.row += r;
        current.col += c;
        if (!board.isValid(current)) {
            current.row = oldRow;
            current.col = oldCol;
            return false;
        }
        return true;
    }

    public void rotate() {
        if (!gameOver) {
            current.rotate();
            if (!board.isValid(current)) {
                current.rotate();
                current.rotate();
                current.rotate();
            }
        }
    }

    public void shift() {
        if (gameOver) {
            return;
        }
        if (!move(1, 0)) {
            lockCurrent();
        }
    }

    public void hardDrop() {
        if (gameOver) {
            return;
        }
        while (move(1, 0)) {
        }
        lockCurrent();
    }

    public void lockCurrent() {
        board.lock(current);
        lines += board.clearLines();
        spawn();
    }

    public int getDelay() {
        // minimum drop speed is 100 ms and every 10 lines cleared speeds it up by 40ms
        return Math.max(100, 500 - (lines / 10) * 40);
    }


    /**
     * Saves this game to a text file.
     *
     * @param filename the file to write
     * @throws IOException if the file cannot be written
     */
    public void save(String filename) throws IOException {
        try (PrintWriter out = new PrintWriter(new FileWriter(filename))) {
            out.println(current.type + " " + current.row + " " + current.col + " "
                    + current.blocks.length + " " + current.blocks[0].length + " "
                    + next.type);
            // saving current piece's orientation
            for (int r = 0; r < current.blocks.length; r++) {
                for (int c = 0; c < current.blocks[r].length; c++) {
                    out.print(current.blocks[r][c] + " ");
                }
                out.println();
            }
            // saving the board
            for (int r = 0; r < Board.ROWS; r++) {
                for (int c = 0; c < Board.COLS; c++) {
                    out.print(board.grid[r][c] + " ");
                }
                out.println();
            }
            out.println(lines);
        }
    }

    /**
     * Loads a saved game.
     *
     * @param filename the file to read
     * @return the game that was saved
     * @throws IOException if the file is missing, or its data is invalid
     */
    public static GameState load(String filename) throws IOException {
        try (BufferedReader in = new BufferedReader(new FileReader(filename))) {
            GameState g = new GameState();
            String[] a = in.readLine().trim().split(" ");
            if (a.length != 6) {
                throw new IOException("invalid saved data");
            }
            int type = Integer.parseInt(a[0]);
            int row = Integer.parseInt(a[1]);
            int col = Integer.parseInt(a[2]);
            int height = Integer.parseInt(a[3]);
            int width = Integer.parseInt(a[4]);
            int nextType = Integer.parseInt(a[5]);

            if (type < 0 || type > 7 || nextType < 0 || nextType > 7 || height <= 0 || width <= 0) {
                throw new IOException("Invalid piece data in save file.");
            }

            // creating the current piece
            int[][] blocks = new int[height][width];
            for (int r = 0; r < height; r++) {
                String[] cells = in.readLine().trim().split(" ");
                if (cells.length != width) {
                    throw new IOException("Invalid piece matrix.");
                }
                for (int c = 0; c < width; c++) {
                    blocks[r][c] = Integer.parseInt(cells[c]);
                    if (blocks[r][c] != 0 && blocks[r][c] != 1) {
                        throw new IOException("Invalid piece matrix.");
                    }
                }
            }
            Piece cur = Piece.create(type);
            cur.blocks = blocks;
            cur.row = row;
            cur.col = col;
            // creating the board
            for (int r = 0; r < Board.ROWS; r++) {
                String[] cells = in.readLine().trim().split(" ");
                if (cells.length != Board.COLS) {
                    throw new IOException("Invalid board row.");
                }
                for (int c = 0; c < Board.COLS; c++) {
                    int v = Integer.parseInt(cells[c]);
                    if (v < 0 || v > 8) {
                        throw new IOException("Invalid board value.");
                    }
                    g.board.grid[r][c] = v;
                }
            }
            // lines cleared
            g.lines = Integer.parseInt(in.readLine().trim());

            if (!g.board.isValid(cur)) {
                throw new IOException("org.cis1200.Piece overlaps the board.");
            }
            g.current = cur;
            g.next = Piece.create(nextType);

            return g;
        } catch (NumberFormatException | NullPointerException | ArrayIndexOutOfBoundsException e) {
            throw new IOException("Save file is corrupted.");
        }
    }

    /**
     * Reads the best number of lines cleared from a file.
     *
     * @param filename the high score file
     * @return the saved best, or 0 if the file is missing or invalid
     */
    public static int readBestLines(String filename) {
        try (BufferedReader in = new BufferedReader(new FileReader(filename))) {
            return Math.max(0, Integer.parseInt(in.readLine().trim()));
        } catch (IOException | NumberFormatException | NullPointerException e) {
            return 0;
        }
    }

    /**
     * Writes the most number of lines cleared to a file.
     *
     * @param filename the high score file
     * @param best the number to save
     * @throws IOException if the file cannot be written
     */
    public static void writeBestLines(String filename, int best) throws IOException {
        try (PrintWriter out = new PrintWriter(new FileWriter(filename))) {
            out.println(best);
        }
    }
}
