
import java.util.Objects;

public class Hex {

    final int q;
    final int r;

    public Hex(int q, int r) {
        this.q = q;
        this.r = r;
    }

    // Allows Hex objects to work correctly in HashSet and HashMap
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Hex)) return false;

        Hex other = (Hex) obj;
        return q == other.q && r == other.r;
    }

    @Override
    public int hashCode() {
        return Objects.hash(q, r);
    }

    @Override
    public String toString() {
        return "(" + q + ", " + r + ")";
    }
}
