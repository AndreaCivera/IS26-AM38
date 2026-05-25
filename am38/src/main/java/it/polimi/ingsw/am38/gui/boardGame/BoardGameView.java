package it.polimi.ingsw.am38.gui.boardGame;

import it.polimi.ingsw.am38.gui.CardView;
import it.polimi.ingsw.am38.gui.GameView;
import it.polimi.ingsw.am38.gui.observablemodel.*;
import it.polimi.ingsw.am38.model.card.CardId;
import javafx.collections.ListChangeListener;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

import java.util.Objects;

public class BoardGameView implements GameView {

    private final BorderPane root;

    private final HBox upperRow;
    private final HBox biddingTrail;
    private final HBox bottomRow;

    private final VBox playerStats;

    private final BoardGameController controller;

    public BoardGameView(BoardGameController controller) {
        this.controller = controller;

        root = new BorderPane();
        root.setPadding(new Insets(20));

        upperRow = new HBox(15);
        biddingTrail = new HBox(30);
        bottomRow = new HBox(15);
        playerStats = new VBox(10);

        setupLayout();
        applyStyles();
        bindView(); // 🔥 NUOVO
    }

    // ======================
    // ✅ LAYOUT
    // ======================
    private void setupLayout() {

        upperRow.setAlignment(Pos.CENTER);
        biddingTrail.setAlignment(Pos.CENTER);
        bottomRow.setAlignment(Pos.CENTER);

        VBox centerTable = new VBox(40);
        centerTable.setAlignment(Pos.CENTER);
        centerTable.getChildren().addAll(
                upperRow,
                biddingTrail,
                bottomRow
        );

        root.setCenter(centerTable);

        Label title = new Label("Player Info");
        Label playerName = new Label();
        Label score = new Label();

        // 🔥 binding example (se hai Get nel controller)
        playerName.textProperty().bind(controller.playerNameProperty());
        score.textProperty().bind(controller.scoreProperty());

        playerStats.getChildren().addAll(title, playerName, score);
        playerStats.setAlignment(Pos.TOP_CENTER);

        root.setRight(playerStats);
    }

    // ======================
    // ✅ BINDINGS (🔥 CORE)
    // ======================
    private void bindView() {

        GameStateObservable gameState = controller.getGameState();

        // ------------------
        // UPPER ROW
        // ------------------
        gameState.cardOnBoardProperty().addListener((obs, oldVal, newVal) -> {
            rebuildUpperRow();
        });

        // ------------------
        // BOTTOM ROW
        // ------------------
        gameState.cardOnBoardProperty().addListener((obs, oldVal, newVal) -> {
            rebuildBottomRow();
        });

        // ------------------
        // BIDDING TRAIL
        // ------------------
        gameState.biddingTrailProperty().addListener((obs, oldVal, newVal) -> {
            rebuildBiddingTrail();
        });

        // anche per aggiornamenti interni alla lista
        if (gameState.getBiddingTrail() != null) {
            gameState.getBiddingTrail().getBiddingCells()
                    .addListener((ListChangeListener<?>) change -> rebuildBiddingTrail());
        }
    }

    // ======================
    // ✅ RENDER METHODS
    // ======================

    private void rebuildUpperRow() {
        upperRow.getChildren().clear();

        UpperRowObservable row =
                controller.getGameState()
                        .getCardOnBoard()
                        .getUpperRow();

        if (row == null) return;

        row.getBuildings().forEach(card ->
                upperRow.getChildren().add(createCardNode(card)));

        row.getCharacters().forEach(card ->
                upperRow.getChildren().add(createCardNode(card)));

        row.getEvents().forEach(card ->
                upperRow.getChildren().add(createCardNode(card)));
    }

    private void rebuildBottomRow() {
        bottomRow.getChildren().clear();

        BottomRowObservable row =
                controller.getGameState()
                        .getCardOnBoard()
                        .getBottomRow();

        if (row == null) return;

        row.getBuildings().forEach(card ->
                bottomRow.getChildren().add(createCardNode(card)));

        row.getCharacters().forEach(card ->
                bottomRow.getChildren().add(createCardNode(card)));

        row.getEvents().forEach(card ->
                bottomRow.getChildren().add(createCardNode(card)));
    }

    private void rebuildBiddingTrail() {
        biddingTrail.getChildren().clear();

        BiddingTrailObservable trail =
                controller.getGameState().getBiddingTrail();

        if (trail == null) return;

        trail.getBiddingCells().forEach(cell ->
                biddingTrail.getChildren().add(
                        createBiddingNode(cell)
                )
        );
    }

    // ======================
    // ✅ NODE FACTORY
    // ======================
    private Parent createCardNode(CardId cardId) {
        return new CardView(cardId);
    }

    private Parent createBiddingNode(BiddingCellObservable cell) {
        // TODO: render cella con posizione + totem
        return new Label("Pos: " + cell.getPosition());
    }

    // ======================
    // ✅ STILE
    // ======================
    private void applyStyles() {
        root.getStyleClass().add("game-board");
        upperRow.getStyleClass().add("card-row");
        bottomRow.getStyleClass().add("card-row");
        biddingTrail.getStyleClass().add("bidding-trail");

        root.getStylesheets().add(
                Objects.requireNonNull(
                        getClass().getResource(
                                "/it/polimi/ingsw/am38/styles/BoardStyle.css"
                        )
                ).toExternalForm()
        );
    }

    // ======================
    // ✅ ROOT
    // ======================
    @Override
    public Parent getRoot() {
        return root; // ✅ FIX BUG
    }
}