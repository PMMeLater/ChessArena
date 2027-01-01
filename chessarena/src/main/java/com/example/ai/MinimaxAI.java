package com.example.ai;

import com.example.core.*;
import java.util.List;

public class MinimaxAI extends AbstractSearchAI {

    public MinimaxAI(AIConfig config) { super(config); }

    @Override
    public String getName() { return "Minimax (Depth " + config.maxDepth + ")"; }

    @Override
    protected Move searchRoot(Board board, GameState state, PieceColor color,
                              int depth, List<Move> rootMoves) {
        Move bestMove = null;
        int bestScore = Integer.MIN_VALUE;

        for (Move move : rootMoves) {
            Board.UndoState undo = board.makeMove(move);
            int score = minimax(board, state, depth - 1, false, color);
            board.undoMove(move, undo);
            if (isTimeUp()) return null;

            if (score > bestScore) {
                bestScore = score;
                bestMove = move;
            }
        }
        rootScore = bestScore;
        return bestMove;
    }

    private int minimax(Board board, GameState state, int depth, boolean isMaximizing, PieceColor perspective) {
        lastStats.nodesVisited++;
        if (timedOut() || ((lastStats.nodesVisited & 127) == 0 && isTimeUp())) return 0;

        if (depth == 0) {
            int eval = Evaluator.evaluate(board);
            return (perspective == PieceColor.WHITE) ? eval : -eval;
        }

        PieceColor turn = isMaximizing ? perspective : perspective.opposite();
        List<Move> legalMoves = state.getAllLegalMoves(turn);

        if (legalMoves.isEmpty()) {
            if (!state.isInCheck(turn)) return 0;
            return isMaximizing ? -MATE - depth : MATE + depth;
        }

        int best = isMaximizing ? Integer.MIN_VALUE : Integer.MAX_VALUE;
        for (Move move : legalMoves) {
            Board.UndoState undo = board.makeMove(move);
            int eval = minimax(board, state, depth - 1, !isMaximizing, perspective);
            board.undoMove(move, undo);
            best = isMaximizing ? Math.max(best, eval) : Math.min(best, eval);
        }
        return best;
    }
}
