package com.example.core;

/**
 * The six chess piece types.
 * Each carries its Unicode glyphs for White and Black.
 */
public enum Piece {
    PAWN  ('\u2659', '\u265F'),
    KNIGHT('\u2658', '\u265E'),
    BISHOP('\u2657', '\u265D'),
    ROOK  ('\u2656', '\u265C'),
    QUEEN ('\u2655', '\u265B'),
    KING  ('\u2654', '\u265A');

    public final char whiteGlyph;
    public final char blackGlyph;

    Piece(char whiteGlyph, char blackGlyph) {
        this.whiteGlyph = whiteGlyph;
        this.blackGlyph = blackGlyph;
    }

    /** Returns the glyph for the given color. */
    public char glyphFor(PieceColor color) {
        return color == PieceColor.WHITE ? whiteGlyph : blackGlyph;
    }
}