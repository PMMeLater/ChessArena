package com.example.ai;

public class AIConfig {
    public enum Algorithm {
        MINIMAX,
        ALPHA_BETA, 
        HILL_CLIMBING,
        RANDOM
    }

    public final Algorithm algorithm;
    public final int maxDepth;
    public final long thinkTimeMillis;

    public AIConfig(Algorithm algorithm, int maxDepth, long thinkTimeMillis) {
        this.algorithm = algorithm;
        this.maxDepth = maxDepth;
        this.thinkTimeMillis = thinkTimeMillis;
    }
}