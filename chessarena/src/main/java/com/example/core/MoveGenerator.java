package com.example.core;

import java.util.ArrayList;
import java.util.List;

public class MoveGenerator {

    private static final int[][] ROOK_DIRS   = {{1,0},{-1,0},{0,1},{0,-1}};
    private static final int[][] BISHOP_DIRS = {{1,1},{1,-1},{-1,1},{-1,-1}};
    private static final int[][] QUEEN_DIRS  = {
        {1,0},{-1,0},{0,1},{0,-1},
        {1,1},{1,-1},{-1,1},{-1,-1}
    };
    private static final int[][] KNIGHT_JUMPS = {
        {1,2},{2,1},{2,-1},{1,-2},
        {-1,-2},{-2,-1},{-2,1},{-1,2}
    };

    public static List<Move> generateMoves(Board board, Square from) {
        Cell cell = board.get(from);
        if (cell == null) return new ArrayList<>();

        switch (cell.piece) {
            case PAWN:   return pawnMoves(board, from, cell.color);
            case KNIGHT: return jumpMoves(board, from, cell.color, KNIGHT_JUMPS);
            case BISHOP: return slideMoves(board, from, cell.color, BISHOP_DIRS);
            case ROOK:   return slideMoves(board, from, cell.color, ROOK_DIRS);
            case QUEEN:  return slideMoves(board, from, cell.color, QUEEN_DIRS);
            case KING:   return kingMoves(board, from, cell.color);
            default:     return new ArrayList<>();
        }
    }

    private static List<Move> pawnMoves(Board board, Square from, PieceColor color) {
        List<Move> moves = new ArrayList<>();
        int dy = (color == PieceColor.WHITE) ? 1 : -1;
        int startRank = (color == PieceColor.WHITE) ? 1 : 6;

        Square oneForward = new Square(from.x, from.y + dy);
        if (oneForward.isValid() && board.get(oneForward.x, oneForward.y) == null) {
            addPawnMove(moves, from, oneForward, color);
            if (from.y == startRank) {
                Square twoForward = new Square(from.x, from.y + 2 * dy);
                if (twoForward.isValid() && board.get(twoForward.x, twoForward.y) == null) {
                    moves.add(new Move(from, twoForward));
                }
            }
        }

        for (int dx : new int[]{-1, 1}) {
            Square diag = new Square(from.x + dx, from.y + dy);
            if (!diag.isValid()) continue;
            Cell target = board.get(diag.x, diag.y);

            if (target != null && target.color != color) {
                addPawnMove(moves, from, diag, color);
            } else if (target == null) {
                Move last = board.getLastMove();
                if (last != null) {
                    Cell lastPiece = board.get(last.to);
                    boolean lastWasPawn = lastPiece != null && lastPiece.piece == Piece.PAWN;
                    boolean wasTwoSquareAdvance = Math.abs(last.to.y - last.from.y) == 2;
                    boolean endedBesideUs = last.to.y == from.y && Math.abs(last.to.x - from.x) == 1;
                    boolean capturesToEmptySquare = (diag.x == last.to.x) && (diag.y == from.y + dy);

                    if (lastWasPawn && wasTwoSquareAdvance && endedBesideUs && capturesToEmptySquare && lastPiece.color != color) {
                        moves.add(new Move(from, diag));
                    }
                }
            }
        }
        return moves;
    }

    private static void addPawnMove(List<Move> moves, Square from, Square to, PieceColor color) {
        int lastRank = (color == PieceColor.WHITE) ? 7 : 0;
        if (to.y == lastRank) {
            for (Piece p : new Piece[]{Piece.QUEEN, Piece.ROOK, Piece.BISHOP, Piece.KNIGHT}) {
                moves.add(new Move(from, to, p));
            }
        } else {
            moves.add(new Move(from, to));
        }
    }

    private static List<Move> jumpMoves(Board board, Square from, PieceColor color, int[][] jumps) {
        List<Move> moves = new ArrayList<>();
        for (int[] j : jumps) {
            Square to = new Square(from.x + j[0], from.y + j[1]);
            if (!to.isValid()) continue;
            Cell target = board.get(to.x, to.y);
            if (target == null || target.color != color) {
                moves.add(new Move(from, to));
            }
        }
        return moves;
    }

    private static List<Move> slideMoves(Board board, Square from, PieceColor color, int[][] dirs) {
        List<Move> moves = new ArrayList<>();
        for (int[] d : dirs) {
            int x = from.x + d[0];
            int y = from.y + d[1];
            while (x >= 0 && x < 8 && y >= 0 && y < 8) {
                Square to = new Square(x, y);
                Cell target = board.get(x, y);
                if (target == null) {
                    moves.add(new Move(from, to));
                } else {
                    if (target.color != color) moves.add(new Move(from, to));
                    break;
                }
                x += d[0];
                y += d[1];
            }
        }
        return moves;
    }

    private static List<Move> kingMoves(Board board, Square from, PieceColor color) {
        List<Move> moves = new ArrayList<>();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (dx == 0 && dy == 0) continue;
                Square to = new Square(from.x + dx, from.y + dy);
                if (!to.isValid()) continue;
                Cell target = board.get(to.x, to.y);
                if (target == null || target.color != color) moves.add(new Move(from, to));
            }
        }

        int homeRank = (color == PieceColor.WHITE) ? 0 : 7;
        if (from.y == homeRank && from.x == 4) {
            if (canCastle(board, color, 7, homeRank, new int[]{5, 6})) {
                moves.add(new Move(from, new Square(6, homeRank)));
            }
            if (canCastle(board, color, 0, homeRank, new int[]{1, 2, 3})) {
                moves.add(new Move(from, new Square(2, homeRank)));
            }
        }
        return moves;
    }

    private static boolean canCastle(Board board, PieceColor color, int rookX, int homeRank, int[] emptyFiles) {
        Cell rook = board.get(rookX, homeRank);
        if (rook == null || rook.piece != Piece.ROOK || rook.color != color) return false;
        if (!board.isUntouched(4, homeRank) || !board.isUntouched(rookX, homeRank)) return false;
        for (int file : emptyFiles) {
            if (board.get(file, homeRank) != null) return false;
        }
        Square kingSquare = new Square(4, homeRank);
        if (AttackDetector.isSquareAttacked(board, kingSquare, color.opposite())) return false;
        int passX = (rookX == 7) ? 5 : 3;
        Square passSquare = new Square(passX, homeRank);
        if (AttackDetector.isSquareAttacked(board, passSquare, color.opposite())) return false;
        return true;
    }
}