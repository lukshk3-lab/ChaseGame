package chess.model.pieces;

import chess.model.*;

public class Rook extends Piece {

    public Rook(PieceColor color, int row, int col) {
        super(color, row, col);
    }

    @Override
    public boolean isValidMove(Board board, int toRow, int toCol) {
        // Rook moves along rows or columns only
        if (toRow != getRow() && toCol != getCol()) return false;
        if (!isDestinationFreeOrEnemy(board, toRow, toCol)) return false;
        return isPathClear(board, toRow, toCol);
    }

    @Override
    public PieceType getType() { return PieceType.ROOK; }

    @Override
    public String getSymbol() {
        return getColor() == PieceColor.WHITE ? "\u2656" : "\u265C";
    }
}
