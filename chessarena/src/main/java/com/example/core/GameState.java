package com.example.core;

import java.util.ArrayList;
import java.util.List;

public class GameState {

    private final Board board;
    private PieceColor currentTurn = PieceColor.WHITE;

    public GameState(Board board) {
        this.board = board;
    }

    public PieceColor getCurrentTurn() { return currentTurn; }
    public void switchTurn() { currentTurn = currentTurn.opposite(); }
    public void setCurrentTurn(PieceColor color) { this.currentTurn = color; }
    public Board getBoard() { return board; }

    public boolean isInCheck(PieceColor color) {
        Square kingSquare = board.findKing(color);
        if (kingSquare == null) {
            // Αν δεν υπάρχει βασιλιάς (π.χ. φαγώθηκε), θεωρούμε ότι το παιχνίδι τελείωσε
            return true; 
        }
        return AttackDetector.isSquareAttacked(board, kingSquare, color.opposite());
    }

    public List<Move> getLegalMoves(Square from) {
        Cell cell = board.get(from);
        if (cell == null) return new ArrayList<>();

        List<Move> pseudo = MoveGenerator.generateMoves(board, from);
        List<Move> legal = new ArrayList<>();

        for (Move m : pseudo) {
            Board.UndoState undo = board.makeMove(m);
            if (!isInCheck(cell.color)) {
                legal.add(m);
            }
            board.undoMove(m, undo);
        }
        return legal;
    }

    public List<Move> getAllLegalMoves(PieceColor color) {
        List<Move> all = new ArrayList<>();
        List<Square> pieces = board.getPieceSquares(color);
        for (Square sq : pieces) {
            all.addAll(getLegalMoves(sq));
        }
        return all;
    }

    public boolean isCheckmate() {
        return isInCheck(currentTurn) && !hasAnyLegalMove(currentTurn);
    }

    public boolean isStalemate() {
        return !isInCheck(currentTurn) && !hasAnyLegalMove(currentTurn);
    }

    public boolean isGameOver() {
        return isCheckmate() || isStalemate();
    }

    public PieceColor getWinner() {
        if (isCheckmate()) return currentTurn.opposite();
        return null;
    }

    private boolean hasAnyLegalMove(PieceColor color) {
        List<Square> pieces = board.getPieceSquares(color);
        for (Square from : pieces) {
            if (!getLegalMoves(from).isEmpty()) return true;
        }
        return false;
    }
}