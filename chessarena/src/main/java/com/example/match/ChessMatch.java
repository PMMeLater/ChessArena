package com.example.match;

import com.example.ai.ChessAI;
import com.example.ai.MinimaxAI;
import com.example.ai.RandomAI;
import com.example.ai.AIConfig;
import com.example.core.Board;
import com.example.core.GameState;
import com.example.core.Move;
import com.example.core.PieceColor;
import com.example.ai.AlphaBetaAI;

public class ChessMatch {
    
    private final MatchConfig config;
    private final Board board;
    private final GameState state;
    
    private final ChessAI whiteAI;
    private final ChessAI blackAI;

    // ΝΕΟ: Στατιστικά για όλο το παιχνίδι
    private long whiteTotalNodes, blackTotalNodes;
    private long whiteTotalTime, blackTotalTime;
    private long whiteTotalMemory, blackTotalMemory;
    private int moveCount;

    public ChessMatch(MatchConfig config) {
        this.config = config;
        this.board = new Board();
        this.board.setupStandardPosition();
        this.state = new GameState(board);

        this.whiteAI = createAI(config.whiteAI);
        this.blackAI = createAI(config.blackAI);
        
        this.moveCount = 0;
    }

            private ChessAI createAI(AIConfig cfg) {
        if (cfg.algorithm == AIConfig.Algorithm.MINIMAX) {
            return new MinimaxAI(cfg);
        } else if (cfg.algorithm == AIConfig.Algorithm.ALPHA_BETA) {
            return new AlphaBetaAI(cfg); // Το νέο, γρήγορο Negamax
        }
        return new RandomAI(cfg);
        }

    /**
     * Εκτελεί ΑΚΡΙΒΩΣ ΜΙΑ κίνηση με βάση το ποιανού είναι η σειρά.
     * Επιστρέφει την κίνηση που έγινε (ή null αν το παιχνίδι τελείωσε).
     */
    public Move playOneMove() {
        if (state.isGameOver() || moveCount >= config.maxMovesBeforeDraw) {
            return null;
        }

        PieceColor turn = state.getCurrentTurn();
        ChessAI activeAI = (turn == PieceColor.WHITE) ? whiteAI : blackAI;

        // Ο AI σκέφτεται
        Move move = activeAI.chooseMove(board, turn);

        if (move == null) return null;

        // Καταγραφή στατιστικών
        if (turn == PieceColor.WHITE) {
            whiteTotalNodes += activeAI.getLastStats().nodesVisited;
            whiteTotalTime += activeAI.getLastStats().elapsedMillis;
            whiteTotalMemory += activeAI.getLastStats().memoryUsedBytes;
        } else {
            blackTotalNodes += activeAI.getLastStats().nodesVisited;
            blackTotalTime += activeAI.getLastStats().elapsedMillis;
            blackTotalMemory += activeAI.getLastStats().memoryUsedBytes;
        }

        // Εκτέλεση
        Board.UndoState undo = board.makeMove(move);
        state.switchTurn();
        moveCount++;

        if (config.verbose) {
            System.out.println(turn + ": " + move.from.x + "," + move.from.y + " -> " + 
                               move.to.x + "," + move.to.y + 
                               " [" + activeAI.getLastStats().elapsedMillis + "ms, " + 
                               activeAI.getLastStats().nodesVisited + " nodes, " +
                               (activeAI.getLastStats().memoryUsedBytes / 1024) + " KB]");
        }

        return move;
    }

    /**
     * Τρέχει όλο το παιχνίδι αυτόματα (για headless πειράματα).
     */
    public MatchResult playFullGame() {
        while (!state.isGameOver() && moveCount < config.maxMovesBeforeDraw) {
            playOneMove();
        }
        return getResult();
    }

    public MatchResult getResult() {
        PieceColor winner = null;
        String reason = "";

        if (state.isCheckmate()) {
            winner = state.getWinner();
            reason = "CHECKMATE";
        } else if (state.isStalemate()) {
            reason = "STALEMATE";
        } else if (moveCount >= config.maxMovesBeforeDraw) {
            reason = "MAX_MOVES";
        }

        return new MatchResult(winner, reason, moveCount, 
                               whiteTotalNodes, blackTotalNodes, 
                               whiteTotalTime, blackTotalTime);
    }
    
    // Getters για το UI
    public Board getBoard() { return board; }
    public GameState getState() { return state; }
    public boolean isGameOver() { return state.isGameOver() || moveCount >= config.maxMovesBeforeDraw; }
    public int getMoveCount() { return moveCount; }
}