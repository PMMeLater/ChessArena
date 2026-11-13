package com.example;

import com.example.ai.AIConfig;
import com.example.match.ChessMatch;
import com.example.match.MatchConfig;

public class ConsoleRunner {
    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== ChessArena - Step-by-Step Test ===");

        AIConfig whiteConfig = new AIConfig(AIConfig.Algorithm.MINIMAX, 2, 3000L);
        AIConfig blackConfig = new AIConfig(AIConfig.Algorithm.MINIMAX, 2, 3000L);

        MatchConfig matchConfig = new MatchConfig(whiteConfig, blackConfig, 200, true);
        ChessMatch match = new ChessMatch(matchConfig);

        System.out.println("Πάτα 'Enter' για να γίνει η επόμενη κίνηση (ή γράψε 'q' για έξοδο)...");

        // Προσομοίωση "κουμπιού" στο τερματικό
        java.util.Scanner scanner = new java.util.Scanner(System.in);
        
        while (!match.isGameOver()) {
            String input = scanner.nextLine();
            if (input.equalsIgnoreCase("q")) break;
            
            // Το "κλικ" του χρήστη
            match.playOneMove();
        }

        System.out.println("\n--- ΤΕΛΟΣ ---");
        System.out.println(match.getResult().toString());
        scanner.close();
    }
}