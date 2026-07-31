package chess.model.pieces;

import chess.model.*;

public class Knight extends Piece {

    public Knight(PieceColor color, int row, int col) {
        super(color, row, col);
    }

    @Override
    public boolean isValidMove(Board board, int toRow, int toCol) {
        int rowDiff = Math.abs(toRow - getRow());
        int colDiff = Math.abs(toCol - getCol());

        // Knight moves in an L-shape: (2,1) or (1,2) — can jump over pieces
        if (!((rowDiff == 2 && colDiff == 1) || (rowDiff == 1 && colDiff == 2))) return false;
        return isDestinationFreeOrEnemy(board, toRow, toCol);
    }

    @Override
    public PieceType getType() { return PieceType.KNIGHT; }

    @Override
    public String getSymbol() {
        return getColor() == PieceColor.WHITE ? "\u2658" : "\u265E";
    }
}
