package org.cis1200;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;

import org.cis1200.GameState;
import org.cis1200.Piece;
import org.junit.Test;

public class FileTest {
    private File tempFile() throws IOException {
        File f = File.createTempFile("tetris-test", ".txt");
        f.deleteOnExit();
        return f;
    }

    @Test
    public void testLoadSavedGame() throws IOException {
        GameState g = new GameState();
        g.lines = 12;
        g.board.grid[Board.ROWS - 1][3] = 6;
        g.current = Piece.create(2);
        g.current.rotate();
        g.current.row = 7;
        g.current.col = 5;
        File f = tempFile();
        g.save(f.getPath());
        GameState h = GameState.load(f.getPath());
        assertEquals(12, h.lines);
        assertEquals(6, h.board.grid[Board.ROWS - 1][3]);
        assertEquals(2, h.current.type);
        assertEquals(7, h.current.row);
        assertEquals(5, h.current.col);
        assertEquals(g.next.type, h.next.type);
    }

    @Test
    public void testExceptions() throws IOException {
        File f = tempFile();
        try (FileWriter w = new FileWriter(f)) {
            w.write("this is not a tetris save\n");
        }
        try {
            GameState.load(f.getPath());
            fail("expected an IOException ");
        } catch (IOException expected) {
            // good: bad data is reported instead of crashing
        }
    }

    @Test
    public void missingSaveFileThrowsFileNotFound() {
        try {
            GameState.load("nonexistant-file.txt");
            fail("expected FileNotFoundException");
        } catch (FileNotFoundException expected) {
            // good
        } catch (IOException other) {
            fail("wrong exception type: " + other);
        }
    }

    @Test
    public void testBestLines() throws IOException {
        File f = tempFile();
        GameState.writeBestLines(f.getPath(), 37);
        assertEquals(37, GameState.readBestLines(f.getPath()));
    }

    @Test
    public void missingBestLinesFileMeansZero() {
        assertEquals(0, GameState.readBestLines("no-such-highscore-file.txt"));
    }
}
