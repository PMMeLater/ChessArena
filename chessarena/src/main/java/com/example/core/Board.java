package com.example.core;

import java.util.ArrayList;
import java.util.List;

public class Board {

    private Move lastMove;
    private final Cell[][] cells = new Cell[8][8];
    private final int[][] touched = new int[8][8]; // πόσες κινήσεις άγγιξαν το τετράγωνο
    
    // Κρατάμε την κατάσταση για το undo με ασφάλεια
    public static class UndoState {
        public Move lastMove;
        public Square capturedSquare;
        public Cell capturedCell;
        // Για το castling
        public Square rookFrom;
        public Square rookTo;
    }

    public Move getLastMove() { return lastMove; }
    public void setLastMove(Move move) { this.lastMove = move; }

    public void setupStandardPosition() {
        for (int x = 0; x < 8; x++)
            for (int y = 0; y < 8; y++)
                {
                    cells[x][y] = null;
                    touched[x][y] = 0;
                }

        Piece[] backRank = {
            Piece.ROOK, Piece.KNIGHT, Piece.BISHOP, Piece.QUEEN,
            Piece.KING, Piece.BISHOP, Piece.KNIGHT, Piece.ROOK
        };

        for (int x = 0; x < 8; x++) {
            cells[x][0] = new Cell(backRank[x], PieceColor.WHITE);
            cells[x][1] = new Cell(Piece.PAWN,  PieceColor.WHITE);
            cells[x][6] = new Cell(Piece.PAWN,  PieceColor.BLACK);
            cells[x][7] = new Cell(backRank[x], PieceColor.BLACK);
        }
        lastMove = null;
    }

    public UndoState makeMove(Move move) {
        Cell moving = cells[move.from.x][move.from.y];
        if (moving == null) return null;

        UndoState undo = new UndoState();
        undo.lastMove = this.lastMove;
        
        Piece finalPiece = (move.promotion != null) ? move.promotion : moving.piece;

        // En passant capture
        if (moving.piece == Piece.PAWN && move.from.x != move.to.x && cells[move.to.x][move.to.y] == null) {
            undo.capturedSquare = new Square(move.to.x, move.from.y);
            undo.capturedCell = cells[undo.capturedSquare.x][undo.capturedSquare.y];
            cells[undo.capturedSquare.x][undo.capturedSquare.y] = null;
        } 
        // Normal capture
        else if (cells[move.to.x][move.to.y] != null) {
            undo.capturedSquare = move.to;
            undo.capturedCell = cells[move.to.x][move.to.y];
        }

        // Castling — move rook
        if (moving.piece == Piece.KING && Math.abs(move.to.x - move.from.x) == 2) {
            int rookFromX = (move.to.x > move.from.x) ? 7 : 0;
            int rookToX   = (move.to.x > move.from.x) ? move.to.x - 1 : move.to.x + 1;
            undo.rookFrom = new Square(rookFromX, move.from.y);
            undo.rookTo = new Square(rookToX, move.from.y);
            
            Cell rook = cells[rookFromX][move.from.y];
            if (rook != null && rook.piece == Piece.ROOK && rook.color == moving.color) {
                cells[rookToX][move.from.y] = rook;
                cells[rookFromX][move.from.y] = null;
            }
        }

        // Κάνουμε την κίνηση
        cells[move.to.x][move.to.y] = new Cell(finalPiece, moving.color);
        cells[move.from.x][move.from.y] = null;
        this.lastMove = move;
        touched[move.from.x][move.from.y]++;
        touched[move.to.x][move.to.y]++;

        return undo;
    }

    public void undoMove(Move move, UndoState undo) {
        if (undo == null) return;

        Cell moving = cells[move.to.x][move.to.y];
        
        // Επαναφορά του κομματιού στο from
        // Αν ήταν promotion, το αρχικό ήταν πιόνι
        Piece originalPiece = (move.promotion != null) ? Piece.PAWN : (moving != null ? moving.piece : null);
        PieceColor originalColor = (moving != null) ? moving.color : null;
        
        if (originalPiece != null) {
            cells[move.from.x][move.from.y] = new Cell(originalPiece, originalColor);
        }
        cells[move.to.x][move.to.y] = null;

        // Επαναφορά του captured
                if (undo.capturedCell != null && undo.capturedSquare != null) {
            cells[undo.capturedSquare.x][undo.capturedSquare.y] = undo.capturedCell;
        }

        // Undo castling
        if (undo.rookFrom != null && undo.rookTo != null) {
            Cell rook = cells[undo.rookTo.x][undo.rookTo.y];
            if (rook != null) {
                cells[undo.rookFrom.x][undo.rookFrom.y] = rook;
                cells[undo.rookTo.x][undo.rookTo.y] = null;
            }
        }

        this.lastMove = undo.lastMove;
        touched[move.from.x][move.from.y]--;
        touched[move.to.x][move.to.y]--;
    }

        // Ελέγχει αν ένα κομμάτι βρίσκεται στην αρχική του θέση (για να του κόψουμε το bonus όταν μετακινηθεί)
    public boolean isStartingPosition(Square sq, Piece piece, PieceColor color) {
        if (color == PieceColor.WHITE) {
            if (piece == Piece.KNIGHT && (sq.y == 0 && (sq.x == 1 || sq.x == 6))) return true;
            if (piece == Piece.BISHOP && (sq.y == 0 && (sq.x == 2 || sq.x == 5))) return true;
        } else {
            if (piece == Piece.KNIGHT && (sq.y == 7 && (sq.x == 1 || sq.x == 6))) return true;
            if (piece == Piece.BISHOP && (sq.y == 7 && (sq.x == 2 || sq.x == 5))) return true;
        }
        return false;
    }

    public List<Square> getPieceSquares(PieceColor color) {
        List<Square> squares = new ArrayList<>();
        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 8; y++) {
                if (cells[x][y] != null && cells[x][y].color == color) {
                    squares.add(new Square(x, y));
                }
            }
        }
        return squares;
    }

    public Square findKing(PieceColor color) {
        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 8; y++) {
                if (cells[x][y] != null && cells[x][y].piece == Piece.KING && cells[x][y].color == color) {
                    return new Square(x, y);
                }
            }
        }
        return null;
    }

    public boolean isUntouched(int x, int y) { return touched[x][y] == 0; }

    public Cell get(int x, int y)    { return cells[x][y]; }
    public Cell get(Square s)        { return cells[s.x][s.y]; }
    public void set(Square s, Cell cell) { cells[s.x][s.y] = cell; }
    public void clear(Square s)      { cells[s.x][s.y] = null; }
}