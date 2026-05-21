package it.polimi.ingsw.am38.gui.boardGame;

import it.polimi.ingsw.am38.gui.GameView;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

import java.util.Objects;

public class BoardGameView implements GameView {
    /*
        private final BorderPane root;

        private final HBox upperRow;
        private final HBox biddingTrail;
        private final HBox bottomRow;

        prive final VBox playerStats;

        private final BoardGameController controller;

        public BoardGameView(BoardGameController controller) {
            this.controller = controller;

            root = new BorderPane();
            root.setPadding(new Insets(20));

            // ✅ inizializzazione contenitori
            upperRow = new HBox(15);
            biddingTrail = new HBox(30);
            bottomRow = new HBox(15);
            playerStats = new VBox(10);

            setupLayout();
            applyStyles();
        }

        // ✅ LAYOUT
        private void setupLayout() {

            upperRow.setAlignment(Pos.CENTER);
            biddingTrail.setAlignment(Pos.CENTER);
            bottomRow.setAlignment(Pos.CENTER);

            // ✅ tavolo centrale
            VBox centerTable = new VBox(40);
            centerTable.setAlignment(Pos.CENTER);
            centerTable.getChildren().addAll(
                    upperRow,
                    biddingTrail,
                    bottomRow
            );

            root.setCenter(centerTable);

            // ✅ pannello laterale player
            Label title = new Label("Player Info");

            Label playerName = new Label("Name: ");
            Label score = new Label("Score: ");

            playerStats.getChildren().addAll(
                    title,
                    playerName,
                    score
            );

            playerStats.setAlignment(Pos.TOP_CENTER);
            root.setRight(playerStats);
        }

        // ✅ STILE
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
        // ✅ UPPER ROW
        // ======================

        public void addCardToUpperRow(Parent cardNode) {
            upperRow.getChildren().add(cardNode);
        }

        public void clearUpperRow() {
            upperRow.getChildren().clear();
        }

        // ======================
        // ✅ BOTTOM ROW
        // ======================

        public void addCardToBottomRow(Parent cardNode) {
            bottomRow.getChildren().add(cardNode);
        }

        public void clearBottomRow() {
            bottomRow.getChildren().clear();
        }

        // ======================
        // ✅ BIDDING TRAIL
        // ======================

        public void addToBiddingTrail(Parent node) {
            biddingTrail.getChildren().add(node);
        }

        public void clearBiddingTrail() {
            biddingTrail.getChildren().clear();
        }

        // ======================
        // ✅ REFRESH COMPLETO (IMPORTANTISSIMO)
        // ======================

        public void refresh() {

            clearUpperRow();
            clearBottomRow();
            clearBiddingTrail();

            // 👉 QUI in futuro leggerai dal context tramite controller
            // esempio:
            // VirtualGameState state = controller.getGameState();
            // e ridisegni tutto
        }

        // ======================
        // ✅ UTILITY
        // ======================

        public void clearAll() {
            upperRow.getChildren().clear();
            bottomRow.getChildren().clear();
            biddingTrail.getChildren().clear();
        }

        // ======================
        // ✅ ROOT
        // ======================
    */
    @Override
    public Parent getRoot() {
        return null;
    }
}
