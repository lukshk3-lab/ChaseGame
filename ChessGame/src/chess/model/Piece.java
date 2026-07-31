package chess.model;

/**
 * Abstract base class for all chess pieces.
 * Demonstrates ABSTRACTION and serves as the root of the INHERITANCE hierarchy.
 */
public abstract class Piece {

    // ENCAPSULATION: fields are private, accessed only through getters
    private PieceColor color;
    private int row;
    private int col;
    private boolean hasMoved;

    public Piece(PieceColor color, int row, int col) {
        this.color = color;
        this.row = row;
        this.col = col;
        this.hasMoved = false;
    }

    /**
     * Abstract method — every subclass MUST define its own movement rules.
     * This is the core of POLYMORPHISM in this project.
     */
    public abstract boolean isValidMove(Board board, int toRow, int toCol);

    /**
     * Returns the piece type — used for display and logic checks.
     */
    public abstract PieceType getType();

    /**
     * Returns the Unicode chess symbol for GUI rendering.
     */
    public abstract String getSymbol();

    // Helper used by most pieces: is the destination empty or occupied by enemy?
    protected boolean isDestinationFreeOrEnemy(Board board, int toRow, int toCol) {
        Piece target = board.getPiece(toRow, toCol);
        return target == null || target.getColor() != this.color;
    }

    // Helper: is a path clear between current position and destination (exclusive)?
    protected boolean isPathClear(Board board, int toRow, int toCol) {
        int rowStep = Integer.signum(toRow - row);
        int colStep = Integer.signum(toCol - col);
        int r = row + rowStep;
        int c = col + colStep;
        while (r != toRow || c != toCol) {
            if (board.getPiece(r, c) != null) return false;
            r += rowStep;
            c += colStep;
        }
        return true;
    }

    // Getters and setters
    public PieceColor getColor() { return color; }
    public int getRow() { return row; }
    public int getCol() { return col; }
    public boolean hasMoved() { return hasMoved; }

    public void setPosition(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public void markMoved() {
        this.hasMoved = true;
    }
}
