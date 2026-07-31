package chess.view;

import javax.swing.*;
import java.awt.*;

/**
 * Dialog for entering player names when starting a new game.
 */
public class NewGameDialog extends JDialog {

    private JTextField whiteField;
    private JTextField blackField;
    private boolean confirmed = false;

    public NewGameDialog(JFrame parent) {
        super(parent, "New Game", true);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(45, 45, 45));

        JLabel title = new JLabel("Chess Game", SwingConstants.CENTER);
        title.setForeground(new Color(220, 200, 160));
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(new Color(45, 45, 45));
        form.setBorder(BorderFactory.createEmptyBorder(0, 30, 0, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel wLabel = makeLabel("\u2654  White Player:");
        JLabel bLabel = makeLabel("\u265A  Black Player:");

        whiteField = makeField("Player 1");
        blackField = makeField("Player 2");

        gbc.gridx = 0; gbc.gridy = 0; form.add(wLabel, gbc);
        gbc.gridx = 1; form.add(whiteField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; form.add(bLabel, gbc);
        gbc.gridx = 1; form.add(blackField, gbc);

        JButton startBtn = new JButton("Start Game");
        startBtn.setBackground(new Color(80, 130, 80));
        startBtn.setForeground(Color.WHITE);
        startBtn.setFont(new Font("Arial", Font.BOLD, 14));
        startBtn.setFocusPainted(false);
        startBtn.setBorder(BorderFactory.createEmptyBorder(10, 24, 10, 24));
        startBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        startBtn.addActionListener(e -> {
            confirmed = true;
            dispose();
        });

        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(new Color(45, 45, 45));
        btnPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 20, 0));
        btnPanel.add(startBtn);

        add(title, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);

        pack();
        setMinimumSize(new Dimension(360, 240));
        setLocationRelativeTo(parent);
        setResizable(false);

        // Press Enter to start
        getRootPane().setDefaultButton(startBtn);
    }

    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(new Color(200, 200, 200));
        l.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 14));
        return l;
    }

    private JTextField makeField(String placeholder) {
        JTextField f = new JTextField(placeholder, 14);
        f.setBackground(new Color(65, 65, 65));
        f.setForeground(Color.WHITE);
        f.setCaretColor(Color.WHITE);
        f.setFont(new Font("Arial", Font.PLAIN, 14));
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(100, 100, 100)),
            BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));
        f.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) { f.selectAll(); }
        });
        return f;
    }

    public boolean isConfirmed() { return confirmed; }
    public String getWhiteName() { return whiteField.getText().trim().isEmpty() ? "Player 1" : whiteField.getText().trim(); }
    public String getBlackName() { return blackField.getText().trim().isEmpty() ? "Player 2" : blackField.getText().trim(); }
}
