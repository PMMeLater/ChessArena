package com.example.ai;

import com.example.core.*;
import java.util.ArrayList;
import java.util.List;

public class AlphaBetaAI extends AbstractSearchAI {

    private static final int INFINITY = 1000000;

    public AlphaBetaAI(AIConfig config) { super(config); }

    @Override
    public String getName() { return "Alpha-Beta (Depth " + config.maxDepth + ")"; }

    @Override
    protected Move searchRoot(Board board, GameState state, PieceColor color,
                              int depth, List<Move> rootMoves) {
        List<Move> moves = new ArrayList<>(rootMoves);
        if (config.moveOrdering) MoveOrderer.order(board, moves);

        Move bestMove = null;
        int bestScore = Integer.MIN_VALUE;
        int alpha = -INFINITY;

        for (Move move : moves) {
            Board.UndoState undo = board.makeMove(move);
            int score = -alphabeta(board, state, depth - 1, -INFINITY, -alpha, color.opposite());
            board.undoMove(move, undo);
            if (isTimeUp()) return null;

            if (score > bestScore) {
                bestScore = score;
                bestMove = move;
            }
            alpha = Math.max(alpha, score);
        }
        rootScore = bestScore;
        return bestMove;
    }

    private int alphabeta(Board board, GameState state, int depth, int alpha, int beta, PieceColor turn) {
        lastStats.nodesVisited++;
        if (isTimeUp()) return 0; // η ρίζα απορρίπτει όλο το βάθος

        if (depth == 0) {
            int eval = Evaluator.evaluate(board);
            return (turn == PieceColor.WHITE) ? eval : -eval;
        }

        List<Move> legalMoves = state.getAllLegalMoves(turn);
        if (legalMoves.isEmpty()) {
            return state.isInCheck(turn) ? -MATE - depth : 0;
        }
        if (config.moveOrdering) MoveOrderer.order(board, legalMoves);

        int bestScore = Integer.MIN_VALUE;
        for (Move move : legalMoves) {
            Board.UndoState undo = board.makeMove(move);
            int score = -alphabeta(board, state, depth - 1, -beta, -alpha, turn.opposite());
            board.undoMove(move, undo);
            if (timedOut()) return 0;

            bestScore = Math.max(bestScore, score);
            alpha = Math.max(alpha, score);
            if (alpha >= beta) break;
        }
        return bestScore;
    }
}
