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
        Move bookMove = openingBook.getBookMove(board, color, moveCount);
        if (bookMove != null) {
            lastStats.elapsedMillis = 0;
            lastStats.nodesVisited = 0;
            lastStats.memoryUsedBytes = 0;
            return bookMove;
        }

        // 2. Κανονική αναζήτηση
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
            int score = minimax(board, state, config.maxDepth - 1, false, color);
            board.undoMove(move, undo);

            Move lastMove = board.getLastMove();
            if (lastMove != null && lastMove.to.equals(move.from) && lastMove.from.equals(move.to)) {
                score -= 150; 
            }

            if (score > bestScore) {
                bestScore = score;
                bestMove = move;
            }
        }

        long memAfter = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
        
        lastStats.elapsedMillis = System.currentTimeMillis() - startTime;
        lastStats.depthReached = config.maxDepth;
        lastStats.memoryUsedBytes = Math.max(0, memAfter - memBefore); 
        
        return bestMove;
    }

    private int minimax(Board board, GameState state, int depth, boolean isMaximizing, PieceColor perspective) {
        lastStats.nodesVisited++;
        
        if ((lastStats.nodesVisited & 1023) == 0 && isTimeUp()) {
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
                return -100000 - depth; 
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