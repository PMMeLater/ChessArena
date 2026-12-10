package com.example.core;

public class Evaluator {

    public static final int PAWN_VALUE   = 100;
    public static final int KNIGHT_VALUE = 320;
    public static final int BISHOP_VALUE = 330;
    public static final int ROOK_VALUE   = 500;
    public static final int QUEEN_VALUE  = 900;
    public static final int KING_VALUE   = 20000;

    // Πίνακες θέσης για τα πιόνια (όσο πιο μπροστά, τόσο το καλύτερο)
    private static final int[][] PAWN_TABLE = {
        { 0,  0,  0,  0,  0,  0,  0,  0},
        {50, 50, 50, 50, 50, 50, 50, 50},
        {10, 10, 20, 30, 30, 20, 10, 10},
        { 5,  5, 10, 25, 25, 10,  5,  5},
        { 0,  0,  0, 20, 20,  0,  0,  0},
        { 5, -5,-10,  0,  0,-10, -5,  5},
        { 5, 10, 10,-20,-20, 10, 10,  5},
        { 0,  0,  0,  0,  0,  0,  0,  0}
    };

        public static int evaluate(Board board) {
        int score = 0;

        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 8; y++) {
                Cell cell = board.get(x, y);
                if (cell == null) continue;

                Square sq = new Square(x, y);
                int pieceScore = pieceValue(cell.piece);
                
                if (cell.piece == Piece.PAWN) {
                    int py = cell.color == PieceColor.WHITE ? y : 7 - y;
                    pieceScore += PAWN_TABLE[py][x];
                    // Δίνουμε επιπλέον μπόνους σε ΟΛΑ τα πιόνια που προχωράνε, όχι μόνο στο κέντρο
                    pieceScore += py * 10; 
                }

                if (cell.piece == Piece.KNIGHT || cell.piece == Piece.BISHOP) {
                    boolean isStart = board.isStartingPosition(sq, cell.piece, cell.color);
                    if (!isStart) {
                        pieceScore += 50; 
                        int centerDist = Math.abs(x - 3) + Math.abs(y - 3);
                        pieceScore += (7 - centerDist) * 5; 
                    } else {
                        pieceScore -= 30; 
                    }
                }

                if (cell.piece == Piece.ROOK) {
                    int homeRank = cell.color == PieceColor.WHITE ? 0 : 7;
                    if (y != homeRank) {
                        pieceScore -= 20; 
                    }
                }

                if (cell.color == PieceColor.WHITE) score += pieceScore;
                else score -= pieceScore;
            }
        }

        // 1. Μπόνους για Σαχ (Μειωμένο)
        GameState tempState = new GameState(board);
        if (tempState.isInCheck(PieceColor.BLACK)) score += 10;
        if (tempState.isInCheck(PieceColor.WHITE)) score -= 10;

        // 2. ΤΕΡΑΣΤΙΟ ENDGAME BONUS (Κυνήγι Βασιλιά)
        Square whiteKing = board.findKing(PieceColor.WHITE);
        Square blackKing = board.findKing(PieceColor.BLACK);

        if (whiteKing != null && blackKing != null) {
            int distance = Math.abs(whiteKing.x - blackKing.x) + Math.abs(whiteKing.y - blackKing.y);
            
            // Αν το σκορ είναι πάνω από +300 (έχουμε πλεονέκτημα), κυνήγα τον βασιλιά!
            if (score > 300) {
                score += (14 - distance) * 50; // ΤΕΡΑΣΤΙΟ ΜΠΟΝΟΥΣ
                
                // Η βασίλισσα πρέπει να πάει κοντά
                Square wq = findPiece(board, Piece.QUEEN, PieceColor.WHITE);
                if (wq != null) {
                    int qDist = Math.abs(wq.x - blackKing.x) + Math.abs(wq.y - blackKing.y);
                    score += (14 - qDist) * 20;
                }
            } else if (score < -300) {
                score -= (14 - distance) * 50;
                
                Square bq = findPiece(board, Piece.QUEEN, PieceColor.BLACK);
                if (bq != null) {
                    int qDist = Math.abs(bq.x - whiteKing.x) + Math.abs(bq.y - whiteKing.y);
                    score -= (14 - qDist) * 20;
                }
            }
        }

                        // 3. Σπρώξε τον Βασιλιά στην άκρη (Endgame Technique)
        if (whiteKing != null && blackKing != null) {
            // Αν ο Λευκός έχει τεράστιο πλεονέκτημα
            if (score > 500) {
                // Πόσο κοντά είναι ο Μαύρος βασιλιάς στην άκρη;
                int blackKingEdgeDist = Math.min(Math.min(blackKing.x, 7 - blackKing.x), Math.min(blackKing.y, 7 - blackKing.y));
                score += (3 - blackKingEdgeDist) * 100; // Όσο πιο κοντά στην άκρη, τόσο μεγαλύτερο το μπόνους
            } 
            // Αν ο Μαύρος έχει τεράστιο πλεονέκτημα
            else if (score < -500) {
                int whiteKingEdgeDist = Math.min(Math.min(whiteKing.x, 7 - whiteKing.x), Math.min(whiteKing.y, 7 - whiteKing.y));
                score -= (3 - whiteKingEdgeDist) * 100;
            }
        }



                // 4. ΜΠΟΝΟΥΣ ΓΙΑ ΠΡΟΩΘΗΣΗ ΠΙΟΝΙΟΥ (Promotion)
        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 8; y++) {
                Cell cell = board.get(x, y);
                if (cell != null && cell.piece == Piece.PAWN) {
                    if (cell.color == PieceColor.WHITE && y == 6) {
                        score += 200; // Λευκό πιόνι έτοιμο για προώθηση
                    } else if (cell.color == PieceColor.BLACK && y == 1) {
                        score -= 200; // Μαύρο πιόνι έτοιμο για προώθηση
                    }
                }
            }
        }
        
                // 5. Τιμωρία για Stalemate
        // Αν ο αντίπαλος δεν έχει κινήσεις αλλά δεν είναι σε σαχ, είναι Stalemate (Ισοπαλία)
        // Ο AI θα πρέπει να το αποφεύγει αν έχει πλεονέκτημα.
        GameState state = new GameState(board);
        if (!state.isInCheck(PieceColor.BLACK) && state.getAllLegalMoves(PieceColor.BLACK).isEmpty()) {
            // Ο Μαύρος δεν έχει κινήσεις (Stalemate). Αν ο Λευκός κερδίζει, τιμωρούμε.
            if (score > 0) score = 0; 
        }
        if (!state.isInCheck(PieceColor.WHITE) && state.getAllLegalMoves(PieceColor.WHITE).isEmpty()) {
            // Ο Λευκός δεν έχει κινήσεις (Stalemate). Αν ο Μαύρος κερδίζει, τιμωρούμε.
            if (score < 0) score = 0;
        }

        return score;
    }

    private static Square findPiece(Board board, Piece piece, PieceColor color) {
        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 8; y++) {
                Cell cell = board.get(x, y);
                if (cell != null && cell.piece == piece && cell.color == color) {
                    return new Square(x, y);
                }
            }
        }
        return null;
    }

    private static int pieceValue(Piece piece) {
        switch (piece) {
            case PAWN:   return PAWN_VALUE;
            case KNIGHT: return KNIGHT_VALUE;
            case BISHOP: return BISHOP_VALUE;
            case ROOK:   return ROOK_VALUE;
            case QUEEN:  return QUEEN_VALUE;
            case KING:   return KING_VALUE;
            default:     return 0;
        }
    }

    


    
}