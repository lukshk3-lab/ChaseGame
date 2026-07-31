package chess.model;

/**
 * Represents a single chess move.
 * Stores source, destination, the piece moved, and any captured piece.
 */
public class Move {

    private final Piece piece;
    private final int fromRow, fromCol;
    private final int toRow, toCol;
    private final Piece capturedPiece;
    private final boolean wasCastling;
    private final boolean wasEnPassant;
    private PieceType promotionType; // set if this move is a pawn promotion

    public Move(Piece piece, int fromRow, int fromCol, int toRow, int toCol, Piece capturedPiece) {
        this.piece = piece;
        this.fromRow = fromRow;
        this.fromCol = fromCol;
        this.toRow = toRow;
        this.toCol = toCol;
        this.capturedPiece = capturedPiece;
        this.wasCastling = false;
        this.wasEnPassant = false;
    }

    public Move(Piece piece, int fromRow, int fromCol, int toRow, int toCol,
                Piece capturedPiece, boolean wasCastling, boolean wasEnPassant) {
        this.piece = piece;
        this.fromRow = fromRow;
        this.fromCol = fromCol;
        this.toRow = toRow;
        this.toCol = toCol;
        this.capturedPiece = capturedPiece;
        this.wasCastling = wasCastling;
        this.wasEnPassant = wasEnPassant;
    }

    public Piece getPiece() { return piece; }
    public int getFromRow() { return fromRow; }
    public int getFromCol() { return fromCol; }
    public int getToRow() { return toRow; }
    public int getToCol() { return toCol; }
    public Piece getCapturedPiece() { return capturedPiece; }
    public boolean wasCastling() { return wasCastling; }
    public boolean wasEnPassant() { return wasEnPassant; }
    public PieceType getPromotionType() { return promotionType; }
    public void setPromotionType(PieceType t) { this.promotionType = t; }

    @Override
    public String toString() {
        char[] cols = {'a','b','c','d','e','f','g','h'};
        String from = "" + cols[fromCol] + (8 - fromRow);
        String to   = "" + cols[toCol]   + (8 - toRow);
        return piece.getSymbol() + " " + from + " → " + to
               + (capturedPiece != null ? " x" + capturedPiece.getSymbol() : "")
               + (wasCastling ? " (Castle)" : "")
               + (wasEnPassant ? " (En Passant)" : "")
               + (promotionType != null ? " =" + promotionType : "");
    }
}
