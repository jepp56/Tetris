=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=
CIS 1200 org.cis1200.Game Project README
PennKey: 42639115
=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=:=

===================
=: Core Concepts :=
===================

- List the four core concepts, the features they implement, and why each feature
  is an appropriate use of the concept. Incorporate the feedback you got after
  submitting your proposal.

  1. 2D Arrays
       Board.java represents the Tetris board using a 2D int[20][10] array,
       where 0 represents an empty cell and values 1–8 represent occupied cells with different colors.
       This array allows the program to keep track of the position of every block on the board.
       I used a 2D array because the Tetris board is a grid with rows and columns,
       so each cell can be accessed directly using its row and column indices.
       I also used 2D arrays to store the shape of each of the 7 Tetris pieces.

  2.  File I/O
       org.cis1200.GameState.java uses file I/O to save and load the player's game state.
       The save() method stores information like the board's contents, current piece, next piece,
       and number of cleared lines to a file. The load() method reads this information and reconstructs
       the game so the player can continue where they left off. File I/O is important because it
       allows game data to be stored even after the program is closed and tracks the high score.

  3. Inheritance / Dynamic Dispatch
       org.cis1200.Piece is the parent class (all seven normal pieces are org.cis1200.Piece objects).
       org.cis1200.BombPiece and org.cis1200.SpecialPiece extends org.cis1200.Piece and overrides the reachedBottom()
       function because they both have different effects once placed down.
       While a normal piece would do nothing once it reaches the bottom, a bomb
       would clear the 3x3 area and the special piece would clear the column it lands on.

  4. JUnit Testing
       This project uses JUnit to test core game logic without the GUI. Classes like Board,
       org.cis1200.Piece, and org.cis1200.GameState don't have any graphical interface, which allows their methods
       to be tested individually. My tests cover piece movement and rotation, collision detection,
       line clearing, special piece effects, etc. I also included edge cases like as moving pieces
       beyond board boundaries and loading corrupted files.

===============================
=: File Structure Screenshot :=
===============================
- Include a screenshot of your project's file structure. This should include
  all of the files in your project, and the folders they are in. You can
  upload this screenshot in your homework submission to gradescope, named
  "file_structure.png".

=========================
=: Your Implementation :=
=========================

- Provide an overview of each of the classes in your code, and what their
  function is in the overall game.

    org.cis1200.Piece:
        The org.cis1200.Piece class stores all 7 of the classic Tetris piece shapes with 2D arrays,
        and tracks a piece's position and type. It has general functions for movement
        amd rotation, and getter methods for color and shape.
    org.cis1200.BombPiece:
        org.cis1200.BombPiece is a subclass of org.cis1200.Piece which overwrites the reachedBottom() method so that
        when the bomb piece is placed, it clears the surrounding 3x3 area.
    org.cis1200.SpecialPiece:
        org.cis1200.SpecialPiece is also a subclass of org.cis1200.Piece which overwrites reachedBottom(). When the
        piece is placed, the column it lands on would be cleared.
    Board:
        The Board class represents the Tetris board as a 20 by 10 grid. It has functions that check
        if the board is valid, handles clearing lines, and locking pieces in place once they
        reach the bottom.
    org.cis1200.GameState:
        The org.cis1200.GameState class combines the org.cis1200.Piece classes and Board class to create a whole game.
        It has functions for generating new pieces, moving pieces, rotation, game-over conditions,
        and saving and loading the game with file i/o
    org.cis1200.Game:
        The org.cis1200.Game class creates the graphical interface of the game. It creates a org.cis1200.GameState and
        draws the board and game pieces, displays the lines cleared and next piece, creates the
        restart and how to play buttons, and processes user inputs through keyboard controls


- Were there any significant stumbling blocks while you were implementing your
  game (related to your design, or otherwise)?

    I think the biggest challenge was figuring out how to divide the game's functionality
    between different classes and deciding which elements needed to be their own classes.
    At first, it was difficult to determine which methods belonged in classes like Board,
    org.cis1200.GameState, and org.cis1200.Piece, especially because some of their responsibilities were closely related.

- Evaluate your design. Is there a good separation of functionality? How well is
  private state encapsulated? What would you refactor, if given the chance?

    I tried to maintain good separation of functionality in my design, so I could do JUnit tests
    of each component individually. For example, I kept all of GUI stuff in the org.cis1200.Game class only.
    However, some of my state variables and methods could probably be better encapsulated.
    If I were to refactor, I would look to see where I could make more fields private and
    provide getter methods when needed.


========================
=: External Resources :=
========================

- Cite any external resources (images, tutorials, etc.) that you may have used
  while implementing your game.

