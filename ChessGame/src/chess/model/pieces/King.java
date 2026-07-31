package chess.model.pieces;

import chess.model.*;

public class King extends Piece {

    public King(PieceColor color, int row, int col) {
        super(color, row, col);
    }

    @Override
    public boolean isValidMove(Board board, int toRow, int toCol) {
        int rowDiff = Math.abs(toRow - getRow());
        int colDiff = Math.abs(toCol - getCol());

        // Normal king move: one square in any direction
        if (rowDiff <= 1 && colDiff <= 1 && (rowDiff + colDiff > 0)) {
            return isDestinationFreeOrEnemy(board, toRow, toCol);
        }

        // Castling: king moves two squares horizontally
        if (!hasMoved() && rowDiff == 0 && colDiff == 2) {
            return canCastle(board, toCol);
        }

        return false;
    }

    private boolean canCastle(Board board, int toCol) {
        int row = getRow();
        // Kingside castling (toCol = 6), queenside (toCol = 2)
        int rookCol = (toCol == 6) ? 7 : 0;

        Piece rook = board.getPiece(row, rookCol);
        if (rook == null || rook.getType() != PieceType.ROOK || rook.hasMoved()) return false;

        // Check path is clear between king and rook
        int step = (toCol == 6) ? 1 : -1;
        for (int c = getCol() + step; c != rookCol; c += step) {
            if (board.getPiece(row, c) != null) return false;
        }

        // King must not be in check, pass through check, or land in check
        if (board.isInCheck(getColor())) return false;
        int midCol = getCol() + step;
        if (board.wouldBeInCheckAfterMove(this, row, midCol)) return false;
        if (board.wouldBeInCheckAfterMove(this, row, toCol)) return false;

        return true;
    }

    @Override
    public PieceType getType() { return PieceType.KING; }

    @Override
    public String getSymbol() {
        return getColor() == PieceColor.WHITE ? "\u2654" : "\u265A";
    }
}
