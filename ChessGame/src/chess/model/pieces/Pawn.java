package chess.model.pieces;

import chess.model.*;

public class Pawn extends Piece {

    public Pawn(PieceColor color, int row, int col) {
        super(color, row, col);
    }

    @Override
    public boolean isValidMove(Board board, int toRow, int toCol) {
        // White moves up (decreasing row index), Black moves down (increasing)
        int direction = (getColor() == PieceColor.WHITE) ? -1 : 1;
        int startRow   = (getColor() == PieceColor.WHITE) ? 6 : 1;

        int rowDiff = toRow - getRow();
        int colDiff = Math.abs(toCol - getCol());

        // One square forward into empty square
        if (colDiff == 0 && rowDiff == direction) {
            return board.getPiece(toRow, toCol) == null;
        }

        // Two squares forward from starting position
        if (colDiff == 0 && rowDiff == 2 * direction && getRow() == startRow) {
            return board.getPiece(toRow, toCol) == null
                && board.getPiece(getRow() + direction, toCol) == null;
        }

        // Diagonal capture
        if (colDiff == 1 && rowDiff == direction) {
            Piece target = board.getPiece(toRow, toCol);
            if (target != null && target.getColor() != getColor()) return true;

            // En passant
            if (board.getEnPassantTarget() != null) {
                int[] ep = board.getEnPassantTarget();
                if (ep[0] == toRow && ep[1] == toCol) return true;
            }
        }

        return false;
    }

    @Override
    public PieceType getType() { return PieceType.PAWN; }

    @Override
    public String getSymbol() {
        return getColor() == PieceColor.WHITE ? "\u2659" : "\u265F";
    }
}
