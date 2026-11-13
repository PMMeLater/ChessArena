package com.example.ai;

public class SearchStats {
    public long nodesVisited;
    public int depthReached;
    public long elapsedMillis;
    public long memoryUsedBytes; // ΝΕΟ: Καταγραφή μνήμης

    public SearchStats() {
        this.nodesVisited = 0;
        this.depthReached = 0;
        this.elapsedMillis = 0;
        this.memoryUsedBytes = 0;
    }
}