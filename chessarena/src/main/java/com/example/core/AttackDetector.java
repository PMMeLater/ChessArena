package com.example.core;

import java.util.List;

/**
 * Υπεύθυνο ΜΟΝΟ για την εύρεση του αν ένα τετράγωνο δέχεται επίθεση.
 */
public class AttackDetector {

    private static final ThreadLocal<Boolean> IN_ATTACK_CHECK =
        ThreadLocal.withInitial(() -> Boolean.FALSE);

            public static boolean isSquareAttacked(Board board, Square square, PieceColor byColor) {
        if (IN_ATTACK_CHECK.get()) return false;
        IN_ATTACK_CHECK.set(true);
        try {
            // 1. Έλεγχος από τον εχθρικό Βασιλιά (απόσταση 1 τετράγωνο)
            Square enemyKing = board.findKing(byColor);
            if (enemyKing != null) {
                int dx = Math.abs(enemyKing.x - square.x);
                int dy = Math.abs(enemyKing.y - square.y);
                if (dx <= 1 && dy <= 1 && (dx + dy) > 0) {
                    return true; // Ο εχθρικός βασιλιάς ελέγχει το τετράγωνο
                }
            }

            // 2. Έλεγχος από τα άλλα κομμάτια
            for (int x = 0; x < 8; x++) {
                for (int y = 0; y < 8; y++) {
                    Cell cell = board.get(x, y);
                    if (cell == null || cell.color != byColor) continue;
                    if (cell.piece == Piece.KING) continue; // Τον ελέγξαμε ήδη

                    Square from = new Square(x, y);
                    List<Move> attacks = MoveGenerator.generateMoves(board, from);
                    for (Move m : attacks) {
                        if (m.to.equals(square)) return true;
                    }
                }
            }
            return false;
        } finally {
            IN_ATTACK_CHECK.set(false);
        }
    }
}