package com.example.match;

import com.example.ai.*;
import com.example.core.*;

/** Η ροή της παρτίδας: σειρά, κινήσεις, undo/redo. */
public class ChessMatch {

    private final MatchConfig config;
    private final Board board = new Board();
    private final GameState state;
    private final MatchHistory history = new MatchHistory();
    private final PositionTracker positions = new PositionTracker();
    private final MatchStatistics statistics = new MatchStatistics();
    private final ChessAI whiteAI;
    private final ChessAI blackAI;
    private int moveCount; // πόσες κινήσεις του ιστορικού είναι παιγμένες

    public ChessMatch(MatchConfig config) {
        this.config = config;
        board.setupStandardPosition();
        this.state = new GameState(board);
        this.whiteAI = createAI(config.whiteAI);
        this.blackAI = createAI(config.blackAI);
        positions.add(board, state.getCurrentTurn());
    }

    private static ChessAI createAI(AIConfig cfg) {
        return cfg.algorithm == AIConfig.Algorithm.MINIMAX ? new MinimaxAI(cfg) : new AlphaBetaAI(cfg);
    }

    /** Κίνηση του χρήστη. */
    public boolean playHumanMove(Move move) {
        return !isGameOver() && apply(move, 0, 0);
    }

    /** AI MOVE: νέος υπολογισμός, σβήνει ό,τι ακολουθούσε. */
    public Move playOneMove() {
        if (isGameOver() || moveCount >= config.maxMovesBeforeDraw) return null;

        PieceColor turn = state.getCurrentTurn();
        ChessAI ai = (turn == PieceColor.WHITE) ? whiteAI : blackAI;
        Move move = ai.chooseMove(board, turn, moveCount);
        if (move == null) return null;

        Cell moving = board.get(move.from);
        if (moving == null || moving.color != turn) return null;

        SearchStats stats = ai.getLastStats();
        statistics.record(turn, stats);
        return apply(move, stats.elapsedMillis, stats.memoryUsedBytes) ? move : null;
    }

    private boolean apply(Move move, long timeMs, long memoryBytes) {
        history.truncate(moveCount);
        positions.truncate(moveCount);

        Board.UndoState undo = board.makeMove(move);
        if (undo == null) return false;

        history.add(new MatchHistory.HistoryEntry(move, undo, notation(move), timeMs, memoryBytes));
        advance();
        return true;
    }

    /** REDO: ξαναπαίζει την αποθηκευμένη κίνηση. */
    public Move redoMove() {
        if (moveCount >= history.size()) return null;
        Move move = history.get(moveCount).move;
        board.makeMove(move);
        advance();
        return move;
    }

    public void undoLastMove() {
        if (moveCount == 0) return;
        MatchHistory.HistoryEntry last = history.get(moveCount - 1);
        board.undoMove(last.move, last.undoState);
        state.switchTurn();
        moveCount--;
        positions.truncate(moveCount);
    }

    private void advance() {
        state.switchTurn();
        moveCount++;
        positions.add(board, state.getCurrentTurn());
    }

    private static String notation(Move m) {
        return "" + (char) ('a' + m.from.x) + (m.from.y + 1) + "-" + (char) ('a' + m.to.x) + (m.to.y + 1);
    }

    public MatchResult playFullGame() {
        while (!isGameOver()) {
            if (playOneMove() == null) break;
        }
        return getResult();
    }

    public MatchResult getResult() {
        PieceColor winner = null;
        String reason = "";
        if (state.isCheckmate()) {
            winner = state.getWinner();
            reason = "CHECKMATE";
        } else if (positions.isThreefold()) {
            reason = "DRAW BY REPETITION (3-fold)";
        } else if (state.isStalemate()) {
            reason = "STALEMATE";
        } else if (moveCount >= config.maxMovesBeforeDraw) {
            reason = "MAX_MOVES";
        }
        return statistics.toResult(winner, reason, moveCount);
    }

    public MatchHistory getHistory() { return history; }
    public Board getBoard() { return board; }
    public GameState getState() { return state; }
    public boolean isGameOver() { return state.isGameOver() || positions.isThreefold(); }
    public int getMoveCount() { return moveCount; }
    public int getCurrentViewIndex() { return moveCount; }
}
