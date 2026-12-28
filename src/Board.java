import java.util.*;

public class Board {

	// All valid hexagonal positions
	Set<Hex> playable = new HashSet<>();

	// Occupied positions and their piece colors
	Map<Hex, String> occupied = new HashMap<>();

	// Original board layout (1 = playable, 0 = outside)
	private static final boolean[][] LAYOUT = {
			{ false, true, true, true, true, false },
			{ true, true, true, true, true, false },
			{ true, true, true, true, true, true },
			{ true, true, true, true, true, false },
			{ true, true, true, true, true, true },
			{ true, true, true, true, true, false },
			{ false, true, true, true, true, false } };

	public Board() {
		this(LAYOUT);
	}

	public Board(boolean[][] layout) {

		for (int row = 0; row < layout.length; row++) {
			for (int col = 0; col < layout[row].length; col++) {

				if (layout[row][col]) {
					playable.add(offsetToAxial(col, row));
				}
			}
		}
	}

	// Odd-r offset -> axial
	public static Hex offsetToAxial(int col, int row) {

	    int q = col - (row - (row & 1)) / 2;

	    return new Hex(q, row);
	}

	// Axial -> odd-r offset
	public static Hex axialToOffset(int q, int r) {

	    int col = q + (r - (r & 1)) / 2;

	    return new Hex(col, r);
	}
	
	// Check whether a piece fits at an axial position
	public boolean isValidPlacement(Piece piece, int q, int r) {

		for (Hex cell : piece.cells) {

			Hex position = new Hex(cell.q + q, cell.r + r);

			// Position must exist on the board
			if (!playable.contains(position)) {
				return false;
			}

			// Position must not already be occupied
			if (occupied.containsKey(position)) {
				return false;
			}
		}

		return true;
	}

	// Place a piece using an axial anchor position
	public boolean placePiece(Piece piece, int q, int r) {

		if (!isValidPlacement(piece, q, r)) {
			return false;
		}

		for (Hex cell : piece.cells) {

			Hex position = new Hex(cell.q + q, cell.r + r);

			occupied.put(position, piece.color);
		}

		return true;
	}

	// Remove a piece during backtracking
	public void removePiece(Piece piece, int q, int r) {

		for (Hex cell : piece.cells) {

			Hex position = new Hex(cell.q + q, cell.r + r);

			occupied.remove(position);
		}
	}

	// Check whether the entire board is filled
	public boolean isFull() {
		return occupied.size() == playable.size();
	}

	// Number of remaining playable positions
	public int remainingCells() {
		return playable.size() - occupied.size();
	}

	// Print the board using its original offset-row layout
	public void printBoard() {

	    int maxCells = 0;

	    // Find the widest row
	    for (boolean[] row : LAYOUT) {
	        int count = 0;

	        for (boolean cell : row) {
	            if (cell) count++;
	        }

	        maxCells = Math.max(maxCells, count);
	    }

	    for (int row = 0; row < LAYOUT.length; row++) {

	        int rowCells = 0;

	        for (boolean cell : LAYOUT[row]) {
	            if (cell) rowCells++;
	        }

	        // Center each row relative to the widest row
	        int indent = (maxCells - rowCells) * 2;

	        System.out.print(" ".repeat(indent));

	        for (int col = 0; col < LAYOUT[row].length; col++) {

	            if (!LAYOUT[row][col]) continue;

	            Hex position = offsetToAxial(col, row);

	            if (occupied.containsKey(position)) {
	                String name = occupied.get(position);
	                // Lowercase b/g for LightBlue/LightGreen
	                char letter = name.startsWith("Light")
	                    ? Character.toLowerCase(name.charAt(5))
	                    : name.charAt(0);
	                System.out.print(" " + letter + "  ");
	            } else {
	                System.out.print(" .  ");
	            }
	        }

	        System.out.println();
	    }
	}
}