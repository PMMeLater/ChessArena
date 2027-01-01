package com.example.ai;

import com.example.core.*;
import static com.example.ai.PolyglotKeys.KEYS;

/** Υπολογίζει το Zobrist hash μιας θέσης. */
final class PolyglotHasher {
    private static final int TURN_OFFSET = 780;
    private static final int CASTLE_WHITE_KING_OFFSET = 768;
    private static final int CASTLE_WHITE_QUEEN_OFFSET = 769;
    private static final int CASTLE_BLACK_KING_OFFSET = 770;
    private static final int CASTLE_BLACK_QUEEN_OFFSET = 771;
    private static final int EN_PASSANT_OFFSET = 772;

    private PolyglotHasher() {}

    static long hash(Board board, PieceColor turn) {
        long hash = 0;

        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 8; y++) {
                Cell cell = board.get(x, y);
                if (cell != null) {
                    int pieceIdx = getPolyglotPieceIndex(cell.piece, cell.color);
                    int squareIdx = y * 8 + x;
                    hash ^= KEYS[64 * pieceIdx + squareIdx];
                }
            }
        }

        if (turn == PieceColor.WHITE) {
            hash ^= KEYS[TURN_OFFSET];
        }

        if (isPieceAt(board, 4, 0, Piece.KING, PieceColor.WHITE)) {
            if (isPieceAt(board, 7, 0, Piece.ROOK, PieceColor.WHITE)) hash ^= KEYS[CASTLE_WHITE_KING_OFFSET];
            if (isPieceAt(board, 0, 0, Piece.ROOK, PieceColor.WHITE)) hash ^= KEYS[CASTLE_WHITE_QUEEN_OFFSET];
        }
        if (isPieceAt(board, 4, 7, Piece.KING, PieceColor.BLACK)) {
            if (isPieceAt(board, 7, 7, Piece.ROOK, PieceColor.BLACK)) hash ^= KEYS[CASTLE_BLACK_KING_OFFSET];
            if (isPieceAt(board, 0, 7, Piece.ROOK, PieceColor.BLACK)) hash ^= KEYS[CASTLE_BLACK_QUEEN_OFFSET];
        }

        Move lastMove = board.getLastMove();
        if (lastMove != null) {
            Cell lastPiece = board.get(lastMove.to);
            if (lastPiece != null && lastPiece.piece == Piece.PAWN && Math.abs(lastMove.to.y - lastMove.from.y) == 2) {
                int epFile = lastMove.to.x;
                hash ^= KEYS[EN_PASSANT_OFFSET + epFile];
            }
        }

        return hash;
    }

    private static boolean isPieceAt(Board board, int x, int y, Piece piece, PieceColor color) {
        Cell cell = board.get(x, y);
        return cell != null && cell.piece == piece && cell.color == color;
    }

    private static int getPolyglotPieceIndex(Piece piece, PieceColor color) {
        int base = (color == PieceColor.BLACK) ? 0 : 1;
        switch (piece) {
            case PAWN:   return base + 0;
            case KNIGHT: return base + 2;
            case BISHOP: return base + 4;
            case ROOK:   return base + 6;
            case QUEEN:  return base + 8;
            case KING:   return base + 10;
            default:     return 0;
        }
    }
}
