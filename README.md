# Hex Puzzle Solver

A Java backtracking solver for the **kanoodle genius game** bead puzzle: 

seven pieces of five balls each
must fill a 35-hole hexagonal board. Some pieces start on the board, and the
program finds where the rest go.

## How it works

The board uses axial `(q, r)` coordinates. The solver takes the first empty hole,
tries every unused piece in every unique rotation and reflection that covers it,
and recurses. When nothing fits, it removes the last piece and tries the next option.

## Run

Requires Java 11 or newer.

    javac *.java
    java UI        # window
    java Solver    # console (starting pieces are set in main)

In the window, pick a piece, use Rotate or Flip, and click a hole to place it.
The hole you click gets the piece's anchor ball, shown in the preview.
Click a placed piece to remove it, then press Solve.

## Files

| File | Purpose |
| --- | --- |
| `Hex.java` | A board coordinate |
| `Piece.java` | Piece shapes, rotation and reflection |
| `Board.java` | Board layout and placement |
| `Solver.java` | Backtracking search and console entry point |
| `UI.java` | Swing window |
