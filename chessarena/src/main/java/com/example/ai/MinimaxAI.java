package com.example.ai;

import com.example.core.*;
import java.util.List;

public class MinimaxAI implements ChessAI {

    private final AIConfig config;
    private final SearchStats lastStats;
    
    private long searchDeadline;
    private boolean timeUp;
    private final PolyglotOpeningBook openingBook;

    public MinimaxAI(AIConfig config) {
        this.config = config;
        this.lastStats = new SearchStats();
        this.openingBook = PolyglotOpeningBook.getInstance();
    }

    public void resetBook() {
        openingBook.reset();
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
    public Move chooseMove(Board board, PieceColor color, int moveCount) {
        // 1. Έλεγχος στο Opening Book
        Move bookMove = config.useBook ? openingBook.getBookMove(board, color, moveCount) : null;
        if (bookMove != null) {
            lastStats.elapsedMillis = 0;
            lastStats.nodesVisited = 0;
            lastStats.memoryUsedBytes = 0;
            return bookMove;
        }

        // 2. Αναζήτηση με iterative deepening (ίδιες συνθήκες με τον Alpha-Beta)
        long memBefore = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
        long startTime = System.currentTimeMillis();
        searchDeadline = config.thinkTimeMillis > 0 ? startTime + config.thinkTimeMillis : Long.MAX_VALUE;
        timeUp = false;
        lastStats.nodesVisited = 0;
        lastStats.depthReached = 0;
        lastStats.score = 0;

        GameState state = new GameState(board);
        state.setCurrentTurn(color);

        List<Move> rootMoves = state.getAllLegalMoves(color);
        if (rootMoves.isEmpty()) return null;

        Move bestMove = rootMoves.get(0);

        for (int depth = 1; depth <= config.maxDepth; depth++) {
            Move candidate = null;
            int bestScore = Integer.MIN_VALUE;

            for (Move move : rootMoves) {
                Board.UndoState undo = board.makeMove(move);
                int score = minimax(board, state, depth - 1, false, color);
                board.undoMove(move, undo);
                if (isTimeUp()) break;

                if (score > bestScore) {
                    bestScore = score;
                    candidate = move;
                }
            }
            if (timeUp) break; // το ημιτελές βάθος απορρίπτεται

            bestMove = candidate;
            lastStats.score = bestScore;
            lastStats.depthReached = depth;
        }

        long memAfter = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
        lastStats.elapsedMillis = System.currentTimeMillis() - startTime;
        lastStats.memoryUsedBytes = Math.max(0, memAfter - memBefore);
        return bestMove;
    }

    private int minimax(Board board, GameState state, int depth, boolean isMaximizing, PieceColor perspective) {
        lastStats.nodesVisited++;
        
        if (timeUp || ((lastStats.nodesVisited & 127) == 0 && isTimeUp())) {
            return 0; 
        }

        if (depth == 0) {
            int eval = Evaluator.evaluate(board); 
            return (perspective == PieceColor.WHITE) ? eval : -eval;
        }

        PieceColor currentTurn = isMaximizing ? perspective : perspective.opposite();
        List<Move> legalMoves = state.getAllLegalMoves(currentTurn);

        if (legalMoves.isEmpty()) {
            if (state.isInCheck(currentTurn)) {
                return isMaximizing ? -100000 - depth : 100000 + depth;
            } else {
                return 0;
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