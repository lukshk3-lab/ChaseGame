package chess.view;

import chess.model.PieceColor;
import chess.model.PieceType;

import javax.swing.*;
import java.awt.*;

/**
 * Dialog shown when a pawn reaches the last rank.
 * Player chooses which piece to promote to.
 */
public class PromotionDialog extends JDialog {

    private PieceType chosen = PieceType.QUEEN; // default

    public PromotionDialog(JFrame parent, PieceColor color) {
        super(parent, "Pawn Promotion", true);
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(45, 45, 45));

        JLabel label = new JLabel("Choose promotion piece:", SwingConstants.CENTER);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Arial", Font.BOLD, 15));
        label.setBorder(BorderFactory.createEmptyBorder(16, 20, 8, 20));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        buttons.setBackground(new Color(45, 45, 45));

        String[] symbols = color == PieceColor.WHITE
            ? new String[]{"\u2655", "\u2656", "\u2657", "\u2658"}
            : new String[]{"\u265B", "\u265C", "\u265D", "\u265E"};
        PieceType[] types = {PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT};
        String[] names = {"Queen", "Rook", "Bishop", "Knight"};

        for (int i = 0; i < 4; i++) {
            int idx = i;
            JButton btn = new JButton("<html><center>" + symbols[i] + "<br><small>" + names[i] + "</small></center></html>");
            btn.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 32));
            btn.setPreferredSize(new Dimension(88, 90));
            btn.setBackground(new Color(80, 70, 60));
            btn.setForeground(Color.WHITE);
            btn.setFocusPainted(false);
            btn.setBorder(BorderFactory.createLineBorder(new Color(160, 120, 80), 2));
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.addActionListener(e -> {
                chosen = types[idx];
                dispose();
            });
            buttons.add(btn);
        }

        getContentPane().setBackground(new Color(45, 45, 45));
        add(label, BorderLayout.NORTH);
        add(buttons, BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    public PieceType getChosenType() {
        return chosen;
    }
}
