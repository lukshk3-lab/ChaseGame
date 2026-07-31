package chess.view;

import chess.controller.GameController;
import chess.model.Piece;
import chess.model.PieceColor;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * The visual chess board. Draws squares, pieces, selection highlights, and legal move dots.
 */
public class BoardPanel extends JPanel {

    private static final int SQUARE_SIZE = 80;

    // Colors
    private static final Color LIGHT_SQUARE  = new Color(240, 217, 181);
    private static final Color DARK_SQUARE   = new Color(181, 136, 99);
    private static final Color SELECTED      = new Color(106, 168, 79, 200);
    private static final Color LEGAL_MOVE    = new Color(20, 85, 30, 140);
    private static final Color LEGAL_CAPTURE = new Color(204, 34, 34, 160);
    private static final Color CHECK_KING    = new Color(255, 0, 0, 120);
    private static final Color LAST_MOVE     = new Color(255, 255, 0, 80);
    private static final Color LABEL_COLOR   = new Color(120, 80, 40);

    private final GameController controller;
    private boolean flipped = false; // board can be flipped for black's perspective

    public BoardPanel(GameController controller) {
        this.controller = controller;
        setPreferredSize(new Dimension(SQUARE_SIZE * 8 + 24, SQUARE_SIZE * 8 + 24));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // Account for label offset (20px left and bottom)
                int col = (e.getX() - 20) / SQUARE_SIZE;
                int row = (e.getY() - 4) / SQUARE_SIZE;
                if (flipped) { row = 7 - row; col = 7 - col; }
                if (row >= 0 && row < 8 && col >= 0 && col < 8) {
                    controller.handleSquareClick(row, col);
                }
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int offsetX = 20; // left label space
        int offsetY = 4;  // top padding

        // Draw squares
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                int drawRow = flipped ? 7 - row : row;
                int drawCol = flipped ? 7 - col : col;
                int x = offsetX + drawCol * SQUARE_SIZE;
                int y = offsetY + drawRow * SQUARE_SIZE;

                // Base square color
                boolean isLight = (row + col) % 2 == 0;
                g2.setColor(isLight ? LIGHT_SQUARE : DARK_SQUARE);
                g2.fillRect(x, y, SQUARE_SIZE, SQUARE_SIZE);

                // Last move highlight
                if (isLastMove(row, col)) {
                    g2.setColor(LAST_MOVE);
                    g2.fillRect(x, y, SQUARE_SIZE, SQUARE_SIZE);
                }

                // Selected piece highlight
                if (controller.isSelected(row, col)) {
                    g2.setColor(SELECTED);
                    g2.fillRect(x, y, SQUARE_SIZE, SQUARE_SIZE);
                }

                // King in check highlight
                if (isKingInCheck(row, col)) {
                    g2.setColor(CHECK_KING);
                    g2.fillRect(x, y, SQUARE_SIZE, SQUARE_SIZE);
                }

                // Legal move indicators
                if (controller.isHighlightedMove(row, col)) {
                    Piece target = controller.getBoard().getPiece(row, col);
                    if (target != null) {
                        // Capture: draw a ring around the square
                        g2.setColor(LEGAL_CAPTURE);
                        g2.setStroke(new BasicStroke(5));
                        g2.drawRect(x + 3, y + 3, SQUARE_SIZE - 6, SQUARE_SIZE - 6);
                        g2.setStroke(new BasicStroke(1));
                    } else {
                        // Empty: draw a small dot
                        g2.setColor(LEGAL_MOVE);
                        int dotSize = SQUARE_SIZE / 3;
                        int dotX = x + (SQUARE_SIZE - dotSize) / 2;
                        int dotY = y + (SQUARE_SIZE - dotSize) / 2;
                        g2.fillOval(dotX, dotY, dotSize, dotSize);
                    }
                }

                // Draw piece
                Piece piece = controller.getBoard().getPiece(row, col);
                if (piece != null) {
                    drawPiece(g2, piece, x, y);
                }
            }
        }

        // Draw rank labels (1-8)
        g2.setFont(new Font("Arial", Font.BOLD, 13));
        for (int row = 0; row < 8; row++) {
            int drawRow = flipped ? 7 - row : row;
            int label = 8 - row;
            g2.setColor(LABEL_COLOR);
            g2.drawString(String.valueOf(label), 4, offsetY + drawRow * SQUARE_SIZE + SQUARE_SIZE / 2 + 5);
        }

        // Draw file labels (a-h)
        for (int col = 0; col < 8; col++) {
            int drawCol = flipped ? 7 - col : col;
            char label = (char) ('a' + col);
            g2.setColor(LABEL_COLOR);
            g2.drawString(String.valueOf(label),
                offsetX + drawCol * SQUARE_SIZE + SQUARE_SIZE / 2 - 4,
                offsetY + 8 * SQUARE_SIZE + 18);
        }
    }

    private void drawPiece(Graphics2D g2, Piece piece, int x, int y) {
        // Draw symbol with a shadow for depth
        String symbol = piece.getSymbol();
        Font pieceFont = new Font("Segoe UI Symbol", Font.PLAIN, 54);
        g2.setFont(pieceFont);

        FontMetrics fm = g2.getFontMetrics();
        int textX = x + (SQUARE_SIZE - fm.stringWidth(symbol)) / 2;
        int textY = y + (SQUARE_SIZE - fm.getHeight()) / 2 + fm.getAscent();

        // Shadow
        g2.setColor(new Color(0, 0, 0, 60));
        g2.drawString(symbol, textX + 2, textY + 2);

        // Piece color
        g2.setColor(piece.getColor() == PieceColor.WHITE
            ? new Color(255, 255, 255)
            : new Color(30, 30, 30));
        g2.drawString(symbol, textX, textY);
    }

    private boolean isLastMove(int row, int col) {
        var history = controller.getBoard().getMoveHistory();
        if (history.isEmpty()) return false;
        var last = history.get(history.size() - 1);
        return (row == last.getFromRow() && col == last.getFromCol())
            || (row == last.getToRow() && col == last.getToCol());
    }

    private boolean isKingInCheck(int row, int col) {
        Piece p = controller.getBoard().getPiece(row, col);
        if (p == null) return false;
        if (p.getType() != chess.model.PieceType.KING) return false;
        if (p.getColor() != controller.getCurrentPlayer().getColor()) return false;
        return controller.getBoard().isInCheck(p.getColor());
    }

    public void flipBoard() {
        flipped = !flipped;
        repaint();
    }

    public boolean isFlipped() { return flipped; }
}
