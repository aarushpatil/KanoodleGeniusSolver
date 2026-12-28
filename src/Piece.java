
import java.util.*;

public class Piece {

    String color;
    List<Hex> cells;

    public Piece(String color, List<Hex> cells) {
        this.color = color;
        this.cells = new ArrayList<>(cells);
    }

    // 60 degree rotation: (q,r) -> (-r,q+r)
    public Piece rotateLeft() {
        List<Hex> rotated = new ArrayList<>();

        for (Hex cell : cells) {
            rotated.add(new Hex(
                -cell.r,
                cell.q + cell.r
            ));
        }

        return new Piece(color, rotated);
    }

    // Reflect across the q-axis
    public Piece flip() {
        List<Hex> flipped = new ArrayList<>();

        for (Hex cell : cells) {
            flipped.add(new Hex(
                cell.q + cell.r,
                -cell.r
            ));
        }

        return new Piece(color, flipped);
    }

    // Generate all unique rotations and reflections
    public List<Piece> getAllRotations() {
        List<Piece> orientations = new ArrayList<>();

        Piece current = this;

        // Six rotations
        for (int i = 0; i < 6; i++) {
            orientations.add(current);
            current = current.rotateLeft();
        }

        // Six rotations of the flipped piece
        current = this.flip();

        for (int i = 0; i < 6; i++) {
            orientations.add(current);
            current = current.rotateLeft();
        }

        return orientations;
    }
}
