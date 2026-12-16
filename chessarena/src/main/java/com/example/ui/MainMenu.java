package com.example.ui;

import com.example.ai.AIConfig;
import com.example.match.ChessMatch;
import com.example.match.MatchConfig;

import javax.swing.*;
import java.awt.*;

public class MainMenu extends JFrame {

    private JComboBox<AIConfig.Algorithm> whiteAlgoBox, blackAlgoBox;
    private JComboBox<Integer> whiteDepthBox, blackDepthBox;

    public MainMenu() {
        setTitle("ChessArena - Main Menu");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(4, 2, 10, 10));

        // Λευκός
        add(new JLabel("White Algorithm:"));
        whiteAlgoBox = new JComboBox<>(AIConfig.Algorithm.values());
        add(whiteAlgoBox);

        add(new JLabel("White Depth:"));
        whiteDepthBox = new JComboBox<>(new Integer[]{1, 2, 3, 4});
        whiteDepthBox.setSelectedItem(2);
        add(whiteDepthBox);

        // Μαύρος
        add(new JLabel("Black Algorithm:"));
        blackAlgoBox = new JComboBox<>(AIConfig.Algorithm.values());
        add(blackAlgoBox);

        add(new JLabel("Black Depth:"));
        blackDepthBox = new JComboBox<>(new Integer[]{1, 2, 3, 4});
        blackDepthBox.setSelectedItem(2);
        add(blackDepthBox);

        // Κουμπί Εκκίνησης
        JButton startButton = new JButton("START GAME");
        startButton.addActionListener(e -> startGame());
        
        // Προσθέτουμε το κουμπί στο κάτω μέρος
        setLayout(new BorderLayout());
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        formPanel.add(new JLabel("White Algorithm:"));
        formPanel.add(whiteAlgoBox);
        formPanel.add(new JLabel("White Depth:"));
        formPanel.add(whiteDepthBox);
        formPanel.add(new JLabel("Black Algorithm:"));
        formPanel.add(blackAlgoBox);
        formPanel.add(new JLabel("Black Depth:"));
        formPanel.add(blackDepthBox);
        
        add(formPanel, BorderLayout.CENTER);
        add(startButton, BorderLayout.SOUTH);
    }

    private void startGame() {
        AIConfig whiteConfig = new AIConfig(
            (AIConfig.Algorithm) whiteAlgoBox.getSelectedItem(),
            (Integer) whiteDepthBox.getSelectedItem(),
            5000L
        );

        AIConfig blackConfig = new AIConfig(
            (AIConfig.Algorithm) blackAlgoBox.getSelectedItem(),
            (Integer) blackDepthBox.getSelectedItem(),
            5000L
        );

        MatchConfig config = new MatchConfig(whiteConfig, blackConfig, 200, false);
        ChessMatch match = new ChessMatch(config);

        // Ανοίγουμε το παράθυρο του παιχνιδιού και κλείνουμε το μενού
        GameScreen gameScreen = new GameScreen(match);
        gameScreen.setVisible(true);
        this.dispose(); 
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainMenu menu = new MainMenu();
            menu.setVisible(true);
        });
    }
}