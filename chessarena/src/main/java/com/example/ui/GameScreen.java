package com.example.ui;

import com.example.core.MatchHistory;
import com.example.match.ChessMatch;

import javax.swing.*;
import java.awt.*;

/** Το παράθυρο της παρτίδας: κουμπιά, κατάσταση, ιστορικό. */
public class GameScreen extends JFrame {
    private final ChessMatch match;
    private final BoardPanel boardPanel;
    private final JButton aiButton = button("AI MOVE");
    private final JButton undoButton = button("UNDO LAST MOVE");
    private final JButton redoButton = button("REDO MOVE");
    private final JLabel statusLabel = new JLabel("Game started.");
    private final JTextArea statsArea = new JTextArea(15, 25);

    public GameScreen(ChessMatch match) {
        this.match = match;
        setTitle("ChessArena - Match");
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        boardPanel = new BoardPanel(match, () -> refresh(""));
        add(boardPanel, BorderLayout.CENTER);
        add(createSidebar(), BorderLayout.EAST);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(300, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 14));
        statsArea.setEditable(false);
        statsArea.setFont(new Font("Monospaced", Font.PLAIN, 12));

        aiButton.addActionListener(e -> playAIMove());
        undoButton.addActionListener(e -> {
            match.undoLastMove();
            boardPanel.clearSelection();
            refresh(" (Undone)");
        });
        redoButton.addActionListener(e -> {
            if (match.redoMove() == null) return;
            boardPanel.clearSelection();
            refresh("");
        });
        JButton menuButton = button("BACK TO MENU");
        menuButton.setBackground(new Color(255, 182, 193));
        menuButton.addActionListener(e -> {
            dispose();
            new MainMenu().setVisible(true);
        });

        sidebar.add(statusLabel);
        sidebar.add(Box.createRigidArea(new Dimension(0, 15)));
        sidebar.add(new JScrollPane(statsArea));
        for (JButton b : new JButton[]{aiButton, undoButton, redoButton, menuButton}) {
            sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
            sidebar.add(b);
        }
        return sidebar;
    }

    private static JButton button(String text) {
        JButton button = new JButton(text);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(250, 40));
        return button;
    }

    private void playAIMove() {
        setThinking(true);
        boardPanel.clearSelection();
        new Thread(() -> {
            match.playOneMove();
            SwingUtilities.invokeLater(() -> {
                setThinking(false);
                refresh("");
            });
        }).start();
    }

    private void setThinking(boolean thinking) {
        aiButton.setEnabled(!thinking);
        undoButton.setEnabled(!thinking);
        redoButton.setEnabled(!thinking);
        boardPanel.setLocked(thinking);
    }

    private void refresh(String note) {
        boardPanel.repaint();
        updateStatsArea();
        boolean over = match.isGameOver();
        statusLabel.setText(over ? "GAME OVER" : "Turn: " + match.getState().getCurrentTurn() + note);
        if (over) statsArea.append("\n" + match.getResult());
        aiButton.setEnabled(!over);
    }

    private void updateStatsArea() {
        statsArea.setText("");
        int count = 1;
        for (MatchHistory.HistoryEntry entry : match.getHistory().getAll()) {
            String prefix = (count <= match.getCurrentViewIndex()) ? "▶ " : "  ";
            statsArea.append(prefix + count + ". " + entry.notation
                    + " | Time: " + entry.timeTakenMs + "ms"
                    + " | Mem: " + (entry.memoryUsedBytes / 1024) + " KB\n");
            count++;
        }
    }
}
