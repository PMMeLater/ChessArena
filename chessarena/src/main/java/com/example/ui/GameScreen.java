package com.example.ui;

import com.example.core.Board;
import com.example.core.Cell;
import com.example.core.PieceColor;
import com.example.core.MatchHistory;
import com.example.match.ChessMatch;

import javax.swing.*;
import java.awt.*;

public class GameScreen extends JFrame {
    private final ChessMatch match;
    private final BoardPanel boardPanel;
    private final JButton nextMoveButton;
    private final JButton undoButton;
    private final JLabel statusLabel;
    private final JTextArea statsArea;

    public GameScreen(ChessMatch match) {
        this.match = match;
        setTitle("ChessArena - Match");
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Κεντρικό πάνελ: Σκακιέρα
        boardPanel = new BoardPanel();
        add(boardPanel, BorderLayout.CENTER);

        // Δεξί πάνελ: Πληροφορίες και Κουμπιά
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(300, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        statusLabel = new JLabel("Game started.");
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 14));
        sidebar.add(statusLabel);
        sidebar.add(Box.createRigidArea(new Dimension(0, 15)));

        statsArea = new JTextArea(15, 25);
        statsArea.setEditable(false);
        statsArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        sidebar.add(new JScrollPane(statsArea));
        sidebar.add(Box.createRigidArea(new Dimension(0, 15)));

        // Κουμπιά
        nextMoveButton = new JButton("NEXT MOVE");
        nextMoveButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        nextMoveButton.setMaximumSize(new Dimension(250, 40));
        nextMoveButton.addActionListener(e -> makeNextMove());

        undoButton = new JButton("UNDO LAST MOVE");
        undoButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        undoButton.setMaximumSize(new Dimension(250, 40));
        undoButton.addActionListener(e -> {
            if (match.getHistory().getAll().isEmpty()) return;
            match.undoLastMove();
            boardPanel.repaint();
            updateStatsArea();
            statusLabel.setText("Turn: " + match.getState().getCurrentTurn() + " (Undone)");
        });

        JButton takeControlButton = new JButton("TAKE CONTROL (White)");
        takeControlButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        takeControlButton.setMaximumSize(new Dimension(250, 40));
        takeControlButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Player mode activated! (Under construction)");
        });

        // ΚΟΥΜΠΙ ΕΞΟΔΟΥ
        JButton backToMenuButton = new JButton("BACK TO MENU");
        backToMenuButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        backToMenuButton.setMaximumSize(new Dimension(250, 40));
        backToMenuButton.setBackground(new Color(255, 182, 193)); // Ελαφρύ κόκκινο/ροζ
        backToMenuButton.addActionListener(e -> {
            this.dispose(); // Κλείνει το παράθυρο της παρτίδας
            new MainMenu().setVisible(true); // Ανοίγει το μενού
        });

        sidebar.add(nextMoveButton);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(undoButton);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(takeControlButton);
        sidebar.add(Box.createRigidArea(new Dimension(0, 20))); 
        sidebar.add(backToMenuButton);

        add(sidebar, BorderLayout.EAST);
    }

    private void makeNextMove() {
        nextMoveButton.setEnabled(false);
        undoButton.setEnabled(false);
        
        new Thread(() -> {
            match.playOneMove();
            
            SwingUtilities.invokeLater(() -> {
                boardPanel.repaint();
                updateStatsArea();
                
                if (match.isGameOver()) {
                    statusLabel.setText("GAME OVER");
                    statsArea.append("\n" + match.getResult().toString());
                    nextMoveButton.setEnabled(false);
                } else {
                    statusLabel.setText("Turn: " + match.getState().getCurrentTurn());
                    nextMoveButton.setEnabled(true);
                    undoButton.setEnabled(true);
                }
            });
        }).start();
    }

    private void updateStatsArea() {
        statsArea.setText("");
        int count = 1;
        for (MatchHistory.HistoryEntry entry : match.getHistory().getAll()) {
            String prefix = (count <= match.getCurrentViewIndex()) ? "▶ " : "  ";
            statsArea.append(prefix + count + ". " + entry.notation + 
                             " | Time: " + entry.timeTakenMs + "ms" +
                             " | Mem: " + (entry.memoryUsedBytes / 1024) + " KB\n");
            count++;
        }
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