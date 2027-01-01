package com.example.ui;

import com.example.core.*;
import com.example.match.ChessMatch;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/** Ζωγραφίζει τη σκακιέρα και χειρίζεται τα κλικ. */
class BoardPanel extends JPanel {

private final ChessMatch match;
private final Runnable onHumanMove;
private Square selectedSquare = null;
private List<Move> legalMovesForSelected = new ArrayList<>();
private boolean locked = false; // όσο σκέφτεται το AI

void setLocked(boolean locked) { this.locked = locked; }

void clearSelection() {
    selectedSquare = null;
    legalMovesForSelected.clear();
}
    
    BoardPanel(ChessMatch match, Runnable onHumanMove) {
        this.match = match;
        this.onHumanMove = onHumanMove;
        // Προσθέτουμε το MouseListener εδώ
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                handleMouseClick(e.getX(), e.getY());
            }
        });
    }

    private void handleMouseClick(int mouseX, int mouseY) {
        if (locked || match.isGameOver()) return;

        int boardSize = 8;
        int squareSize = Math.min(getWidth(), getHeight()) / boardSize;
        int offsetX = (getWidth() - squareSize * boardSize) / 2;
        int offsetY = (getHeight() - squareSize * boardSize) / 2;

        // Μετατροπή συντεταγμένων ποντικιού σε σκακιέρα
        int x = (mouseX - offsetX) / squareSize;
        int y = 7 - ((mouseY - offsetY) / squareSize);

        if (x < 0 || x > 7 || y < 0 || y > 7) return; // Κλικ εκτός σκακιέρας
        Square clickedSquare = new Square(x, y);

        // Αν δεν έχουμε επιλέξει κομμάτι
        if (selectedSquare == null) {
            Cell cell = match.getBoard().get(clickedSquare);
            if (cell != null && cell.color == match.getState().getCurrentTurn()) {
                // Επιλέγουμε το κομμάτι και βρίσκουμε τις κινήσεις του
                selectedSquare = clickedSquare;
                GameState state = match.getState();
                legalMovesForSelected = state.getLegalMoves(selectedSquare);
                repaint();
            }
        } else {
            // Έχουμε επιλέξει κομμάτι, ελέγχουμε αν κάναμε κλικ σε νόμιμη κίνηση
            Move chosenMove = null;
            for (Move m : legalMovesForSelected) {
                if (m.to.equals(clickedSquare)) {
                    chosenMove = m;
                    break;
                }
            }

            if (chosenMove != null) {
                match.playHumanMove(chosenMove);
                clearSelection();
                onHumanMove.run();
            } else {
                // Αν κάναμε κλικ σε άλλο δικό μας κομμάτι, αλλάζουμε την επιλογή
                Cell cell = match.getBoard().get(clickedSquare);
                if (cell != null && cell.color == match.getState().getCurrentTurn()) {
                    selectedSquare = clickedSquare;
                    legalMovesForSelected = match.getState().getLegalMoves(selectedSquare);
                } else {
                    clearSelection(); // Κλικ σε άκυρο σημείο, ακυρώνουμε την επιλογή
                }
                repaint();
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        
        int boardSize = 8;
        int squareSize = Math.min(getWidth(), getHeight()) / boardSize;
        int offsetX = (getWidth() - squareSize * boardSize) / 2;
        int offsetY = (getHeight() - squareSize * boardSize) / 2;

        Board board = match.getBoard();

        // 1. Ζωγραφίζουμε τα τετράγωνα
        for (int x = 0; x < boardSize; x++) {
            for (int y = 0; y < boardSize; y++) {
                int drawX = offsetX + x * squareSize;
                int drawY = offsetY + (7 - y) * squareSize; 

                if ((x + y) % 2 == 0) {
                    g2d.setColor(new Color(240, 217, 181));
                } else {
                    g2d.setColor(new Color(181, 136, 99));
                }
                g2d.fillRect(drawX, drawY, squareSize, squareSize);
            }
        }

        // 2. Ζωγραφίζουμε το highlight του επιλεγμένου τετραγώνου
        if (selectedSquare != null) {
            int drawX = offsetX + selectedSquare.x * squareSize;
            int drawY = offsetY + (7 - selectedSquare.y) * squareSize;
            g2d.setColor(new Color(255, 255, 0, 120)); // Ημιδιαφανές κίτρινο
            g2d.fillRect(drawX, drawY, squareSize, squareSize);
        }

        // 3. Ζωγραφίζουμε τους κύκλους για τις νόμιμες κινήσεις
        for (Move m : legalMovesForSelected) {
            int drawX = offsetX + m.to.x * squareSize;
            int drawY = offsetY + (7 - m.to.y) * squareSize;
            g2d.setColor(new Color(0, 0, 0, 100)); // Ημιδιαφανές μαύρο
            g2d.fillOval(drawX + squareSize/4, drawY + squareSize/4, squareSize/2, squareSize/2);
        }

        // 4. Ζωγραφίζουμε τα κομμάτια
        for (int x = 0; x < boardSize; x++) {
            for (int y = 0; y < boardSize; y++) {
                int drawX = offsetX + x * squareSize;
                int drawY = offsetY + (7 - y) * squareSize; 

                Cell cell = board.get(x, y);
                if (cell != null) {
                    g2d.setColor(cell.color == PieceColor.WHITE ? Color.WHITE : Color.BLACK);
                    g2d.setFont(new Font("Segoe UI Symbol", Font.PLAIN, squareSize - 10));
                    String glyph = String.valueOf(cell.piece.glyphFor(cell.color));
                    FontMetrics fm = g2d.getFontMetrics();
                    int textX = drawX + (squareSize - fm.stringWidth(glyph)) / 2;
                    int textY = drawY + ((squareSize - fm.getHeight()) / 2) + fm.getAscent();
                    g2d.drawString(glyph, textX, textY);
                }
            }
        }
    }
}
