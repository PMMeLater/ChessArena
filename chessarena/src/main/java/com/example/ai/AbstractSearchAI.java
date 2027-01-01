package com.example.ai;

import com.example.core.*;
import java.util.List;

/** Ό,τι είναι κοινό: opening book, χρόνος, iterative deepening, στατιστικά. */
abstract class AbstractSearchAI implements ChessAI {

    protected static final int MATE = 100000;

    protected final AIConfig config;
    protected final SearchStats lastStats = new SearchStats();
    protected int rootScore; // το συμπληρώνει η searchRoot

    private final PolyglotOpeningBook openingBook = PolyglotOpeningBook.getInstance();
    private long searchDeadline;
    private boolean timeUp;

    AbstractSearchAI(AIConfig config) {
        this.config = config;
    }

    /** Καλύτερη κίνηση σε συγκεκριμένο βάθος, ή null αν έληξε ο χρόνος. */
    protected abstract Move searchRoot(Board board, GameState state, PieceColor color,
                                       int depth, List<Move> rootMoves);

    @Override
    public SearchStats getLastStats() { return lastStats; }

    @Override
    public Move chooseMove(Board board, PieceColor color, int moveCount) {
        Move bookMove = config.useBook ? openingBook.getBookMove(board, color, moveCount) : null;
        if (bookMove != null) {
            lastStats.elapsedMillis = 0;
            lastStats.nodesVisited = 0;
            lastStats.memoryUsedBytes = 0;
            return bookMove;
        }

        long memBefore = usedMemory();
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
            Move candidate = searchRoot(board, state, color, depth, rootMoves);
            if (isTimeUp()) break; // το ημιτελές βάθος απορρίπτεται
            if (candidate != null) {
                bestMove = candidate;
                lastStats.score = rootScore;
                lastStats.depthReached = depth;
            }
        }

        lastStats.elapsedMillis = System.currentTimeMillis() - startTime;
        lastStats.memoryUsedBytes = Math.max(0, usedMemory() - memBefore);
        return bestMove;
    }

    protected boolean isTimeUp() {
        if (!timeUp && System.currentTimeMillis() > searchDeadline) timeUp = true;
        return timeUp;
    }

    /** Φθηνή σημαία, χωρίς κλήση του ρολογιού. */
    protected boolean timedOut() { return timeUp; }

    private static long usedMemory() {
        return Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
    }
}
