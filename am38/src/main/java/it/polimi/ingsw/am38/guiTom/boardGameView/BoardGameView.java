package it.polimi.ingsw.am38.guiTom.boardGameView;

import it.polimi.ingsw.am38.guiTom.GameView;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.layout.*;
import javafx.scene.control.Label;

public class BoardGameView implements GameView {

    private final BorderPane root;
    private final HBox upperRow;
    private final HBox biddingTrail;
    private final HBox bottomRow;

    public BoardGameView(BoardGameController controller) {
        root = new BorderPane();
        root.setPadding(new Insets(20));

        // Inizializzo i contenitori per le carte
        upperRow = new HBox(15); // 15 è lo spacing tra le carte
        biddingTrail = new HBox(30);
        bottomRow = new HBox(15);

        setupLayout();
        applyStyles();
    }

    private void setupLayout() {
        // Allineamenti
        upperRow.setAlignment(Pos.CENTER);
        biddingTrail.setAlignment(Pos.CENTER);
        bottomRow.setAlignment(Pos.CENTER);

        // Layout principale
        VBox centerTable = new VBox(40); // Spazio verticale tra le righe
        centerTable.setAlignment(Pos.CENTER);
        centerTable.getChildren().addAll(upperRow, biddingTrail, bottomRow);

        root.setCenter(centerTable);

        // Esempio: Area per informazioni giocatore a destra
        VBox playerStats = new VBox(10);
        playerStats.getChildren().add(new Label("Player Info"));
        root.setRight(playerStats);
    }

    private void applyStyles() {
        root.getStyleClass().add("game-board");
        upperRow.getStyleClass().add("card-row");
        bottomRow.getStyleClass().add("card-row");
        biddingTrail.getStyleClass().add("bidding-trail");

        // Carica il CSS specifico per il gioco
        root.getStylesheets().add(getClass().getResource("/it/polimi/ingsw.am38/styles/BoardStyle.css").toExternalForm());
    }

    // Metodi che il controller chiamerà quando il VirtualModel si aggiorna
    public void addCardToUpperRow(Parent cardNode) {
        upperRow.getChildren().add(cardNode);
    }

    public void clearUpperRow() {
        upperRow.getChildren().clear();
    }

    @Override
    public Parent getRoot() {
        return root;
    }
}