package com.example.core;

/** A single move from one square to another. */
public class Move {
    public final Square from;
    public final Square to;

    /** Non-null if this move is a pawn promotion. Default null. */
    public final Piece promotion;

    public Move(Square from, Square to) {
        this(from, to, null);
    }

    public Move(Square from, Square to, Piece promotion) {
        this.from = from;
        this.to = to;
        this.promotion = promotion;
    }
}