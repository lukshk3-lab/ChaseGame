package chess.controller;

import chess.model.*;
import chess.model.pieces.*;

/**
 * Game controller — manages the turn loop, state transitions, and game logic.
 * Sits between the Board (model) and the GUI (view).
 */
public class GameController {

    private Board board;
    private Player whitePlayer;
    private Player blackPlayer;
    private Player currentPlayer;
    private GameState gameState;

    private int selectedRow = -1;
    private int selectedCol = -1;
    private boolean pieceSelected = false;

    // Listeners so the GUI can react to state changes
    public interface GameListener {
        void onBoardChanged();
        void onGameStateChanged(GameState state, Player winner);
        void onPromotionRequired(int row, int col, PieceColor color);
        void onMoveRecorded(Move move);
    }

    private GameListener listener;

    public GameController(String whiteName, String blackName) {
        this.board = new Board();
        this.whitePlayer = new Player(whiteName, PieceColor.WHITE);
        this.blackPlayer = new Player(blackName, PieceColor.BLACK);
        this.currentPlayer = whitePlayer; // white always starts
        this.gameState = GameState.PLAYING;
    }

    public void setListener(GameListener listener) {
        this.listener = listener;
    }

    /**
     * Called when the player clicks a square on the board.
     * First click selects a piece, second click attempts to move it.
     */
    public void handleSquareClick(int row, int col) {
        if (gameState == GameState.CHECKMATE || gameState == GameState.STALEMATE
                || gameState == GameState.RESIGNED) return;

        if (!pieceSelected) {
            // First click: try to select a piece
            Piece piece = board.getPiece(row, col);
            if (piece != null && piece.getColor() == currentPlayer.getColor()) {
                selectedRow = row;
                selectedCol = col;
                pieceSelected = true;
                if (listener != null) listener.onBoardChanged();
            }
        } else {
            // Second click: try to move selected piece to this square
            if (row == selectedRow && col == selectedCol) {
                // Clicked same square: deselect
                deselect();
                return;
            }

            // Allow re-selecting another own piece
            Piece clicked = board.getPiece(row, col);
            if (clicked != null && clicked.getColor() == currentPlayer.getColor()) {
                selectedRow = row;
                selectedCol = col;
                if (listener != null) listener.onBoardChanged();
                return;
            }

            if (board.isLegalMove(selectedRow, selectedCol, row, col)) {
                // Check for pawn promotion before executing
                Piece moving = board.getPiece(selectedRow, selectedCol);
                boolean isPromotion = moving.getType() == PieceType.PAWN
                        && board.isPawnPromotion(row, moving.getColor());

                if (isPromotion) {
                    // Store selection and ask GUI for promotion choice
                    if (listener != null) listener.onPromotionRequired(row, col, moving.getColor());
                    // Move will be completed in completeMove() after GUI responds
                } else {
                    completeMove(row, col, null);
                }
            } else {
                deselect();
            }
        }
    }

    /**
     * Completes a move after any promotion choice is resolved.
     */
    public void completeMove(int toRow, int toCol, PieceType promotionChoice) {
        Move move = board.executeMove(selectedRow, selectedCol, toRow, toCol, promotionChoice);
        currentPlayer.recordMove(move);
        if (listener != null) listener.onMoveRecorded(move);

        deselect();
        switchTurn();
        updateGameState();

        if (listener != null) listener.onBoardChanged();
    }

    private void switchTurn() {
        currentPlayer = (currentPlayer == whitePlayer) ? blackPlayer : whitePlayer;
    }

    private void updateGameState() {
        PieceColor color = currentPlayer.getColor();
        boolean inCheck = board.isInCheck(color);
        boolean noMoves = board.hasNoLegalMoves(color);

        if (inCheck && noMoves) {
            gameState = GameState.CHECKMATE;
            Player winner = (currentPlayer == whitePlayer) ? blackPlayer : whitePlayer;
            if (listener != null) listener.onGameStateChanged(GameState.CHECKMATE, winner);
        } else if (!inCheck && noMoves) {
            gameState = GameState.STALEMATE;
            if (listener != null) listener.onGameStateChanged(GameState.STALEMATE, null);
        } else if (inCheck) {
            gameState = GameState.CHECK;
            if (listener != null) listener.onGameStateChanged(GameState.CHECK, null);
        } else {
            gameState = GameState.PLAYING;
        }
    }

    public void resign() {
        if (gameState == GameState.PLAYING || gameState == GameState.CHECK) {
            gameState = GameState.RESIGNED;
            Player winner = (currentPlayer == whitePlayer) ? blackPlayer : whitePlayer;
            if (listener != null) listener.onGameStateChanged(GameState.RESIGNED, winner);
        }
    }

    public void newGame(String whiteName, String blackName) {
        this.board = new Board();
        this.whitePlayer = new Player(whiteName, PieceColor.WHITE);
        this.blackPlayer = new Player(blackName, PieceColor.BLACK);
        this.currentPlayer = whitePlayer;
        this.gameState = GameState.PLAYING;
        deselect();
        if (listener != null) {
            listener.onBoardChanged();
            listener.onGameStateChanged(GameState.PLAYING, null);
        }
    }

    private void deselect() {
        selectedRow = -1;
        selectedCol = -1;
        pieceSelected = false;
    }

    /**
     * Returns true if the given square is a legal destination for the currently selected piece.
     * Used by the GUI to highlight valid moves.
     */
    public boolean isHighlightedMove(int row, int col) {
        if (!pieceSelected) return false;
        return board.isLegalMove(selectedRow, selectedCol, row, col);
    }

    public boolean isSelected(int row, int col) {
        return pieceSelected && row == selectedRow && col == selectedCol;
    }

    // Getters
    public Board getBoard() { return board; }
    public Player getCurrentPlayer() { return currentPlayer; }
    public Player getWhitePlayer() { return whitePlayer; }
    public Player getBlackPlayer() { return blackPlayer; }
    public GameState getGameState() { return gameState; }
    public boolean isPieceSelected() { return pieceSelected; }
    public int getSelectedRow() { return selectedRow; }
    public int getSelectedCol() { return selectedCol; }
}
