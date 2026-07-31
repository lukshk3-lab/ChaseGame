package chess.model;

import chess.model.pieces.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents the 8x8 chessboard.
 * ENCAPSULATION: the grid is private; all interactions go through public methods.
 * COMPOSITION: Board contains Piece objects.
 */
public class Board {

    private Piece[][] grid;
    private int[] enPassantTarget; // [row, col] of the en passant capture square, or null
    private List<Move> moveHistory;

    public Board() {
        grid = new Piece[8][8];
        moveHistory = new ArrayList<>();
        initializePieces();
    }

    // Deep-copy constructor used for check detection simulations
    public Board(Board other) {
        this.grid = new Piece[8][8];
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                this.grid[r][c] = other.grid[r][c]; // references are fine for simulation
            }
        }
        this.enPassantTarget = other.enPassantTarget;
        this.moveHistory = new ArrayList<>(other.moveHistory);
    }

    private void initializePieces() {
        // Black pieces (top rows)
        grid[0][0] = new Rook(PieceColor.BLACK, 0, 0);
        grid[0][1] = new Knight(PieceColor.BLACK, 0, 1);
        grid[0][2] = new Bishop(PieceColor.BLACK, 0, 2);
        grid[0][3] = new Queen(PieceColor.BLACK, 0, 3);
        grid[0][4] = new King(PieceColor.BLACK, 0, 4);
        grid[0][5] = new Bishop(PieceColor.BLACK, 0, 5);
        grid[0][6] = new Knight(PieceColor.BLACK, 0, 6);
        grid[0][7] = new Rook(PieceColor.BLACK, 0, 7);
        for (int c = 0; c < 8; c++) grid[1][c] = new Pawn(PieceColor.BLACK, 1, c);

        // White pieces (bottom rows)
        grid[7][0] = new Rook(PieceColor.WHITE, 7, 0);
        grid[7][1] = new Knight(PieceColor.WHITE, 7, 1);
        grid[7][2] = new Bishop(PieceColor.WHITE, 7, 2);
        grid[7][3] = new Queen(PieceColor.WHITE, 7, 3);
        grid[7][4] = new King(PieceColor.WHITE, 7, 4);
        grid[7][5] = new Bishop(PieceColor.WHITE, 7, 5);
        grid[7][6] = new Knight(PieceColor.WHITE, 7, 6);
        grid[7][7] = new Rook(PieceColor.WHITE, 7, 7);
        for (int c = 0; c < 8; c++) grid[6][c] = new Pawn(PieceColor.WHITE, 6, c);
    }

    public Piece getPiece(int row, int col) {
        if (!inBounds(row, col)) return null;
        return grid[row][col];
    }

    public void setPiece(int row, int col, Piece piece) {
        grid[row][col] = piece;
        if (piece != null) piece.setPosition(row, col);
    }

    public boolean inBounds(int row, int col) {
        return row >= 0 && row < 8 && col >= 0 && col < 8;
    }

    /**
     * Executes a validated move on the board. Handles special cases:
     * castling, en passant, pawn promotion.
     * Returns the Move object representing what happened.
     */
    public Move executeMove(int fromRow, int fromCol, int toRow, int toCol, PieceType promotionChoice) {
        Piece piece = grid[fromRow][fromCol];
        Piece captured = grid[toRow][toCol];
        boolean wasCastle = false;
        boolean wasEnPassant = false;

        // En passant capture
        if (piece.getType() == PieceType.PAWN && enPassantTarget != null
                && toRow == enPassantTarget[0] && toCol == enPassantTarget[1]) {
            int capturedPawnRow = fromRow; // the captured pawn is on the same row as the moving pawn
            captured = grid[capturedPawnRow][toCol];
            grid[capturedPawnRow][toCol] = null;
            wasEnPassant = true;
        }

        // Castling
        if (piece.getType() == PieceType.KING && Math.abs(toCol - fromCol) == 2) {
            boolean kingside = toCol > fromCol;
            int rookFromCol = kingside ? 7 : 0;
            int rookToCol   = kingside ? 5 : 3;
            Piece rook = grid[fromRow][rookFromCol];
            grid[fromRow][rookFromCol] = null;
            grid[fromRow][rookToCol] = rook;
            rook.setPosition(fromRow, rookToCol);
            rook.markMoved();
            wasCastle = true;
        }

        // Update en passant target for next move
        if (piece.getType() == PieceType.PAWN && Math.abs(toRow - fromRow) == 2) {
            int epRow = (fromRow + toRow) / 2;
            enPassantTarget = new int[]{epRow, toCol};
        } else {
            enPassantTarget = null;
        }

        // Move the piece
        grid[toRow][toCol] = piece;
        grid[fromRow][fromCol] = null;
        piece.setPosition(toRow, toCol);
        piece.markMoved();

        // Pawn promotion
        if (piece.getType() == PieceType.PAWN) {
            int promotionRow = (piece.getColor() == PieceColor.WHITE) ? 0 : 7;
            if (toRow == promotionRow) {
                PieceType choice = (promotionChoice != null) ? promotionChoice : PieceType.QUEEN;
                Piece promoted = createPromotedPiece(choice, piece.getColor(), toRow, toCol);
                grid[toRow][toCol] = promoted;
                Move m = new Move(piece, fromRow, fromCol, toRow, toCol, captured, wasCastle, wasEnPassant);
                m.setPromotionType(choice);
                moveHistory.add(m);
                return m;
            }
        }

        Move move = new Move(piece, fromRow, fromCol, toRow, toCol, captured, wasCastle, wasEnPassant);
        moveHistory.add(move);
        return move;
    }

    private Piece createPromotedPiece(PieceType type, PieceColor color, int row, int col) {
        return switch (type) {
            case QUEEN  -> new Queen(color, row, col);
            case ROOK   -> new Rook(color, row, col);
            case BISHOP -> new Bishop(color, row, col);
            case KNIGHT -> new Knight(color, row, col);
            default     -> new Queen(color, row, col);
        };
    }

    /**
     * Returns true if the given color's king is currently in check.
     */
    public boolean isInCheck(PieceColor color) {
        // Find the king
        int kingRow = -1, kingCol = -1;
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece p = grid[r][c];
                if (p != null && p.getColor() == color && p.getType() == PieceType.KING) {
                    kingRow = r; kingCol = c;
                }
            }
        }
        if (kingRow == -1) return false;

        // Check if any enemy piece can attack the king's square
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece p = grid[r][c];
                if (p != null && p.getColor() != color) {
                    if (p.isValidMove(this, kingRow, kingCol)) return true;
                }
            }
        }
        return false;
    }

    /**
     * Simulates a move and checks if the moving color's king would be in check.
     * Used for legal move validation.
     */
    public boolean wouldBeInCheckAfterMove(Piece piece, int toRow, int toCol) {
        // Simulate on a copy
        Board copy = new Board(this);
        copy.grid[piece.getRow()][piece.getCol()] = null;
        copy.grid[toRow][toCol] = piece;
        // Temporarily update position for simulation
        int origRow = piece.getRow(), origCol = piece.getCol();
        piece.setPosition(toRow, toCol);
        boolean inCheck = copy.isInCheck(piece.getColor());
        piece.setPosition(origRow, origCol);
        return inCheck;
    }

    /**
     * Checks if a specific move is fully legal (valid pattern + doesn't leave own king in check).
     */
    public boolean isLegalMove(int fromRow, int fromCol, int toRow, int toCol) {
        if (!inBounds(fromRow, fromCol) || !inBounds(toRow, toCol)) return false;
        Piece piece = grid[fromRow][fromCol];
        if (piece == null) return false;
        if (!piece.isValidMove(this, toRow, toCol)) return false;
        return !wouldBeInCheckAfterMove(piece, toRow, toCol);
    }

    /**
     * Returns true if the given color has no legal moves (checkmate or stalemate).
     */
    public boolean hasNoLegalMoves(PieceColor color) {
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Piece p = grid[r][c];
                if (p != null && p.getColor() == color) {
                    for (int tr = 0; tr < 8; tr++) {
                        for (int tc = 0; tc < 8; tc++) {
                            if (isLegalMove(r, c, tr, tc)) return false;
                        }
                    }
                }
            }
        }
        return true;
    }

    /**
     * Returns true if a pawn at the given position is eligible for promotion.
     */
    public boolean isPawnPromotion(int row, PieceColor color) {
        return (color == PieceColor.WHITE && row == 0) || (color == PieceColor.BLACK && row == 7);
    }

    public int[] getEnPassantTarget() { return enPassantTarget; }
    public List<Move> getMoveHistory() { return moveHistory; }
    public Piece[][] getGrid() { return grid; }
}
