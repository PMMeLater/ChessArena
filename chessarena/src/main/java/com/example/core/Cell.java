package com.example.core;

/** A cell on the board — a piece and its color, or null if empty. */
public class Cell {
    public final Piece piece;
    public final PieceColor color;

    public Cell(Piece piece, PieceColor color) {
        this.piece = piece;
        this.color = color;
    }
}