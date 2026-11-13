package com.example.core;

import java.util.Objects;

/**
 * A square on the 8×8 chess board.
 * (0,0) is bottom-left (a1). (7,7) is top-right (h8).
 */
public final class Square {

    public final int x;   // file: 0 (a) to 7 (h)
    public final int y;   // rank: 0 (1) to 7 (8)

    public Square(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public boolean isValid() {
        return x >= 0 && x < 8 && y >= 0 && y < 8;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Square)) return false;
        Square other = (Square) o;
        return x == other.x && y == other.y;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }
}