package chess.view;

import chess.model.Move;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Panel on the right side showing all moves played so far.
 */
public class MoveHistoryPanel extends JPanel {

    private final DefaultListModel<String> listModel;
    private final JList<String> moveList;

    public MoveHistoryPanel() {
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(200, 0));
        setBackground(new Color(40, 40, 40));

        JLabel title = new JLabel("Move History", SwingConstants.CENTER);
        title.setForeground(new Color(220, 200, 160));
        title.setFont(new Font("Arial", Font.BOLD, 14));
        title.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        add(title, BorderLayout.NORTH);

        listModel = new DefaultListModel<>();
        moveList = new JList<>(listModel);
        moveList.setBackground(new Color(55, 55, 55));
        moveList.setForeground(Color.WHITE);
        moveList.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 13));
        moveList.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 4));

        JScrollPane scroll = new JScrollPane(moveList);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(new Color(55, 55, 55));
        add(scroll, BorderLayout.CENTER);
    }

    public void refresh(List<Move> moves) {
        listModel.clear();
        for (int i = 0; i < moves.size(); i++) {
            String prefix = (i % 2 == 0)
                ? ((i / 2 + 1) + ". W: ")
                : "    B: ";
            listModel.addElement(prefix + moves.get(i).toString());
        }
        // Auto-scroll to the latest move
        if (!listModel.isEmpty()) {
            moveList.ensureIndexIsVisible(listModel.size() - 1);
        }
    }

    public void clear() {
        listModel.clear();
    }
}
