package com.example.ui;

import com.example.core.Board;
import com.example.core.Cell;
import com.example.core.PieceColor;
import com.example.match.ChessMatch;

import javax.swing.*;
import java.awt.*;

public class GameScreen extends JFrame {
    private final ChessMatch match;
    private final BoardPanel boardPanel;
    private final JButton nextMoveButton;
    private final JLabel statusLabel;
    private final JTextArea statsArea; // Για τα live στατιστικά

    public GameScreen(ChessMatch match) {
        this.match = match;
        setTitle("ChessArena - Match");
        setSize(850, 700); // Πιο φαρδύ για να χωράει το sidebar
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Κεντρικό πάνελ: Σκακιέρα
        boardPanel = new BoardPanel();
        add(boardPanel, BorderLayout.CENTER);

        // Δεξί πάνελ: Πληροφορίες και Κουμπιά
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(250, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        statusLabel = new JLabel("Game started.");
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(statusLabel);
        sidebar.add(Box.createRigidArea(new Dimension(0, 20)));

        statsArea = new JTextArea(10, 20);
        statsArea.setEditable(false);
        statsArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        sidebar.add(new JScrollPane(statsArea));
        sidebar.add(Box.createRigidArea(new Dimension(0, 20)));

        nextMoveButton = new JButton("NEXT MOVE");
        nextMoveButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        nextMoveButton.setMaximumSize(new Dimension(200, 50));
        nextMoveButton.addActionListener(e -> makeNextMove());
        sidebar.add(nextMoveButton);

        add(sidebar, BorderLayout.EAST);
    }

    private void makeNextMove() {
        nextMoveButton.setEnabled(false);
        
        new Thread(() -> {
            // Παίρνουμε τα στατιστικά πριν την κίνηση για να δούμε τι έγινε
            match.playOneMove();
            
            SwingUtilities.invokeLater(() -> {
                boardPanel.repaint();
                
                if (match.isGameOver()) {
                    statusLabel.setText("GAME OVER");
                    statsArea.append("\n" + match.getResult().toString());
                    nextMoveButton.setEnabled(false);
                } else {
                    statusLabel.setText("Turn: " + match.getState().getCurrentTurn());
                    // Εδώ θα μπορούσαμε να τυπώσουμε live stats αν το ChessMatch τα επέστρεφε
                    nextMoveButton.setEnabled(true);
                }
            });
        }).start();
    }

    private class BoardPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            
            int boardSize = 8;
            int squareSize = Math.min(getWidth(), getHeight()) / boardSize;
            int offsetX = (getWidth() - squareSize * boardSize) / 2;
            int offsetY = (getHeight() - squareSize * boardSize) / 2;

            Board board = match.getBoard();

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
}