package com.example.ai;

import com.example.core.Board;
import com.example.core.Move;
import com.example.core.PieceColor;

public interface ChessAI {
    Move chooseMove(Board board, PieceColor color, int moveCount);
    String getName();
    SearchStats getLastStats();
}