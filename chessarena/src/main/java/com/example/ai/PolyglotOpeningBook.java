package com.example.ai;

import com.example.core.*;
import java.io.*;
import java.util.*;

public class PolyglotOpeningBook {

    private static class PolyglotEntry {
        long key;
        short move;
        short weight;
        int learn;
    }

    // Singleton
    private static PolyglotOpeningBook instance;

    private final Map<Long, List<PolyglotEntry>> bookMap = new HashMap<>();
    private final Random random = new Random();

    private PolyglotOpeningBook() {
        long start = System.currentTimeMillis();
        loadBook();
        System.out.println("Φόρτωση βιβλίου: " + (System.currentTimeMillis() - start) + " ms");
    }

    public static synchronized PolyglotOpeningBook getInstance() {
        if (instance == null) {
            instance = new PolyglotOpeningBook();
        }
        return instance;
    }

    private void loadBook() {
        try {
            InputStream is = getClass().getClassLoader().getResourceAsStream("komodo.bin");
            if (is == null) {
                System.out.println("Δεν βρέθηκε το komodo.bin!");
                return;
            }

            DataInputStream dis = new DataInputStream(is);
            while (dis.available() >= 16) {
                PolyglotEntry entry = new PolyglotEntry();
                entry.key = dis.readLong();
                entry.move = dis.readShort();
                entry.weight = dis.readShort();
                entry.learn = dis.readInt();
                
                bookMap.computeIfAbsent(entry.key, k -> new ArrayList<>()).add(entry);
            }
            dis.close();
            System.out.println("Φορτώθηκαν " + bookMap.size() + " μοναδικά hashes από το Polyglot Book.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public Move getBookMove(Board board, PieceColor color, int moveCount) {
        if (bookMap.isEmpty() || moveCount > 10) return null;

        long hash = PolyglotHasher.hash(board, color);
        List<PolyglotEntry> candidates = bookMap.get(hash);

        if (candidates == null || candidates.isEmpty()) return null;

        PolyglotEntry chosen = candidates.get(random.nextInt(candidates.size()));
        Move move = decodeMove(chosen.move);

        // Έλεγχος νομιμότητας
        GameState state = new GameState(board);
        state.setCurrentTurn(color);
        List<Move> legalMoves = state.getLegalMoves(move.from);
        for (Move m : legalMoves) {
            if (m.to.equals(move.to)) {
                return m;
            }
        }

        return null;
    }

    private Move decodeMove(short move) {
        int to = move & 0x3F;
        int from = (move >> 6) & 0x3F;
        int promo = (move >> 12) & 0x7;

        int fromX = from % 8;
        int fromY = from / 8;
        int toX = to % 8;
        int toY = to / 8;

        Piece promotionPiece = null;
        if (promo == 1) promotionPiece = Piece.KNIGHT;
        else if (promo == 2) promotionPiece = Piece.BISHOP;
        else if (promo == 3) promotionPiece = Piece.ROOK;
        else if (promo == 4) promotionPiece = Piece.QUEEN;

        return new Move(new Square(fromX, fromY), new Square(toX, toY), promotionPiece);
    }
}
