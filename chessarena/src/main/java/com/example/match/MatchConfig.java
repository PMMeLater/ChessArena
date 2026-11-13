package com.example.match;

import com.example.ai.AIConfig;

public class MatchConfig {
    public final AIConfig whiteAI;
    public final AIConfig blackAI;
    public final int maxMovesBeforeDraw;
    public final boolean verbose;

    public MatchConfig(AIConfig whiteAI, AIConfig blackAI, int maxMovesBeforeDraw, boolean verbose) {
        this.whiteAI = whiteAI;
        this.blackAI = blackAI;
        this.maxMovesBeforeDraw = maxMovesBeforeDraw;
        this.verbose = verbose;
    }
}