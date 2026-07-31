package chess.model.pieces;

import chess.model.*;

public class Queen extends Piece {

    public Queen(PieceColor color, int row, int col) {
        super(color, row, col);
    }

    @Override
    public boolean isValidMove(Board board, int toRow, int toCol) {
        int rowDiff = Math.abs(toRow - getRow());
        int colDiff = Math.abs(toCol - getCol());

        // Queen moves like rook OR bishop
        boolean straightLine = (toRow == getRow() || toCol == getCol());
        boolean diagonal = (rowDiff == colDiff);

        if (!straightLine && !diagonal) return false;
        if (!isDestinationFreeOrEnemy(board, toRow, toCol)) return false;
        return isPathClear(board, toRow, toCol);
    }

    @Override
    public PieceType getType() { return PieceType.QUEEN; }

    @Override
    public String getSymbol() {
        return getColor() == PieceColor.WHITE ? "\u2655" : "\u265B";
    }
}
