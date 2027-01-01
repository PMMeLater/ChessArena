package com.example.match;

import com.example.ai.SearchStats;
import com.example.core.PieceColor;

/** Συγκεντρώνει κόμβους, χρόνο και βάθος για κάθε χρώμα. */
class MatchStatistics {
    private final long[] nodes = new long[2];
    private final long[] time = new long[2];
    private final long[] depthSum = new long[2];
    private final int[] searches = new int[2]; // χωρίς τις κινήσεις του book

    void record(PieceColor color, SearchStats stats) {
        int i = color.ordinal();
        nodes[i] += stats.nodesVisited;
        time[i] += stats.elapsedMillis;
        if (stats.nodesVisited > 0) {
            depthSum[i] += stats.depthReached;
            searches[i]++;
        }
    }

    MatchResult toResult(PieceColor winner, String reason, int moveCount) {
        int w = PieceColor.WHITE.ordinal(), b = PieceColor.BLACK.ordinal();
        MatchResult result = new MatchResult(winner, reason, moveCount, nodes[w], nodes[b], time[w], time[b]);
        result.whiteAvgDepth = averageDepth(w);
        result.blackAvgDepth = averageDepth(b);
        return result;
    }

    private double averageDepth(int i) {
        return searches[i] == 0 ? 0 : (double) depthSum[i] / searches[i];
    }
}
