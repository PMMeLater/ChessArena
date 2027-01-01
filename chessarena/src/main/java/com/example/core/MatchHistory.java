package com.example.core;

import java.util.ArrayList;
import java.util.List;

public class MatchHistory {
    
    // Μια εσωτερική κλάση που κρατάει την κίνηση και το απαραίτητο state για το undo
    public static class HistoryEntry {
        public final Move move;
        public final Board.UndoState undoState;
        public final String notation; // π.χ. "e2-e4"
        public final long timeTakenMs;
        public final long memoryUsedBytes;

        public HistoryEntry(Move move, Board.UndoState undoState, String notation, long timeTakenMs, long memoryUsedBytes) {
            this.move = move;
            this.undoState = undoState;
            this.notation = notation;
            this.timeTakenMs = timeTakenMs;
            this.memoryUsedBytes = memoryUsedBytes;
        }
    }

    private final List<HistoryEntry> entries = new ArrayList<>();

    public void add(HistoryEntry entry) {
        entries.add(entry);
    }

    public HistoryEntry getLast() {
        return entries.isEmpty() ? null : entries.get(entries.size() - 1);
    }

    public void removeLast() {
        if (!entries.isEmpty()) {
            entries.remove(entries.size() - 1);
        }
    }
    
    public void clear() {
        entries.clear();
    }

    public HistoryEntry get(int index) { return entries.get(index); }

    public int size() { return entries.size(); }

    /** Κρατά μόνο τις πρώτες size κινήσεις. */
    public void truncate(int size) {
        while (entries.size() > size) removeLast();
    }

    public List<HistoryEntry> getAll() {
        return entries;
    }
}