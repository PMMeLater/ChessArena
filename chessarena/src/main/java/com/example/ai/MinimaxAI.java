package com.example.ai;

import com.example.core.Board;
import com.example.core.GameState;
import com.example.core.Move;
import com.example.core.PieceColor;
import com.example.core.Evaluator;

import java.util.List;

public class MinimaxAI implements ChessAI {

    private final AIConfig config;
    private final SearchStats lastStats;
    
    private long searchDeadline;
    private boolean timeUp;

    public MinimaxAI(AIConfig config) {
        this.config = config;
        this.lastStats = new SearchStats();
    }

    @Override
    public String getName() {
        return "Minimax (Depth " + config.maxDepth + ")";
    }

    @Override
    public SearchStats getLastStats() {
        return lastStats;
    }

        @Override
    public Move chooseMove(Board board, PieceColor color) {
        // 1. Μέτρηση μνήμης πριν (καλούμε τον GC για να καθαρίσει τα σκουπίδια και να έχουμε καθαρή μέτρηση)
        System.gc();
        long memBefore = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
        
        long startTime = System.currentTimeMillis();
        searchDeadline = startTime + config.thinkTimeMillis;
        timeUp = false;

        lastStats.nodesVisited = 0;
        lastStats.depthReached = 0;

        GameState state = new GameState(board);
        state.setCurrentTurn(color);

        List<Move> rootMoves = state.getAllLegalMoves(color);
        if (rootMoves.isEmpty()) return null;

        Move bestMove = rootMoves.get(0);
        int bestScore = Integer.MIN_VALUE;

                                    for (Move move : rootMoves) {
            if (isTimeUp()) break;

            Board.UndoState undo = board.makeMove(move);
            // Εδώ ο Minimax επιστρέφει το σκορ για τον `color` (αυτόν που σκέφτεται)
            int score = minimax(board, state, config.maxDepth - 1, false, color);
            board.undoMove(move, undo);

            Move lastMove = board.getLastMove();
            if (lastMove != null && lastMove.to.equals(move.from) && lastMove.from.equals(move.to)) {
                score -= 150; 
            }

            if (score > bestScore) { // ΧΩΡΙΣ Math.random() εδώ!
                bestScore = score;
                bestMove = move;
            }
        }

        // 2. Μέτρηση μνήμης μετά
        long memAfter = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
        
        lastStats.elapsedMillis = System.currentTimeMillis() - startTime;
        lastStats.depthReached = config.maxDepth;
        lastStats.memoryUsedBytes = memAfter - memBefore; 
        
        return bestMove;
    }

        private int minimax(Board board, GameState state, int depth, boolean isMaximizing, PieceColor perspective) {
        lastStats.nodesVisited++;
        
        if ((lastStats.nodesVisited & 1023) == 0 && isTimeUp()) {
            return 0; 
        }

        if (depth == 0) {
            // Παίρνουμε το σκορ από την οπτική των Λευκών
            int eval = Evaluator.evaluate(board); 
            // Το μετατρέπουμε σε σκορ από την οπτική αυτού που έχει σειρά (perspective)
            return (perspective == PieceColor.WHITE) ? eval : -eval;
        }

        PieceColor currentTurn = isMaximizing ? perspective : perspective.opposite();
        List<Move> legalMoves = state.getAllLegalMoves(currentTurn);

        if (legalMoves.isEmpty()) {
            if (state.isInCheck(currentTurn)) {
                // Αν υπάρχει checkmate, ο παίκτης που έχει σειρά έχασε
                return -100000 - depth; 
            } else {
                return 0; // Stalemate
            }
        }

        if (isMaximizing) {
            int maxEval = Integer.MIN_VALUE;
            for (Move move : legalMoves) {
                Board.UndoState undo = board.makeMove(move);
                int eval = minimax(board, state, depth - 1, false, perspective);
                board.undoMove(move, undo);
                maxEval = Math.max(maxEval, eval);
            }
            return maxEval;
        } else {
            int minEval = Integer.MAX_VALUE;
            for (Move move : legalMoves) {
                Board.UndoState undo = board.makeMove(move);
                int eval = minimax(board, state, depth - 1, true, perspective);
                board.undoMove(move, undo);
                minEval = Math.min(minEval, eval);
            }
            return minEval;
        }
    }

    private boolean isTimeUp() {
        if (timeUp) return true;
        if (System.currentTimeMillis() > searchDeadline) {
            timeUp = true;
            return true;
        }
        return false;
    }
}