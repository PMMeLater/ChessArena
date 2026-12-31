package com.example;

import com.example.ai.AIConfig;
import com.example.match.ChessMatch;
import com.example.match.MatchConfig;
import com.example.match.MatchResult;
import com.example.core.PieceColor;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

public class ExperimentRunner {

    public static void main(String[] args) throws Exception {
        System.out.println("=== ChessArena - Experiment Runner ===");

        // Ρυθμίσεις πειράματος
        int numGames = args.length > 0 ? Integer.parseInt(args[0]) : 10; // Πόσες παρτίδες ανά ζεύγος
        long thinkTimeMs = 2000L; // Χρόνος σκέψης (2s για να τρέξει γρήγορα)

        String csvFile = "experiment_" + System.currentTimeMillis() + ".csv"; // δεν αντικαθιστά παλιά
        PrintWriter writer = new PrintWriter(new FileWriter(csvFile));
        writer.println("GameId,WhiteAlgo,WhiteDepth,BlackAlgo,BlackDepth,Winner,Reason,Moves,WhiteNodes,BlackNodes,WhiteTimeMs,BlackTimeMs,WhiteAvgDepth,BlackAvgDepth");

        int gameId = 0;
        for (int depth = 1; depth <= 4; depth++) {
        List<AIConfig> configs = new ArrayList<>();
        configs.add(new AIConfig(AIConfig.Algorithm.MINIMAX, depth, thinkTimeMs));
        configs.add(new AIConfig(AIConfig.Algorithm.ALPHA_BETA, depth, thinkTimeMs));
        for (int i = 0; i < configs.size(); i++) {
            for (int j = 0; j < configs.size(); j++) {
                AIConfig whiteCfg = configs.get(i);
                AIConfig blackCfg = configs.get(j);

                System.out.println("\n--- Matchup: White=" + whiteCfg.algorithm + " (depth " + whiteCfg.maxDepth + ") vs Black=" + blackCfg.algorithm + " (depth " + blackCfg.maxDepth + ") ---");

                for (int g = 0; g < numGames; g++) {
                    gameId++;
                    MatchConfig matchConfig = new MatchConfig(whiteCfg, blackCfg, 200, false);
                    ChessMatch match = new ChessMatch(matchConfig);
                    MatchResult result = match.playFullGame();

                    writer.println(gameId + "," +
                            whiteCfg.algorithm + "," + whiteCfg.maxDepth + "," +
                            blackCfg.algorithm + "," + blackCfg.maxDepth + "," +
                            (result.winner == null ? "DRAW" : result.winner) + "," +
                            result.reason + "," +
                            result.moveCount + "," +
                            result.whiteTotalNodes + "," +
                            result.blackTotalNodes + "," +
                            result.whiteTotalTimeMillis + "," +
                            result.blackTotalTimeMillis + "," +
                            String.format(java.util.Locale.US, "%.2f,%.2f", result.whiteAvgDepth, result.blackAvgDepth));
                    writer.flush(); // ό,τι ολοκληρώθηκε μένει, ακόμα κι αν το διακόψεις

                    System.out.println("Game " + gameId + ": " + result.toString());
                }
            }
        }

        } // depth

        writer.close();
        System.out.println("\n=== Experiment finished! Results saved to " + csvFile + " ===");
    }
}