package com.example.core;

/** Φορτώνει θέση από FEN (κομμάτια μόνο, η σειρά δίνεται από το 2ο πεδίο). */
public final class FenLoader {
    private FenLoader() {}

    public static PieceColor load(Board board, String fen) {
        board.setupStandardPosition(); // μηδενίζει το ιστορικό του board
        for (int x = 0; x < 8; x++)
            for (int y = 0; y < 8; y++)
                board.clear(new Square(x, y));

        String[] parts = fen.split(" ");
        int x = 0, y = 7;
        for (char c : parts[0].toCharArray()) {
            if (c == '/') { x = 0; y--; }
            else if (Character.isDigit(c)) x += c - '0';
            else {
                Piece piece = Piece.values()["pnbrqk".indexOf(Character.toLowerCase(c))];
                PieceColor color = Character.isUpperCase(c) ? PieceColor.WHITE : PieceColor.BLACK;
                board.set(new Square(x++, y), new Cell(piece, color));
            }
        }
        return parts[1].equals("w") ? PieceColor.WHITE : PieceColor.BLACK;
    }
}
