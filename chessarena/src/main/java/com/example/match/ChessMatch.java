package com.example.match;

import com.example.ai.*;
import com.example.core.*;
import java.util.ArrayList;
import java.util.List;

public class ChessMatch {
    
    private final MatchConfig config;
    private final Board board;
    private final GameState state;
    private final MatchHistory history; 
    
    private final ChessAI whiteAI;
    private final ChessAI blackAI;

    private long whiteTotalNodes, blackTotalNodes;
    private long whiteTotalTime, blackTotalTime;
    private long whiteTotalMemory, blackTotalMemory;
    private int moveCount;
    private long whiteDepthSum, blackDepthSum;
    private int whiteSearches, blackSearches; // χωρίς τις κινήσεις του book
    
    private int currentViewIndex; 
    private final List<String> positionHistory = new ArrayList<>();
    private boolean isDrawByRepetition = false;

    public ChessMatch(MatchConfig config) {
        this.config = config;
        this.board = new Board();
        this.board.setupStandardPosition();
        this.state = new GameState(board);
        this.history = new MatchHistory(); 

        this.whiteAI = createAI(config.whiteAI);
        this.blackAI = createAI(config.blackAI);
        
        if (whiteAI instanceof AlphaBetaAI) ((AlphaBetaAI) whiteAI).resetBook();
        if (blackAI instanceof AlphaBetaAI) ((AlphaBetaAI) blackAI).resetBook();
        if (whiteAI instanceof MinimaxAI) ((MinimaxAI) whiteAI).resetBook();
        if (blackAI instanceof MinimaxAI) ((MinimaxAI) blackAI).resetBook();
        
        this.moveCount = 0;
        this.currentViewIndex = 0;
        
        positionHistory.add(getBoardHash());
    }

    private String getBoardHash() {
        StringBuilder sb = new StringBuilder();
        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 8; y++) {
                Cell cell = board.get(x, y);
                if (cell == null) sb.append("00");
                else sb.append(cell.piece.ordinal()).append(cell.color.ordinal());
            }
        }
        sb.append(state.getCurrentTurn().ordinal());
        return sb.toString();
    }

        private ChessAI createAI(AIConfig cfg) {
        if (cfg.algorithm == AIConfig.Algorithm.MINIMAX) return new MinimaxAI(cfg);
        return new AlphaBetaAI(cfg); // default: Alpha-Beta
    }

    // ΝΕΑ ΜΕΘΟΔΟΣ: Εκτελεί μια κίνηση που έκανε ο χρήστης με το ποντίκι
    public boolean playHumanMove(Move move) {
        if (isGameOver()) return false;

        // Διαγραφή μελλοντικών κινήσεων αν παίξαμε από παλιό σημείο (Branching)
        while (history.getAll().size() > currentViewIndex) {
            history.removeLast();
        }
        while (positionHistory.size() > currentViewIndex + 1) {
            positionHistory.remove(positionHistory.size() - 1);
        }

        Board.UndoState undo = board.makeMove(move);
        if (undo == null) return false; // Η κίνηση ήταν άκυρη

        state.switchTurn();
        moveCount++;
        currentViewIndex++;
        
        String notation = (char)('a' + move.from.x) + "" + (move.from.y + 1) + "-" + 
                          (char)('a' + move.to.x) + "" + (move.to.y + 1);
                          
        // Οι χρόνοι για τον άνθρωπο είναι 0
        history.add(new MatchHistory.HistoryEntry(move, undo, notation, 0, 0));

        String currentHash = getBoardHash();
        positionHistory.add(currentHash);
        
        int count = 0;
        for (String hash : positionHistory) {
            if (hash.equals(currentHash)) count++;
        }
        if (count >= 3) {
            isDrawByRepetition = true;
        }

        return true;
    }

    /** REDO: ξαναπαίζει την αποθηκευμένη κίνηση του ιστορικού. */
    public Move redoMove() {
        if (currentViewIndex >= history.getAll().size()) return null;
        MatchHistory.HistoryEntry entry = history.getAll().get(currentViewIndex);
        board.makeMove(entry.move);
        state.switchTurn();
        currentViewIndex++;
        moveCount++;
        String hash = getBoardHash();
        positionHistory.add(hash);
        isDrawByRepetition = java.util.Collections.frequency(positionHistory, hash) >= 3;
        return entry.move;
    }

    /** AI MOVE: υπολογίζει νέα κίνηση και σβήνει ό,τι ακολουθούσε. */
    public Move playOneMove() {
        if (isGameOver() || moveCount >= config.maxMovesBeforeDraw) return null;

        PieceColor turn = state.getCurrentTurn();
        ChessAI activeAI = (turn == PieceColor.WHITE) ? whiteAI : blackAI;

        Move move = activeAI.chooseMove(board, turn, moveCount);
        if (move == null) return null;

        // ΕΛΕΓΧΟΣ ΑΣΦΑΛΕΙΑΣ
        Cell movingCell = board.get(move.from);
        if (movingCell == null || movingCell.color != turn) {
            return null;
        }

        SearchStats stats = activeAI.getLastStats();
        if (stats.nodesVisited > 0) {
            if (turn == PieceColor.WHITE) { whiteDepthSum += stats.depthReached; whiteSearches++; }
            else { blackDepthSum += stats.depthReached; blackSearches++; }
        }

        long timeTaken = activeAI.getLastStats().elapsedMillis;
        long memoryUsed = activeAI.getLastStats().memoryUsedBytes;
        if (turn == PieceColor.WHITE) {
            whiteTotalNodes += activeAI.getLastStats().nodesVisited;
            whiteTotalTime += timeTaken;
            whiteTotalMemory += memoryUsed;
        } else {
            blackTotalNodes += activeAI.getLastStats().nodesVisited;
            blackTotalTime += timeTaken;
            blackTotalMemory += memoryUsed;
        }

        while (history.getAll().size() > currentViewIndex) {
            history.removeLast();
        }
        while (positionHistory.size() > currentViewIndex + 1) {
            positionHistory.remove(positionHistory.size() - 1);
        }

        Board.UndoState undo = board.makeMove(move);
        if (undo == null) return null; // ΔΕΝ αλλάζουμε σειρά αν η κίνηση απέτυχε!
        
        state.switchTurn();
        moveCount++;
        currentViewIndex++;
        
        String notation = (char)('a' + move.from.x) + "" + (move.from.y + 1) + "-" + 
                          (char)('a' + move.to.x) + "" + (move.to.y + 1);
                          
        history.add(new MatchHistory.HistoryEntry(move, undo, notation, timeTaken, memoryUsed));

        String currentHash = getBoardHash();
        positionHistory.add(currentHash);
        
        int count = 0;
        for (String hash : positionHistory) {
            if (hash.equals(currentHash)) count++;
        }
        if (count >= 3) {
            isDrawByRepetition = true;
        }

        return move;
    }

    public void undoLastMove() {
        if (currentViewIndex == 0) return;

        MatchHistory.HistoryEntry last = history.getAll().get(currentViewIndex - 1);
        board.undoMove(last.move, last.undoState);
        state.switchTurn();
        currentViewIndex--;
        moveCount--;
        
        if (positionHistory.size() > currentViewIndex + 1) {
            positionHistory.remove(positionHistory.size() - 1);
        }
        isDrawByRepetition = false;
    }

    public MatchHistory getHistory() { return history; }
    public Board getBoard() { return board; }
    public GameState getState() { return state; }
    public boolean isGameOver() { return state.isGameOver() || isDrawByRepetition; }
    public int getMoveCount() { return moveCount; }
    public int getCurrentViewIndex() { return currentViewIndex; }

    public MatchResult getResult() {
        PieceColor winner = null;
        String reason = "";
        
        if (state.isCheckmate()) { 
            winner = state.getWinner(); 
            reason = "CHECKMATE"; 
        } else if (isDrawByRepetition) { 
            reason = "DRAW BY REPETITION (3-fold)"; 
        } else if (state.isStalemate()) { 
            reason = "STALEMATE"; 
        } else if (moveCount >= config.maxMovesBeforeDraw) { 
            reason = "MAX_MOVES"; 
        }
        
        MatchResult result = new MatchResult(winner, reason, moveCount, whiteTotalNodes, blackTotalNodes, whiteTotalTime, blackTotalTime);
        result.whiteAvgDepth = whiteSearches == 0 ? 0 : (double) whiteDepthSum / whiteSearches;
        result.blackAvgDepth = blackSearches == 0 ? 0 : (double) blackDepthSum / blackSearches;
        return result;
    }


    public MatchResult playFullGame() {
        while (!isGameOver()) {
            Move move = playOneMove();
            if (move == null) break; // Για ασφάλεια
        }
        return getResult();
    }



}