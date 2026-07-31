import chess.view.ChessFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Entry point for the Chess Game.
 * Sets the system look and feel and launches the GUI on the Event Dispatch Thread.
 */
public class Main {
    public static void main(String[] args) {
        // Use system look and feel for native appearance
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Fall back to default if unavailable
        }

        SwingUtilities.invokeLater(ChessFrame::new);
    }
}
