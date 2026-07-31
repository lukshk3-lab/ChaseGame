package chess.model.pieces;

import chess.model.*;

public class Bishop extends Piece {

    public Bishop(PieceColor color, int row, int col) {
        super(color, row, col);
    }

    @Override
    public boolean isValidMove(Board board, int toRow, int toCol) {
        int rowDiff = Math.abs(toRow - getRow());
        int colDiff = Math.abs(toCol - getCol());

        // Bishop moves diagonally: row change must equal column change
        if (rowDiff != colDiff || rowDiff == 0) return false;
        if (!isDestinationFreeOrEnemy(board, toRow, toCol)) return false;
        return isPathClear(board, toRow, toCol);
    }

    @Override
    public PieceType getType() { return PieceType.BISHOP; }

    @Override
    public String getSymbol() {
        return getColor() == PieceColor.WHITE ? "\u2657" : "\u265D";
    }
}
