package com.example.ai;

public class AIConfig {
    public enum Algorithm { MINIMAX, ALPHA_BETA }

    public final Algorithm algorithm;
    public final int maxDepth;
    public final long thinkTimeMillis;   // <= 0 σημαίνει χωρίς χρονικό όριο
    public final boolean moveOrdering;   // μόνο για Alpha-Beta (MVV-LVA)
    public final boolean useBook;

    public AIConfig(Algorithm algorithm, int maxDepth, long thinkTimeMillis) {
        this(algorithm, maxDepth, thinkTimeMillis, false, true);
    }

    public AIConfig(Algorithm algorithm, int maxDepth, long thinkTimeMillis,
                    boolean moveOrdering, boolean useBook) {
        this.algorithm = algorithm;
        this.maxDepth = maxDepth;
        this.thinkTimeMillis = thinkTimeMillis;
        this.moveOrdering = moveOrdering;
        this.useBook = useBook;
    }
}
