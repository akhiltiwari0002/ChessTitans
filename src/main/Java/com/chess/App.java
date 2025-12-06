package com.chess;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        ChessBoard board = new ChessBoard();

        HBox root = new HBox();
        root.getChildren().addAll(board, board.getCapturedPanels());

        Scene scene = new Scene(root, 8*ChessBoard.TILE_SIZE + 150, 8*ChessBoard.TILE_SIZE);
        stage.setScene(scene);
        stage.setTitle("Chess Titans");
        stage.show();
    }

    public static void main(String[] args) { launch(); }
}
