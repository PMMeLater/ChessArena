package com.example.ai;

import com.example.core.Board;
import com.example.core.Move;
import com.example.core.PieceColor;

public interface ChessAI {
    /**
     * Επιστρέφει την καλύτερη κίνηση για το given color.
     * Null αν δεν υπάρχει νόμιμη κίνηση.
     */
    Move chooseMove(Board board, PieceColor color);

    /** Όνομα για εμφάνιση/logging. */
    String getName();

    /** Στατιστικά τελευταίας αναζήτησης. */
    SearchStats getLastStats();
}