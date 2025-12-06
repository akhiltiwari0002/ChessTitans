package com.chess;

import javafx.geometry.Pos;
import javafx.scene.layout.GridPane;

import java.util.ArrayList;
import java.util.List;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.text.Text;


public class ChessBoard extends GridPane {

    public static final int TILE_SIZE = 80;
    private Tile[][] board = new Tile[8][8];

    private Piece.Color currentTurn = Piece.Color.WHITE;
    private Piece selectedPiece = null;
    private Tile whiteKingTile;
    private Tile blackKingTile;
    private VBox whiteCapturedBox = new VBox();
    private VBox blackCapturedBox = new VBox();


    public ChessBoard() {
        setAlignment(Pos.CENTER);

        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                boolean light = (r + c) % 2 == 0;
                Tile tile = new Tile(r, c, light);
                board[r][c] = tile;
                add(tile, c, r);

                tile.setOnMouseClicked(e -> {
                    if (selectedPiece != null && selectedPiece.getColor() == currentTurn) {
                        if (getLegalMoves(selectedPiece).contains(tile)) {
                            movePiece(selectedPiece, tile);
                            switchTurn();
                        }
                        clearHighlights();
                        selectedPiece = null;
                    }
                });
            }
        }

        setupPieces();
    }

    public Tile getTile(int r, int c) { return board[r][c]; }
    public Piece.Color getCurrentTurn() { return currentTurn; }

    public void switchTurn() {
        currentTurn = (currentTurn == Piece.Color.WHITE) ? Piece.Color.BLACK : Piece.Color.WHITE;
    }

    public void selectPiece(Piece piece) {
        clearHighlights();
        selectedPiece = piece;
        List<Tile> moves = getLegalMoves(piece);
        for (Tile t : moves) t.highlight(true);
    }

    private void clearHighlights() {
        for (int r = 0; r < 8; r++)
            for (int c = 0; c < 8; c++)
                board[r][c].highlight(false);
    }

    private void movePiece(Piece piece, Tile target) {
        Tile from = piece.getTile();
    
        if (target.hasPiece()) {
            Piece captured = target.getPiece();
            if (captured.getColor() != piece.getColor()) {
                target.removePiece();
                addCapturedPiece(captured);
            } else return; // cannot move onto own piece
        }
    
        from.removePiece();
        target.setPiece(piece);
        piece.setTile(target);
    }
    private void addCapturedPiece(Piece piece) {
        Text t = new Text(piece.getText());
        t.setFont(piece.getFont());
    
        if (piece.getColor() == Piece.Color.WHITE) whiteCapturedBox.getChildren().add(t);
        else blackCapturedBox.getChildren().add(t);
    }
    
    
    
    // Simple legal moves (pawn, rook, bishop, knight, queen, king)
    public List<Tile> getLegalMoves(Piece piece) {
        List<Tile> moves = getPseudoLegalMoves(piece);
        List<Tile> safeMoves = new ArrayList<>();
    
        for (Tile t : moves) {
            Tile from = piece.getTile();
            Piece captured = t.getPiece();
    
            // simulate move
            from.removePiece();
            t.setPiece(piece);
            piece.setTile(t);
    
            Tile kingTile = piece.getType() == Piece.Type.KING ? t :
                            piece.getColor() == Piece.Color.WHITE ? whiteKingTile : blackKingTile;
    
            if (!isSquareAttacked(kingTile, piece.getColor() == Piece.Color.WHITE ? Piece.Color.BLACK : Piece.Color.WHITE)) {
                safeMoves.add(t);
            }
    
            // undo move
            t.removePiece();
            from.setPiece(piece);
            piece.setTile(from);
            if (captured != null) t.setPiece(captured);
        }
    
        return safeMoves;
    }
    

    private void addLinearMoves(Piece piece, List<Tile> moves, int[][] directions) {
        int row = piece.getTile().row;
        int col = piece.getTile().col;
    
        for (int[] d : directions) {
            int r = row + d[0];
            int c = col + d[1];
            while (inBounds(r, c)) {
                if (!board[r][c].hasPiece()) {
                    moves.add(board[r][c]);
                } else {
                    // if enemy piece, can capture
                    if (board[r][c].getPiece().getColor() != piece.getColor()) {
                        moves.add(board[r][c]);
                    }
                    break; // stop further moves in this direction
                }
                r += d[0];
                c += d[1];
            }
        }
    }

    public boolean isCheckmate(Piece.Color color) {
        for (int r = 0; r < 8; r++)
            for (int c = 0; c < 8; c++)
                if (board[r][c].hasPiece() && board[r][c].getPiece().getColor() == color) {
                    if (!getLegalMoves(board[r][c].getPiece()).isEmpty())
                        return false; // has at least one legal move
                }
        return true; // no legal moves → checkmate
    }
    

    private boolean inBounds(int r,int c){return r>=0 && r<8 && c>=0 && c<8;}

    private void setupPieces() {
        String[] backRow = {"ROOK","KNIGHT","BISHOP","QUEEN","KING","BISHOP","KNIGHT","ROOK"};
        for (int i = 0; i < 8; i++) {
            Piece.Type t = Piece.Type.valueOf(backRow[i]);
        
            Piece blackBack = new Piece(t, Piece.Color.BLACK, this, board[0][i]);
            Piece whiteBack = new Piece(t, Piece.Color.WHITE, this, board[7][i]);
            board[0][i].setPiece(blackBack);
            board[7][i].setPiece(whiteBack);
        
            if (t == Piece.Type.KING) {
                blackKingTile = board[0][i];
                whiteKingTile = board[7][i];
            }
        
            Piece blackPawn = new Piece(Piece.Type.PAWN, Piece.Color.BLACK, this, board[1][i]);
            Piece whitePawn = new Piece(Piece.Type.PAWN, Piece.Color.WHITE, this, board[6][i]);
            board[1][i].setPiece(blackPawn);
            board[6][i].setPiece(whitePawn);
        }
    }
    private boolean isSquareAttacked(Tile tile, Piece.Color byColor) {
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Tile t = board[r][c];
                if (t.hasPiece() && t.getPiece().getColor() == byColor) {
                    List<Tile> moves = getPseudoLegalMoves(t.getPiece());
                    if (moves.contains(tile)) return true;
                }
            }
        }
        return false;
    }

    public HBox getCapturedPanels() {
        VBox vbox = new VBox();
        vbox.getChildren().addAll(
            new Text("Captured Black:"), blackCapturedBox,
            new Text("Captured White:"), whiteCapturedBox
        );
        HBox hbox = new HBox(vbox);
        return hbox;
    }
    

    public List<Tile> getPseudoLegalMoves(Piece piece) {
        List<Tile> moves = new ArrayList<>();
        int r = piece.getTile().row;
        int c = piece.getTile().col;
        Piece.Type type = piece.getType();
    
        switch (type) {
            case PAWN:
                int dir = piece.getColor() == Piece.Color.WHITE ? -1 : 1;
                // forward move
                if (inBounds(r + dir, c) && !board[r + dir][c].hasPiece()) moves.add(board[r + dir][c]);
                // double move from initial row
                if ((piece.getColor() == Piece.Color.WHITE && r == 6) || (piece.getColor() == Piece.Color.BLACK && r == 1))
                    if (!board[r + dir][c].hasPiece() && !board[r + 2 * dir][c].hasPiece())
                        moves.add(board[r + 2 * dir][c]);
                // captures
                if (inBounds(r + dir, c - 1) && board[r + dir][c - 1].hasPiece()
                        && board[r + dir][c - 1].getPiece().getColor() != piece.getColor()) moves.add(board[r + dir][c - 1]);
                if (inBounds(r + dir, c + 1) && board[r + dir][c + 1].hasPiece()
                        && board[r + dir][c + 1].getPiece().getColor() != piece.getColor()) moves.add(board[r + dir][c + 1]);
                break;
    
            case ROOK:
                addLinearMoves(piece, moves, new int[][]{{1,0},{-1,0},{0,1},{0,-1}});
                break;
            case BISHOP:
                addLinearMoves(piece, moves, new int[][]{{1,1},{1,-1},{-1,1},{-1,-1}});
                break;
            case QUEEN:
                addLinearMoves(piece, moves, new int[][]{{1,0},{-1,0},{0,1},{0,-1},{1,1},{1,-1},{-1,1},{-1,-1}});
                break;
            case KING:
                int[][] kingDir = {{1,0},{-1,0},{0,1},{0,-1},{1,1},{1,-1},{-1,1},{-1,-1}};
                for (int[] d : kingDir) {
                    int nr = r + d[0], nc = c + d[1];
                    if (inBounds(nr,nc) && (!board[nr][nc].hasPiece() || board[nr][nc].getPiece().getColor() != piece.getColor()))
                        moves.add(board[nr][nc]);
                }
                break;
            case KNIGHT:
                int[][] knightDir = {{2,1},{1,2},{-1,2},{-2,1},{-2,-1},{-1,-2},{1,-2},{2,-1}};
                for (int[] d : knightDir) {
                    int nr = r + d[0], nc = c + d[1];
                    if (inBounds(nr,nc) && (!board[nr][nc].hasPiece() || board[nr][nc].getPiece().getColor() != piece.getColor()))
                        moves.add(board[nr][nc]);
                }
                break;
        }
    
        return moves;
    }
    
}
