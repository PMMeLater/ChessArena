package com.example;

import com.example.ai.*;
import com.example.core.*;
import java.io.PrintWriter;

/** Ίδιες θέσεις, ίδιο βάθος, χωρίς book και χρονικό όριο. */
public class BenchmarkRunner {

    private static final String[][] POSITIONS = {
        {"opening", "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w"},
        {"opening", "r1bqkbnr/pppp1ppp/2n5/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R w"},
        {"opening", "r1bqk1nr/pppp1ppp/2n5/2b1p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w"},
        {"opening", "rnbqkbnr/pp1ppppp/8/2p5/4P3/8/PPPP1PPP/RNBQKBNR w"},
        {"middle",  "r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w"},
        {"middle",  "r4rk1/1pp1qppp/p1np1n2/2b1p1B1/2B1P1b1/P1NP1N2/1PP1QPPP/R4RK1 w"},
        {"middle",  "r1bq1rk1/pp2bppp/2n2n2/3p4/3P4/2NB1N2/PP3PPP/R1BQ1RK1 w"},
        {"tactics", "6k1/5ppp/8/8/8/8/5PPP/R5K1 w"},
        {"tactics", "r1bqkbnr/pppp1ppp/2n5/4p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR w"},
        {"endgame", "8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w"},
        {"endgame", "8/8/8/4k3/8/8/4P3/4K3 w"},
        {"endgame", "8/5pk1/6p1/8/8/6P1/5PK1/3R4 w"},
    };

    public static void main(String[] args) throws Exception {
        int maxDepth = args.length > 0 ? Integer.parseInt(args[0]) : 4;

        // Ζέσταμα JVM, ώστε οι πρώτοι χρόνοι να μην είναι παραφουσκωμένοι
        for (int i = 0; i < 3; i++)
            for (int v = 0; v < 3; v++) run(POSITIONS[0][1], v, 3);

        String[] names = {"MINIMAX", "ALPHA_BETA", "ALPHA_BETA_ORDERED"};
        int mismatches = 0;
        try (PrintWriter out = new PrintWriter("benchmark_results.csv", "UTF-8")) {
            out.println("Position,Phase,Algorithm,Depth,Score,Move,Nodes,TimeMs");
            for (int p = 0; p < POSITIONS.length; p++) {
                for (int depth = 1; depth <= maxDepth; depth++) {
                    int reference = 0;
                    for (int v = 0; v < 3; v++) {
                        Result r = run(POSITIONS[p][1], v, depth);
                        if (v == 0) reference = r.stats.score;
                        else if (r.stats.score != reference) mismatches++;
                        out.println((p + 1) + "," + POSITIONS[p][0] + "," + names[v] + "," + depth + ","
                                + r.stats.score + "," + r.move + "," + r.stats.nodesVisited + ","
                                + r.stats.elapsedMillis);
                        out.flush();
                    }
                    System.out.println("Θέση " + (p + 1) + ", βάθος " + depth + " ok");
                }
            }
        }
        System.out.println("Διαφορές σκορ: " + mismatches + " (πρέπει να είναι 0)");
    }

    private record Result(SearchStats stats, String move) {}

    private static Result run(String fen, int variant, int depth) {
        Board board = new Board();
        PieceColor turn = FenLoader.load(board, fen);
        AIConfig cfg = new AIConfig(variant == 0 ? AIConfig.Algorithm.MINIMAX : AIConfig.Algorithm.ALPHA_BETA,
                depth, 0, variant == 2, false);
        ChessAI ai = variant == 0 ? new MinimaxAI(cfg) : new AlphaBetaAI(cfg);
        Move m = ai.chooseMove(board, turn, 0);
        String move = m == null ? "-" : name(m.from) + name(m.to);
        return new Result(ai.getLastStats(), move);
    }

    private static String name(Square s) {
        return "" + (char) ('a' + s.x) + (s.y + 1);
    }
}
