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
        int numGames = 10; // Πόσες παρτίδες ανά ζεύγος
        long thinkTimeMs = 2000L; // Χρόνος σκέψης (2s για να τρέξει γρήγορα)

        // Οι αλγόριθμοι που θα συγκρίνουμε
        List<AIConfig> configs = new ArrayList<>();
        configs.add(new AIConfig(AIConfig.Algorithm.MINIMAX, 1, thinkTimeMs));
        configs.add(new AIConfig(AIConfig.Algorithm.ALPHA_BETA, 1, thinkTimeMs));

        String csvFile = "experiment_results.csv";
        PrintWriter writer = new PrintWriter(new FileWriter(csvFile));
        writer.println("GameId,WhiteAlgo,WhiteDepth,BlackAlgo,BlackDepth,Winner,Reason,Moves,WhiteNodes,BlackNodes,WhiteTimeMs,BlackTimeMs");

        int gameId = 0;
        for (int i = 0; i < configs.size(); i++) {
            for (int j = 0; j < configs.size(); j++) {
                if (i == j) continue; // Ίδιος αλγόριθμος vs εαυτός του (προαιρετικό)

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
                            result.blackTotalTimeMillis);

                    System.out.println("Game " + gameId + ": " + result.toString());
                }
            }
        }

        writer.close();
        System.out.println("\n=== Experiment finished! Results saved to " + csvFile + " ===");
    }
}