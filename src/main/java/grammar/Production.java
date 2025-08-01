package grammar;

import java.util.Objects;

public class Production {
    public String left;
    public String right;

    public Production(String left, String right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public String toString() {
        return left + " -> " + right;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Production)) return false;
        Production p = (Production) o;
        return left.equals(p.left) && right.equals(p.right);
    }

    @Override
    public int hashCode() {
        return Objects.hash(left, right);
    }
}
