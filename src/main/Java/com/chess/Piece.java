package com.chess;

import javafx.scene.text.Font;
import javafx.scene.text.Text;

public class Piece extends Text {

    public enum Color { WHITE, BLACK }
    public enum Type { PAWN, ROOK, KNIGHT, BISHOP, QUEEN, KING }

    private Piece.Color color;
    private Piece.Type type;
    private Tile currentTile;
    private ChessBoard board;

    public Piece(Type type, Color color, ChessBoard board, Tile tile) {
        super(getSymbol(type, color));
        this.type = type;
        this.color = color;
        this.board = board;
        this.currentTile = tile;

        setFont(Font.font(48));
        tile.setPiece(this);

        setOnMouseClicked(e -> {
            if (board.getCurrentTurn() == color) {
                board.selectPiece(this);
            }
            e.consume();
        });
    }

    private static String getSymbol(Type type, Color color) {
        switch(type) {
            case PAWN: return color == Color.WHITE ? "♙" : "♟";
            case ROOK: return color == Color.WHITE ? "♖" : "♜";
            case KNIGHT: return color == Color.WHITE ? "♘" : "♞";
            case BISHOP: return color == Color.WHITE ? "♗" : "♝";
            case QUEEN: return color == Color.WHITE ? "♕" : "♛";
            case KING: return color == Color.WHITE ? "♔" : "♚";
        }
        return "";
    }

    public Color getColor() { return color; }
    public Type getType() { return type; }
    public Tile getTile() { return currentTile; }
    public void setTile(Tile tile) { currentTile = tile; }
}
