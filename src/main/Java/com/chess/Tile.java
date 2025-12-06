package com.chess;

import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class Tile extends StackPane {

    public int row, col;
    private Rectangle rect;
    private Piece piece;

    public Tile(int row, int col, boolean light) {
        this.row = row;
        this.col = col;

        rect = new Rectangle(ChessBoard.TILE_SIZE, ChessBoard.TILE_SIZE);
        rect.setFill(light ? Color.BEIGE : Color.BROWN);

        getChildren().add(rect);
    }

    public void highlight(boolean on) {
        if (on) rect.setFill(Color.LIGHTGREEN);
        else rect.setFill((row + col) % 2 == 0 ? Color.BEIGE : Color.BROWN);
    }

    public boolean hasPiece() { return piece != null; }
    public Piece getPiece() { return piece; }

    public void setPiece(Piece p) {
        piece = p;
        if (!getChildren().contains(p)) getChildren().add(p);
    }

    public void removePiece() {
        if (piece != null) getChildren().remove(piece);
        piece = null;
    }
}
