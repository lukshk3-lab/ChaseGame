package chess.view;

import chess.controller.GameController;
import chess.model.*;

import javax.swing.*;
import java.awt.*;

/**
 * Main application window.
 * Assembles the board, status bar, move history panel, and menu.
 * Implements GameListener to react to game events.
 */
public class ChessFrame extends JFrame implements GameController.GameListener {

    private GameController controller;
    private BoardPanel boardPanel;
    private StatusPanel statusPanel;
    private MoveHistoryPanel historyPanel;

    public ChessFrame() {
        setTitle("Chess Game — OOP Project");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        getContentPane().setBackground(new Color(30, 30, 30));

        // Start with new game dialog
        NewGameDialog dialog = new NewGameDialog(this);
        dialog.setVisible(true);

        String whiteName = dialog.isConfirmed() ? dialog.getWhiteName() : "Player 1";
        String blackName = dialog.isConfirmed() ? dialog.getBlackName() : "Player 2";

        controller = new GameController(whiteName, blackName);
        controller.setListener(this);

        buildUI();
        buildMenu();

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void buildUI() {
        setLayout(new BorderLayout(0, 0));

        statusPanel = new StatusPanel();
        add(statusPanel, BorderLayout.NORTH);

        boardPanel = new BoardPanel(controller);
        JPanel boardWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
        boardWrapper.setBackground(new Color(30, 30, 30));
        boardWrapper.add(boardPanel);
        add(boardWrapper, BorderLayout.CENTER);

        historyPanel = new MoveHistoryPanel();
        add(historyPanel, BorderLayout.EAST);

        statusPanel.update(controller.getCurrentPlayer(),
            controller.getWhitePlayer(), controller.getBlackPlayer(),
            controller.getGameState());
    }

    private void buildMenu() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(new Color(50, 50, 50));

        JMenu gameMenu = new JMenu("Game");
        gameMenu.setForeground(Color.WHITE);
        gameMenu.setFont(new Font("Arial", Font.PLAIN, 13));

        JMenuItem newGame = new JMenuItem("New Game");
        newGame.addActionListener(e -> startNewGame());
        styleMenuItem(newGame);

        JMenuItem flip = new JMenuItem("Flip Board");
        flip.addActionListener(e -> { boardPanel.flipBoard(); });
        styleMenuItem(flip);

        JMenuItem resign = new JMenuItem("Resign");
        resign.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                controller.getCurrentPlayer().getName() + " resigns. Are you sure?",
                "Resign", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) controller.resign();
        });
        styleMenuItem(resign);

        JMenuItem exit = new JMenuItem("Exit");
        exit.addActionListener(e -> System.exit(0));
        styleMenuItem(exit);

        gameMenu.add(newGame);
        gameMenu.addSeparator();
        gameMenu.add(flip);
        gameMenu.addSeparator();
        gameMenu.add(resign);
        gameMenu.addSeparator();
        gameMenu.add(exit);

        JMenu helpMenu = new JMenu("Help");
        helpMenu.setForeground(Color.WHITE);
        helpMenu.setFont(new Font("Arial", Font.PLAIN, 13));

        JMenuItem howTo = new JMenuItem("How to Play");
        howTo.addActionListener(e -> showHelp());
        styleMenuItem(howTo);

        JMenuItem about = new JMenuItem("About");
        about.addActionListener(e -> JOptionPane.showMessageDialog(this,
            "Chess Game\nOOP Project — Java Swing\nMehran University of Engineering and Technology\n\nDeveloped by: Luksh",
            "About", JOptionPane.INFORMATION_MESSAGE));
        styleMenuItem(about);

        helpMenu.add(howTo);
        helpMenu.add(about);

        menuBar.add(gameMenu);
        menuBar.add(helpMenu);
        setJMenuBar(menuBar);
    }

    private void styleMenuItem(JMenuItem item) {
        item.setBackground(new Color(55, 55, 55));
        item.setForeground(Color.WHITE);
        item.setFont(new Font("Arial", Font.PLAIN, 13));
    }

    private void startNewGame() {
        NewGameDialog dialog = new NewGameDialog(this);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            controller.newGame(dialog.getWhiteName(), dialog.getBlackName());
            historyPanel.clear();
            statusPanel.update(controller.getCurrentPlayer(),
                controller.getWhitePlayer(), controller.getBlackPlayer(),
                controller.getGameState());
        }
    }

    private void showHelp() {
        JOptionPane.showMessageDialog(this,
            "HOW TO PLAY\n\n" +
            "• Click a piece to select it (green highlight shows legal moves)\n" +
            "• Click a highlighted square to move the piece\n" +
            "• Red ring around a square means you can capture that piece\n" +
            "• Yellow squares show the last move made\n" +
            "• A flashing red king means CHECK\n\n" +
            "SPECIAL MOVES\n" +
            "• Castling: Click king, then move it 2 squares left or right\n" +
            "• En Passant: Pawn capture shown automatically when available\n" +
            "• Promotion: When your pawn reaches the last rank, a dialog appears\n\n" +
            "MENU\n" +
            "• Game → New Game to start fresh\n" +
            "• Game → Flip Board to view from black's side\n" +
            "• Game → Resign to concede the game",
            "How to Play", JOptionPane.INFORMATION_MESSAGE);
    }

    // --- GameListener callbacks ---

    @Override
    public void onBoardChanged() {
        boardPanel.repaint();
        statusPanel.update(controller.getCurrentPlayer(),
            controller.getWhitePlayer(), controller.getBlackPlayer(),
            controller.getGameState());
    }

    @Override
    public void onGameStateChanged(GameState state, Player winner) {
        statusPanel.update(controller.getCurrentPlayer(),
            controller.getWhitePlayer(), controller.getBlackPlayer(), state);
        boardPanel.repaint();

        SwingUtilities.invokeLater(() -> {
            String msg = switch (state) {
                case CHECKMATE -> "CHECKMATE!\n" + winner.getName() + " wins!";
                case STALEMATE -> "STALEMATE!\nThe game is a draw.";
                case RESIGNED  -> winner.getName() + " wins by resignation!";
                default -> null;
            };
            if (msg != null) {
                int choice = JOptionPane.showOptionDialog(this, msg, "Game Over",
                    JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE, null,
                    new Object[]{"New Game", "Exit"}, "New Game");
                if (choice == 0) startNewGame();
                else if (choice == 1) System.exit(0);
            }
        });
    }

    @Override
    public void onPromotionRequired(int toRow, int toCol, PieceColor color) {
        PromotionDialog dialog = new PromotionDialog(this, color);
        dialog.setVisible(true);
        PieceType chosen = dialog.getChosenType();
        controller.completeMove(toRow, toCol, chosen);
    }

    @Override
    public void onMoveRecorded(Move move) {
        historyPanel.refresh(controller.getBoard().getMoveHistory());
    }
}
