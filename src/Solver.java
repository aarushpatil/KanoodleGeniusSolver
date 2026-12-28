import java.util.*;

public class Solver {
	/*


r=0         (1,0)  (2,0)  (3,0)  (4,0)
r=1     (0,1)  (1,1)  (2,1)  (3,1)  (4,1)
r=2 (-1,2) (0,2)  (1,2)  (2,2)  (3,2)  (4,2)
r=3    (-1,3)  (0,3)  (1,3)  (2,3)  (3,3)
r=4 (-2,4) (-1,4) (0,4)  (1,4)  (2,4)  (3,4)
r=5    (-2,5)  (-1,5) (0,5)  (1,5)  (2,5)
r=6        (-2,6)  (-1,6) (0,6)  (1,6)


	 */
	public static void main(String[] args) {

	    // 1. Create the board
	    Board board = new Board();

	    System.out.println("Initial board:");
	    board.printBoard();

	    // 2. Define the pieces using axial coordinates
	    Piece blue = new Piece("Blue", Arrays.asList(
	        new Hex(0, 0), new Hex(0, 1), new Hex(0, 2), new Hex(1, 2), new Hex(2, 2)
	    ));

	    Piece lightBlue = new Piece("LightBlue", Arrays.asList(
	        new Hex(1, 1), new Hex(0, 2), new Hex(1, 2), new Hex(1, 3), new Hex(1, 4)
	    ));

	    Piece green = new Piece("Green", Arrays.asList(
	        new Hex(0, 1), new Hex(-1, 2), new Hex(-1, 3), new Hex(0, 3), new Hex(-1, 4)
	    ));

	    Piece lightGreen = new Piece("LightGreen", Arrays.asList(
	        new Hex(0, 4), new Hex(-1, 5), new Hex(0, 5), new Hex(1, 5), new Hex(1, 6)
	    ));

	    Piece yellow = new Piece("Yellow", Arrays.asList(
	        new Hex(4, 2), new Hex(3, 3), new Hex(2, 4), new Hex(3, 4), new Hex(2, 5)
	    ));

	    Piece red = new Piece("Red", Arrays.asList(
	        new Hex(3, 1), new Hex(4, 1), new Hex(2, 2), new Hex(3, 2), new Hex(2, 3)
	    ));

	    Piece pink = new Piece("Pink", Arrays.asList(
	        new Hex(1, 0), new Hex(2, 0), new Hex(3, 0), new Hex(4, 0), new Hex(2, 1)
	    ));


	    Piece[] pieces = {
	        blue, lightBlue, green, lightGreen, yellow
//	        green, lightGreen, red, pink
	    };
	    
	    
	    //PLACE STARTING PIECES ON BOARD HERE
	    
	    board.placePiece(new Piece("Red", Arrays.asList(
	    	    new Hex(1,0), new Hex(1, 1), new Hex(1, 2),
	    	    new Hex(0, 1), new Hex(0, 2))), 0, 0);

    	board.placePiece(new Piece("Pink", Arrays.asList(
	    	    new Hex(-1, 2), new Hex(-1,3), new Hex(-1, 4),
	    	    new Hex(-1, 5), new Hex(0, 3))), 0, 0);
    	
	    

//    			r=0         (1,0)  (2,0)  (3,0)  (4,0)
//    			r=1     (0,1)  (1,1)  (2,1)  (3,1)  (4,1)
//    			r=2 (-1,2) (0,2)  (1,2)  (2,2)  (3,2)  (4,2)
//    			r=3    (-1,3)  (0,3)  (1,3)  (2,3)  (3,3)
//    			r=4 (-2,4) (-1,4) (0,4)  (1,4)  (2,4)  (3,4)
//    			r=5    (-2,5)  (-1,5) (0,5)  (1,5)  (2,5)
//    			r=6        (-2,6)  (-1,6) (0,6)  (1,6)

	    
	    

	    // 3. Create the solver
	    Solver solver = new Solver(board, pieces);

	    // 4. Run the solver
	    System.out.println("\nSolving...");

	    long startTime = System.currentTimeMillis();

	    boolean solved = solver.solve();

	    long endTime = System.currentTimeMillis();

	    // 5. Display results
	    if (solved) {

	        System.out.println("\nSolution found!");

	        board.printBoard();

	        System.out.println("\nPlacements:");

	        for (Placement placement : solver.getSolution()) {

	            System.out.println(
	                placement.color +
	                " at (" + placement.q + ", " + placement.r + ")"
	            );
	        }

	    } else {
	        System.out.println("\nNo solution found.");
	    }

	    System.out.println(
	        "\nTime taken: " + (endTime - startTime) + " ms"
	    );
	}	
	

    private Board board;
    private Piece[] pieces;

    private List<Placement> solution = new ArrayList<>();

    public Solver(Board board, Piece[] pieces) {
        this.board = board;
        this.pieces = pieces;
    }

    // Main entry point
    public boolean solve() {

        int totalPieceCells = 0;

        for (Piece piece : pieces) {
            totalPieceCells += piece.cells.size();
        }

        if (totalPieceCells != board.remainingCells()) {
            System.out.println("Impossible: piece area does not match board area.");
            System.out.println("Empty board cells: " + board.remainingCells());
            System.out.println("Piece cells: " + totalPieceCells);
            return false;
        }

        boolean[] used = new boolean[pieces.length];

        solution.clear();

        return backtrack(used);
    }

    private boolean backtrack(boolean[] used) {

        if (board.isFull()) {
            return true;
        }

        Hex target = findFirstEmpty();

        if (target == null) {
            return false;
        }

        for (int i = 0; i < pieces.length; i++) {

            if (used[i]) {
                continue;
            }

            Piece piece = pieces[i];

            for (Piece orientation : getUniqueOrientations(piece)) {

                for (Hex pivot : orientation.cells) {

                    int anchorQ = target.q - pivot.q;
                    int anchorR = target.r - pivot.r;

                    if (!board.isValidPlacement(
                            orientation, anchorQ, anchorR)) {
                        continue;
                    }

                    board.placePiece(
                        orientation, anchorQ, anchorR
                    );

                    used[i] = true;

                    solution.add(new Placement(
                        piece.color,
                        orientation,
                        anchorQ,
                        anchorR
                    ));

                    if (backtrack(used)) {
                        return true;
                    }

                    // Undo placement
                    solution.remove(solution.size() - 1);

                    used[i] = false;

                    board.removePiece(
                        orientation, anchorQ, anchorR
                    );
                }
            }
        }

        return false;
    }

    // Find the first unoccupied playable hexagon
    private Hex findFirstEmpty() {

        List<Hex> positions = new ArrayList<>(board.playable);

        // Consistent search order
        positions.sort(
            Comparator.comparingInt((Hex h) -> h.r)
                      .thenComparingInt(h -> h.q)
        );

        for (Hex position : positions) {

            if (!board.occupied.containsKey(position)) {
                return position;
            }
        }

        return null;
    }

    // Remove duplicate rotations/reflections
    private List<Piece> getUniqueOrientations(Piece piece) {

        List<Piece> unique = new ArrayList<>();
        Set<String> seen = new HashSet<>();

        for (Piece orientation : piece.getAllRotations()) {

            String key = orientationKey(orientation);

            if (seen.add(key)) {
                unique.add(orientation);
            }
        }

        return unique;
    }

    // Generate a translation-independent shape signature
    private String orientationKey(Piece piece) {

        int minQ = Integer.MAX_VALUE;
        int minR = Integer.MAX_VALUE;

        for (Hex cell : piece.cells) {
            minQ = Math.min(minQ, cell.q);
            minR = Math.min(minR, cell.r);
        }

        List<String> coordinates = new ArrayList<>();

        for (Hex cell : piece.cells) {
            coordinates.add(
                (cell.q - minQ) + "," + (cell.r - minR)
            );
        }

        Collections.sort(coordinates);

        return String.join(";", coordinates);
    }

    // Get the final solution
    public List<Placement> getSolution() {
        return new ArrayList<>(solution);
    }

    // Store information about a placed piece
    public static class Placement {

        public String color;
        public Piece orientation;
        public int q;
        public int r;

        public Placement(
            String color,
            Piece orientation,
            int q,
            int r
        ) {
            this.color = color;
            this.orientation = orientation;
            this.q = q;
            this.r = r;
        }
    }
}