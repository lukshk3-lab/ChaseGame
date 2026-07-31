package chess.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a chess player.
 * Holds their name, color, and move history.
 */
public class Player {

    private final String name;
    private final PieceColor color;
    private final List<Move> moveHistory;

    public Player(String name, PieceColor color) {
        this.name = name;
        this.color = color;
        this.moveHistory = new ArrayList<>();
    }

    public void recordMove(Move move) {
        moveHistory.add(move);
    }

    public String getName() { return name; }
    public PieceColor getColor() { return color; }
    public List<Move> getMoveHistory() { return moveHistory; }

    @Override
    public String toString() {
        return name + " (" + color + ")";
    }
}
