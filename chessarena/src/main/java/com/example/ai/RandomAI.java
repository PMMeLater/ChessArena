package com.example.ai;

import com.example.core.Board;
import com.example.core.GameState;
import com.example.core.Move;
import com.example.core.PieceColor;

import java.util.List;
import java.util.Random;

public class RandomAI implements ChessAI {
    private final AIConfig config;
    private final Random random;
    private final SearchStats lastStats;

    public RandomAI(AIConfig config) {
        this.config = config;
        this.random = new Random();
        this.lastStats = new SearchStats();
    }

    @Override
    public Move chooseMove(Board board, PieceColor color, int moveCount) {
        long start = System.currentTimeMillis();
        lastStats.nodesVisited = 0;

        GameState state = new GameState(board);
        state.setCurrentTurn(color);
        List<Move> moves = state.getAllLegalMoves(color);

        if (moves.isEmpty()) return null;

        Move m = moves.get(random.nextInt(moves.size()));
        lastStats.elapsedMillis = System.currentTimeMillis() - start;
        lastStats.depthReached = 1;
        lastStats.memoryUsedBytes = 0; // Καθαρίζουμε τη μνήμη για συνέπεια
        return m;
    }

    @Override
    public String getName() {
        return "Random";
    }

    @Override
    public SearchStats getLastStats() {
        return lastStats;
    }
}