package com.example.ai;

import com.example.core.*;
import java.util.List;
import java.util.Random;


public class AlphaBetaAI implements ChessAI {

    private final AIConfig config;
    private final SearchStats lastStats;
    
    private long searchDeadline;
    private boolean timeUp;
    private final PolyglotOpeningBook openingBook;

    public AlphaBetaAI(AIConfig config) {
        this.config = config;
        this.lastStats = new SearchStats();
        this.openingBook = PolyglotOpeningBook.getInstance();
    }

    public void resetBook() {
        openingBook.reset();
    }

    @Override
    public String getName() { return "Alpha-Beta (Depth " + config.maxDepth + ")"; }

    @Override
    public SearchStats getLastStats() { return lastStats; }

        @Override
    public Move chooseMove(Board board, PieceColor color, int moveCount) {
        // 1. Έλεγχος στο Opening Book
        Move bookMove = openingBook.getBookMove(board, color, moveCount);
        if (bookMove != null) {
            lastStats.elapsedMillis = 0;
            lastStats.nodesVisited = 0;
            lastStats.memoryUsedBytes = 0;
            return bookMove;
        }

        // 2. Αφαίρεση του System.gc() - είναι ακριβό!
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

        // Iterative Deepening
        for (int depth = 1; depth <= config.maxDepth; depth++) {
            Move candidate = searchRoot(board, state, color, depth);
            if (timeUp) break; 
            if (candidate != null) bestMove = candidate;
        }

        long memAfter = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
        lastStats.elapsedMillis = System.currentTimeMillis() - startTime;
        lastStats.depthReached = config.maxDepth;
        lastStats.memoryUsedBytes = Math.max(0, memAfter - memBefore);
        
        return bestMove;
    }

        private Move searchRoot(Board board, GameState state, PieceColor color, int depth) {
        Move bestMove = null;
        int bestScore = Integer.MIN_VALUE;

        List<Move> rootMoves = state.getAllLegalMoves(color);

        for (Move move : rootMoves) {
            if (isTimeUp()) return null;

            Board.UndoState undo = board.makeMove(move);
            int score = -alphabeta(board, state, depth - 1, -1000000, 1000000, color.opposite());
            board.undoMove(move, undo);

            if (score == Integer.MIN_VALUE + 2 || isTimeUp()) return null;

            if (score > bestScore) {
                bestScore = score;
                bestMove = move;
            }
        }
        return bestMove;
    }

    private int alphabeta(Board board, GameState state, int depth, int alpha, int beta, PieceColor currentTurn) {
        lastStats.nodesVisited++;

        if ((lastStats.nodesVisited & 127) == 0 && isTimeUp()) {
            return Integer.MIN_VALUE + 2;
        }
        
        if (isTimeUp()) return Integer.MIN_VALUE + 2;

        if (depth == 0) {
            int eval = Evaluator.evaluate(board);
            return (currentTurn == PieceColor.WHITE) ? eval : -eval;
        }

        List<Move> legalMoves = state.getAllLegalMoves(currentTurn);

        if (legalMoves.isEmpty()) {
            if (state.isInCheck(currentTurn)) {
                return -100000 - depth * 100;
            } else {
                return 0;
            }
        }

        int bestScore = Integer.MIN_VALUE;

        for (Move move : legalMoves) {
            Board.UndoState undo = board.makeMove(move);
            int score = -alphabeta(board, state, depth - 1, -beta, -alpha, currentTurn.opposite());
            board.undoMove(move, undo);

            if (score == Integer.MIN_VALUE + 2) return score;

            if (score > bestScore) bestScore = score;
            if (score > alpha) alpha = score;

            if (alpha >= beta) break;
        }

        return bestScore;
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