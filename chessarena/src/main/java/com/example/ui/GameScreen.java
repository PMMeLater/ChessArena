package com.example.ui;

import com.example.core.*;
import com.example.match.ChessMatch;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class GameScreen extends JFrame {
    private final ChessMatch match;
    private final BoardPanel boardPanel;
    private final JButton nextMoveButton;
    private final JButton undoButton;
    private final JButton redoButton;
    private boolean thinking = false;
    private final JLabel statusLabel;
    private final JTextArea statsArea;

    // Μεταβλητές για το interaction
    private Square selectedSquare = null;
    private List<Move> legalMovesForSelected = new ArrayList<>();

    public GameScreen(ChessMatch match) {
        this.match = match;
        setTitle("ChessArena - Match");
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        boardPanel = new BoardPanel();
        add(boardPanel, BorderLayout.CENTER);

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

        nextMoveButton = new JButton("AI MOVE");
        nextMoveButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        nextMoveButton.setMaximumSize(new Dimension(250, 40));
        nextMoveButton.addActionListener(e -> makeNextMove());

        undoButton = new JButton("UNDO LAST MOVE");
        undoButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        undoButton.setMaximumSize(new Dimension(250, 40));
        undoButton.addActionListener(e -> {
            if (match.getHistory().getAll().isEmpty()) return;
            match.undoLastMove();
            clearSelection();
            boardPanel.repaint();
            updateStatsArea();
            nextMoveButton.setEnabled(true);
            statusLabel.setText("Turn: " + match.getState().getCurrentTurn() + " (Undone)");
        });

        redoButton = new JButton("REDO MOVE");
        redoButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        redoButton.setMaximumSize(new Dimension(250, 40));
        redoButton.addActionListener(e -> {
            if (match.redoMove() == null) return;
            clearSelection();
            boardPanel.repaint();
            updateStatsArea();
            statusLabel.setText(match.isGameOver() ? "GAME OVER" : "Turn: " + match.getState().getCurrentTurn());
            nextMoveButton.setEnabled(!match.isGameOver());
        });

        JButton backToMenuButton = new JButton("BACK TO MENU");
        backToMenuButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        backToMenuButton.setMaximumSize(new Dimension(250, 40));
        backToMenuButton.setBackground(new Color(255, 182, 193));
        backToMenuButton.addActionListener(e -> {
            this.dispose();
            new MainMenu().setVisible(true);
        });

        sidebar.add(nextMoveButton);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(undoButton);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(redoButton);
        sidebar.add(Box.createRigidArea(new Dimension(0, 20))); 
        sidebar.add(backToMenuButton);

        add(sidebar, BorderLayout.EAST);
    }

    private void clearSelection() {
        selectedSquare = null;
        legalMovesForSelected.clear();
    }

    private void makeNextMove() {
        nextMoveButton.setEnabled(false);
        undoButton.setEnabled(false);
        redoButton.setEnabled(false);
        thinking = true;
        clearSelection();

        new Thread(() -> {
            match.playOneMove();
            
            SwingUtilities.invokeLater(() -> {
                thinking = false;
                undoButton.setEnabled(true);
                redoButton.setEnabled(true);
                boardPanel.repaint();
                updateStatsArea();

                if (match.isGameOver()) {
                    statusLabel.setText("GAME OVER");
                    statsArea.append("\n" + match.getResult().toString());
                    nextMoveButton.setEnabled(false);
                } else {
                    statusLabel.setText("Turn: " + match.getState().getCurrentTurn());
                    nextMoveButton.setEnabled(true);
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
        
        public BoardPanel() {
            // Προσθέτουμε το MouseListener εδώ
            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    handleMouseClick(e.getX(), e.getY());
                }
            });
        }

        private void handleMouseClick(int mouseX, int mouseY) {
            if (thinking || match.isGameOver()) return;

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
                    boardPanel.repaint();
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
                    nextMoveButton.setEnabled(!match.isGameOver());
                    clearSelection();
                    updateStatsArea();
                    boardPanel.repaint();
                    
                    if (match.isGameOver()) {
                        statusLabel.setText("GAME OVER");
                    } else {
                        statusLabel.setText("Turn: " + match.getState().getCurrentTurn());
                    }
                } else {
                    // Αν κάναμε κλικ σε άλλο δικό μας κομμάτι, αλλάζουμε την επιλογή
                    Cell cell = match.getBoard().get(clickedSquare);
                    if (cell != null && cell.color == match.getState().getCurrentTurn()) {
                        selectedSquare = clickedSquare;
                        legalMovesForSelected = match.getState().getLegalMoves(selectedSquare);
                    } else {
                        clearSelection(); // Κλικ σε άκυρο σημείο, ακυρώνουμε την επιλογή
                    }
                    boardPanel.repaint();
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
}