package com.example.match;

import com.example.core.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Θυμάται τις θέσεις και εντοπίζει την τριπλή επανάληψη. */
class PositionTracker {
    private final List<String> positions = new ArrayList<>();

    void add(Board board, PieceColor turn) {
        StringBuilder sb = new StringBuilder();
        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 8; y++) {
                Cell cell = board.get(x, y);
                if (cell == null) sb.append("00");
                else sb.append(cell.piece.ordinal()).append(cell.color.ordinal());
            }
        }
        positions.add(sb.append(turn.ordinal()).toString());
    }

    /** Κρατά την αρχική θέση και τις θέσεις των πρώτων moves κινήσεων. */
    void truncate(int moves) {
        while (positions.size() > moves + 1) positions.remove(positions.size() - 1);
    }

    boolean isThreefold() {
        return Collections.frequency(positions, positions.get(positions.size() - 1)) >= 3;
    }
}
