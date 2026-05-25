package it.polimi.ingsw.am38.gui.boardGame;

import it.polimi.ingsw.am38.gui.CardView;
import it.polimi.ingsw.am38.gui.GameView;
import it.polimi.ingsw.am38.gui.observablemodel.*;
import it.polimi.ingsw.am38.model.card.CardId;
import javafx.animation.ScaleTransition;
import javafx.collections.ListChangeListener;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.util.Duration;

import java.util.*;

public class BoardGameView implements GameView {

    private final BorderPane root;

    private final HBox upperRow;
    private final HBox biddingTrail;
    private final HBox bottomRow;
    private final VBox playerStats;

    private final BoardGameController controller;

    // ✅ selezione
    private final List<CardId> selectedUpper = new ArrayList<>();
    private final List<CardId> selectedBottom = new ArrayList<>();

    private int maxUpper = 0;
    private int maxBottom = 0;

    private Button confirmButton;

    public BoardGameView(BoardGameController controller) {
        this.controller = controller;

        root = new BorderPane();
        root.setPadding(new Insets(20));

        upperRow = new HBox(15);
        biddingTrail = new HBox(30);
        bottomRow = new HBox(15);
        playerStats = new VBox(10);

        setupLayout();
        bindView();
    }

    // =========================
    // ✅ LAYOUT
    // =========================
    private void setupLayout() {

        upperRow.setAlignment(Pos.CENTER);
        bottomRow.setAlignment(Pos.CENTER);
        biddingTrail.setAlignment(Pos.CENTER);

        VBox table = new VBox(30, upperRow, biddingTrail, bottomRow);
        table.setAlignment(Pos.CENTER);

        confirmButton = new Button("Conferma");
        confirmButton.setDisable(true);
        confirmButton.setOnAction(e -> sendSelection());

        VBox center = new VBox(20, table, confirmButton);
        center.setAlignment(Pos.CENTER);

        root.setCenter(center);

        Label name = new Label();
        name.textProperty().bind(controller.playerNameProperty());

        playerStats.getChildren().add(name);
        playerStats.setAlignment(Pos.TOP_CENTER);

        root.setRight(playerStats);
    }

    // =========================
    // ✅ BIND
    // =========================
    private void bindView() {

        GameStateObservable state = controller.getGameState();

        state.cardOnBoardProperty().addListener((a, b, c) -> {
            rebuildUpperRow();
            rebuildBottomRow();
        });

        state.biddingTrailProperty().addListener((a, b, c) -> {
            rebuildBiddingTrail();
            updateLimits();
        });

        if (state.getBiddingTrail() != null) {
            state.getBiddingTrail().getBiddingCells()
                    .addListener((ListChangeListener<BiddingCellObservable>) c -> {
                        rebuildBiddingTrail();
                        updateLimits();
                    });
        }

        // ✅ render iniziale (FONDAMENTALE)
        rebuildUpperRow();
        rebuildBottomRow();
        rebuildBiddingTrail();
        updateLimits();
    }

    // =========================
    // ✅ REBUILD
    // =========================
    private void rebuildUpperRow() {
        upperRow.getChildren().clear();

        var row = controller.getGameState().getCardOnBoard().getUpperRow();
        if (row == null) return;

        row.getBuildings().forEach(c -> upperRow.getChildren().add(cardNode(c, true)));
        row.getCharacters().forEach(c -> upperRow.getChildren().add(cardNode(c, true)));
        row.getEvents().forEach(c -> upperRow.getChildren().add(cardNode(c, true)));
    }

    private void rebuildBottomRow() {
        bottomRow.getChildren().clear();

        var row = controller.getGameState().getCardOnBoard().getBottomRow();
        if (row == null) return;

        row.getBuildings().forEach(c -> bottomRow.getChildren().add(cardNode(c, false)));
        row.getCharacters().forEach(c -> bottomRow.getChildren().add(cardNode(c, false)));
        row.getEvents().forEach(c -> bottomRow.getChildren().add(cardNode(c, false)));
    }

    private void rebuildBiddingTrail() {
        biddingTrail.getChildren().clear();

        var trail = controller.getGameState().getBiddingTrail();
        if (trail == null) return;

        trail.getBiddingCells()
                .forEach(cell -> biddingTrail.getChildren()
                        .add(new Label("Pos " + cell.getPosition())));
    }

    // =========================
    // ✅ CARD NODE + ANIMAZIONI
    // =========================
    private CardView cardNode(CardId id, boolean upper) {

        CardView card = new CardView(id);

        // 🎯 hover animation
        card.setOnMouseEntered(e -> animateScale(card, 1.15));
        card.setOnMouseExited(e -> animateScale(card, 1.0));

        // 🎯 click selection
        card.setOnMouseClicked(e -> handleClick(card, id, upper));

        return card;
    }

    private void animateScale(CardView card, double scale) {
        ScaleTransition st = new ScaleTransition(Duration.millis(150), card);
        st.setToX(scale);
        st.setToY(scale);
        st.play();
    }

    // =========================
    // ✅ CLICK LOGIC
    // =========================
    private void handleClick(CardView card, CardId id, boolean upper) {

        List<CardId> list = upper ? selectedUpper : selectedBottom;
        int max = upper ? maxUpper : maxBottom;

        if (list.contains(id)) {
            list.remove(id);
            animateScale(card, 1.0);
            card.setOpacity(1);
        } else {
            if (list.size() >= max) return;

            list.add(id);

            // ✨ animazione selezione
            animateScale(card, 1.25);
            card.setOpacity(0.5);
        }

        updateButtonState();
    }

    private void updateButtonState() {
        confirmButton.setDisable(
                selectedUpper.size() != maxUpper ||
                        selectedBottom.size() != maxBottom
        );
    }

    // =========================
    // ✅ LIMITI
    // =========================
    private void updateLimits() {

        for (var cell : controller.getGameState()
                .getBiddingTrail().getBiddingCells()) {

            if (cell.getTotem() != null &&
                    controller.isMyTurn()) {

                maxUpper = cell.getNumOfCardsFromUpperRow();
                maxBottom = cell.getNumOfCardsFromBottomRow();
                break;
            }
        }
    }

    // =========================
    // ✅ SEND
    // =========================
    private void sendSelection() {
        controller.sendSelectedCards(selectedUpper, selectedBottom);

        selectedUpper.clear();
        selectedBottom.clear();
        updateButtonState();
    }

    // =========================
    // ✅ ROOT
    // =========================
    @Override
    public Parent getRoot() {
        return root;
    }
}