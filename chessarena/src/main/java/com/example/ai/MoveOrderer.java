package com.example.ai;

import com.example.core.*;
import java.util.List;

/** MVV-LVA: πρώτα οι αιχμαλωτίσεις πολύτιμου θύματος με φθηνό κομμάτι. */
public final class MoveOrderer {
    private static final int[] VALUE = {1, 3, 3, 5, 9, 100}; // σειρά του enum Piece

    private MoveOrderer() {}

    public static void order(Board board, List<Move> moves) {
        moves.sort((a, b) -> Integer.compare(priority(board, b), priority(board, a)));
    }

    private static int priority(Board board, Move m) {
        int score = m.promotion != null ? 100 * VALUE[m.promotion.ordinal()] : 0;
        Cell victim = board.get(m.to);
        if (victim != null) {
            score += 1000 * VALUE[victim.piece.ordinal()] - VALUE[board.get(m.from).piece.ordinal()];
        }
        return score;
    }
}
