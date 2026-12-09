package com.example.ai;

import com.example.core.*;
import java.io.*;
import java.util.*;

public class OpeningBook {
    private final List<List<String>> bookLines = new ArrayList<>();
    private final Random random = new Random();
    private List<String> currentLine = null;
    private int currentIndex = 0;

    public OpeningBook() {
        loadBook();
    }

    private void loadBook() {
        try {
            InputStream is = getClass().getClassLoader().getResourceAsStream("opening_book.txt");
            if (is == null) return;
            BufferedReader reader = new BufferedReader(new InputStreamReader(is));
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] moves = line.split(",");
                List<String> seq = new ArrayList<>();
                for (String m : moves) seq.add(m.trim());
                bookLines.add(seq);
            }
            reader.close();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public Move getBookMove(Board board, PieceColor color, int moveCount) {
        if (moveCount == 0 || currentLine == null) {
            if (bookLines.isEmpty()) return null;
            currentLine = bookLines.get(random.nextInt(bookLines.size()));
            currentIndex = 0;
        }

        if (currentIndex >= currentLine.size()) return null;

        String moveStr = currentLine.get(currentIndex);
        Move move = parseMove(moveStr);
        if (move == null) return null;

        // ΕΛΕΓΧΟΣ 1: Αν το κομμάτι δεν είναι του παίκτη που έχει σειρά, ακυρώνουμε το βιβλίο
        Cell fromCell = board.get(move.from);
        if (fromCell == null || fromCell.color != color) {
            currentLine = null;
            return null;
        }

        // ΕΛΕΓΧΟΣ 2: Νομιμότητα κίνησης
        GameState state = new GameState(board);
        state.setCurrentTurn(color); // ΣΗΜΑΝΤΙΚΟ: Ορίζουμε τη σειρά σωστά
        List<Move> legalMoves = state.getLegalMoves(move.from);
        for (Move m : legalMoves) {
            if (m.to.equals(move.to)) {
                currentIndex++;
                return move;
            }
        }

        currentLine = null;
        return null;
    }

    public void reset() {
        currentLine = null;
        currentIndex = 0;
    }

    private Move parseMove(String moveStr) {
        try {
            String[] parts = moveStr.split("-");
            int fromX = parts[0].charAt(0) - 'a';
            int fromY = Character.getNumericValue(parts[0].charAt(1)) - 1;
            int toX = parts[1].charAt(0) - 'a';
            int toY = Character.getNumericValue(parts[1].charAt(1)) - 1;
            return new Move(new Square(fromX, fromY), new Square(toX, toY));
        } catch (Exception e) { return null; }
    }
}