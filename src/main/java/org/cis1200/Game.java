package org.cis1200;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.io.FileNotFoundException;
import java.io.IOException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class Game extends JPanel implements KeyListener {
    private static final long serialVersionUID = 1L;
    private static final int CELL = 30;
    private static final String SAVE_FILE = "tetris_save.txt";
    private static final String BEST_FILE = "tetris_highscore.txt";

    private static final String INSTRUCTIONS =
        "ABOUT THE GAME\n"
                + "   Pieces fall from the top. Fill a complete row to clear it.\n"
                + "   The game ends when the stack reaches the top. "
        + "\n\n"
        + "HOW TO PLAY\n"
                + "   Left & Right arrows:  move the piece horizontally\n"
                + "   Up arrow:  rotates the piece clockwise 90 degrees\n"
                + "   Down arrow:  drop one row\n"
                + "   Space:  instantly drops piece to the bottom\n"
                + "   P:  pause        R:  restart\n"
                + "   S:  save game    L:  load game\n"
        + "\n"
        + "FEATURES\n"
                + "   - White single blocks is a bomb piece that clears the 3x3 area around them.\n"
                + "   - Pink single blocks is a special piece that clears the entire column.\n"
                + "   - Every 10 lines the level goes up and the pieces fall faster.\n";

    private static final Color[] COLORS = {
        // empty pieces are blck    
        Color.BLACK,
        // I = cyan    
        Color.CYAN,      
        // squares = yellow    
        Color.YELLOW,    
        // s = magenta    
        Color.MAGENTA,  
        // T = green  
        Color.GREEN,     
        // J = red    
        Color.RED,
        // z = blue    
        Color.BLUE,     
        // L = orange    
        Color.ORANGE,   
        // bomb = white
        Color.WHITE,
        // special piece = pink
        Color.PINK
    };

    private GameState state = new GameState();
    private Timer timer;
    private boolean paused = false;
    private boolean instructionsOpen = true;
    private int bestLines;
    private boolean newBest = false;
    private final JButton replayButton = new JButton("Play Again");

    public Game() {
        setPreferredSize(new Dimension(Board.COLS * CELL + 250, Board.ROWS * CELL));
        setBackground(Color.DARK_GRAY);
        setFocusable(true);
        addKeyListener(this);
        setLayout(null);
        JButton restartButton = new JButton("Restart");
        JButton instructionsButton = new JButton("How to Play");
        restartButton.setBounds(Board.COLS * CELL + 15, 500, 130, 30);
        restartButton.addActionListener(e -> restartGame());
        instructionsButton.setBounds(Board.COLS * CELL + 15, 540, 130, 30);
        instructionsButton.addActionListener(e -> showInstructions());
        replayButton.setBounds(85, 340, 130, 36);
        replayButton.addActionListener(e -> restartGame());
        replayButton.setVisible(false);
        add(restartButton);
        add(instructionsButton);
        add(replayButton);
        bestLines = GameState.readBestLines(BEST_FILE);

        timer = new Timer(state.getDelay(), e -> {
            if (!instructionsOpen && !paused && !state.gameOver) {
                state.shift();
                afterMove();
                timer.setDelay(state.getDelay());
            }
            repaint();
        });
        timer.start();
    }

    private void showInstructions() {
        instructionsOpen = true;
        JOptionPane.showMessageDialog(this, INSTRUCTIONS, "How to Play", JOptionPane.INFORMATION_MESSAGE);
        instructionsOpen = false;
        requestFocusInWindow();
    }

    private void restartGame() {
        state = new GameState();
        paused = false;
        newBest = false;
        timer.setDelay(state.getDelay());
        afterMove();
        requestFocusInWindow();
        repaint();
    }

    private void afterMove() {
        if (state.lines > bestLines) {
            bestLines = state.lines;
            newBest = true;
            try {
                GameState.writeBestLines(BEST_FILE, bestLines);
            } catch (IOException ex) {
                System.out.println("Could not save best lines: " + ex.getMessage());
            }
        }
        replayButton.setVisible(state.gameOver);
    }

    private void drawCell(Graphics g, int x, int y, int colorId) {
        g.setColor(COLORS[colorId]);
        g.fillRect(x, y, CELL, CELL);
        g.setColor(Color.DARK_GRAY);
        g.drawRect(x, y, CELL, CELL);
    }

    // helper function for drawing ghost pieces and actual pieces
    private void drawPiece(Graphics g, Piece p, int x, int y, boolean ghost) {
        for (int r = 0; r < p.blocks.length; r++) {
            for (int c = 0; c < p.blocks[r].length; c++) {
                if (p.blocks[r][c] == 1) {
                    int cellX = x + c * CELL;
                    int cellY = y + r * CELL;
                    if (ghost) {
                        g.setColor(COLORS[p.getColor()]);
                        g.drawRect(cellX + 1, cellY + 1, CELL - 2, CELL - 2);
                    } else {
                        drawCell(g, cellX, cellY, p.getColor());
                    }
                }
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int boardW = Board.COLS * CELL;
        int boardH = Board.ROWS * CELL;
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, boardW, boardH);
        g.setColor(new Color(60, 60, 60));
        for (int x = 0; x <= boardW; x += CELL) {
            g.drawLine(x, 0, x, boardH);
        }
        for (int y = 0; y <= boardH; y += CELL) {
            g.drawLine(0, y, boardW, y);
        }
        // locked blocks
        for (int r = 0; r < Board.ROWS; r++) {
            for (int c = 0; c < Board.COLS; c++) {
                int v = state.board.grid[r][c];
                if (v != 0) {
                    drawCell(g, c * CELL, r * CELL, v);
                }
            }
        }
        // Ghost outline and the falling piece
        Piece p = state.current;

        if (!state.gameOver) {
            int startRow = p.row;
            // Find ghost position
            while (state.board.isValid(p)) {
                p.row++;
            }
            p.row--;
            drawPiece(g, p, p.col * CELL, p.row * CELL, true);
            // Draw actual piece
            p.row = startRow;
            drawPiece(g, p, p.col * CELL, p.row * CELL, false);
        }

        drawSidePanel(g);

        if (state.gameOver || paused) {
            g.setColor(new Color(0, 0, 0, 150)); // dim the board
            g.fillRect(0, 0, boardW, boardH);
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 28));
            if (state.gameOver) {
                g.drawString("GAME OVER", 60, 250);
                g.setFont(new Font("Arial", Font.BOLD, 18));
                g.drawString("Lines cleared: " + state.lines, 70, 285);
                if (newBest) {
                    g.setColor(Color.YELLOW);
                    g.drawString("New best!", 105, 315);
                }
            } else {
                g.drawString("PAUSED", 90, 280);
            }
        }
    }

    private void drawSidePanel(Graphics g) {
        int sx = Board.COLS * CELL + 15;
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 16));
        g.drawString("Lines: " + state.lines, sx, 55);
        g.drawString("Best Lines: " + bestLines, sx, 80);
        g.drawString("Next:", sx, 120);
        drawPiece(g, state.next, sx + 40, 145, false);
        g.setFont(new Font("Arial", Font.PLAIN, 12));
        g.drawString("Arrows: move/rotate", sx, 300);
        g.drawString("Space: hard drop", sx, 320);
        g.drawString("P: pause   R: restart", sx, 340);
        g.drawString("S: save    L: load", sx, 360);
        g.drawString("White block = bomb", sx, 410);
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        if (key == KeyEvent.VK_R || (key == KeyEvent.VK_ENTER && state.gameOver)) {
            restartGame();
        } else if (key == KeyEvent.VK_P) {
            paused = !paused;
        } else if (key == KeyEvent.VK_S) {
            saveGame();
        } else if (key == KeyEvent.VK_L) {
            loadGame();
        } else if (!paused && !state.gameOver) {
            if (key == KeyEvent.VK_LEFT) {
                state.move(0, -1);
            } else if (key == KeyEvent.VK_RIGHT) {
                state.move(0, 1);
            } else if (key == KeyEvent.VK_DOWN) {
                state.shift();
            } else if (key == KeyEvent.VK_UP) {
                state.rotate();
            } else if (key == KeyEvent.VK_SPACE) {
                state.hardDrop();
            }
        }
        afterMove();
        repaint();
    }

    private void saveGame() {
        try {
            state.save(SAVE_FILE);
            JOptionPane.showMessageDialog(this, "org.cis1200.Game saved!");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not save: " + ex.getMessage());
        }
        requestFocusInWindow();
    }

    private void loadGame() {
        try {
            state = GameState.load(SAVE_FILE);
            timer.setDelay(state.getDelay());
            paused = true; // start paused so the player can get ready
        } catch (FileNotFoundException ex) {
            JOptionPane.showMessageDialog(this, "No saved game found.");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not load: " + ex.getMessage());
        }
        requestFocusInWindow();
    }

    @Override
    public void keyReleased(KeyEvent e) {
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Tetris");
            Game game = new Game();
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.add(game);
            frame.pack();
            frame.setResizable(false);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            game.showInstructions();
        });
    }
}
