package com.example.match;

import com.example.core.PieceColor;

public class MatchResult {
    public final PieceColor winner; // null για ισοπαλία
    public final String reason;     // "CHECKMATE", "STALEMATE", "MAX_MOVES"
    public final int moveCount;
    public final long whiteTotalNodes;
    public final long blackTotalNodes;
    public final long whiteTotalTimeMillis;
    public final long blackTotalTimeMillis;
    public double whiteAvgDepth, blackAvgDepth;

    public MatchResult(PieceColor winner, String reason, int moveCount,
                       long whiteNodes, long blackNodes,
                       long whiteTime, long blackTime) {
        this.winner = winner;
        this.reason = reason;
        this.moveCount = moveCount;
        this.whiteTotalNodes = whiteNodes;
        this.blackTotalNodes = blackNodes;
        this.whiteTotalTimeMillis = whiteTime;
        this.blackTotalTimeMillis = blackTime;
    }

    public String toString() {
        String w = (winner == null) ? "DRAW" : winner.toString();
        return "Result: " + w + " by " + reason + " in " + moveCount + " moves. " +
               "[W nodes: " + whiteTotalNodes + ", B nodes: " + blackTotalNodes + "]";
    }
}