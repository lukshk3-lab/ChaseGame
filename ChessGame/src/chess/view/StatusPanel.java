package chess.view;

import chess.model.GameState;
import chess.model.Player;
import chess.model.PieceColor;

import javax.swing.*;
import java.awt.*;

/**
 * Top status bar showing current turn, player names, and game messages.
 */
public class StatusPanel extends JPanel {

    private final JLabel turnLabel;
    private final JLabel statusLabel;
    private final JLabel whiteLabel;
    private final JLabel blackLabel;

    public StatusPanel() {
        setLayout(new BorderLayout(10, 0));
        setBackground(new Color(35, 35, 35));
        setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        whiteLabel = new JLabel("\u2654 Player 1", SwingConstants.LEFT);
        whiteLabel.setForeground(new Color(240, 220, 180));
        whiteLabel.setFont(new Font("Segoe UI Symbol", Font.BOLD, 15));

        blackLabel = new JLabel("Player 2 \u265A", SwingConstants.RIGHT);
        blackLabel.setForeground(new Color(180, 180, 180));
        blackLabel.setFont(new Font("Segoe UI Symbol", Font.BOLD, 15));

        turnLabel = new JLabel("White's Turn", SwingConstants.CENTER);
        turnLabel.setForeground(Color.WHITE);
        turnLabel.setFont(new Font("Arial", Font.BOLD, 16));

        statusLabel = new JLabel("", SwingConstants.CENTER);
        statusLabel.setForeground(new Color(255, 220, 60));
        statusLabel.setFont(new Font("Arial", Font.BOLD, 13));

        JPanel center = new JPanel(new GridLayout(2, 1, 0, 2));
        center.setOpaque(false);
        center.add(turnLabel);
        center.add(statusLabel);

        add(whiteLabel, BorderLayout.WEST);
        add(center, BorderLayout.CENTER);
        add(blackLabel, BorderLayout.EAST);
    }

    public void update(Player currentPlayer, Player whitePlayer, Player blackPlayer, GameState state) {
        whiteLabel.setText("\u2654 " + whitePlayer.getName());
        blackLabel.setText(blackPlayer.getName() + " \u265A");

        // Bold the active player
        if (currentPlayer.getColor() == PieceColor.WHITE) {
            whiteLabel.setForeground(new Color(255, 255, 200));
            blackLabel.setForeground(new Color(120, 120, 120));
        } else {
            whiteLabel.setForeground(new Color(120, 120, 120));
            blackLabel.setForeground(new Color(200, 200, 200));
        }

        String colorName = currentPlayer.getColor() == PieceColor.WHITE ? "White" : "Black";

        switch (state) {
            case PLAYING -> {
                turnLabel.setText(currentPlayer.getName() + "'s Turn  (" + colorName + ")");
                statusLabel.setText("");
            }
            case CHECK -> {
                turnLabel.setText(currentPlayer.getName() + "'s Turn  (" + colorName + ")");
                statusLabel.setText("⚠  CHECK!");
                statusLabel.setForeground(new Color(255, 100, 60));
            }
            case CHECKMATE -> {
                turnLabel.setText("CHECKMATE");
                statusLabel.setText("");
                statusLabel.setForeground(new Color(255, 220, 60));
            }
            case STALEMATE -> {
                turnLabel.setText("STALEMATE — Draw");
                statusLabel.setText("");
            }
            case RESIGNED -> {
                turnLabel.setText(currentPlayer.getName() + " resigned");
                statusLabel.setText("");
            }
        }
    }
}
