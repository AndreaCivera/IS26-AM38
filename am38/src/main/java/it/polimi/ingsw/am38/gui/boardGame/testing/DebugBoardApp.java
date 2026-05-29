package it.polimi.ingsw.am38.gui.boardGame.testing;

import it.polimi.ingsw.am38.client.virtualmodel.VirtualBiddingCell;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualPlayerHand;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.gui.GuiContext;
import it.polimi.ingsw.am38.gui.GuiRouter;
import it.polimi.ingsw.am38.gui.GuiState;
import it.polimi.ingsw.am38.gui.Screen;
import it.polimi.ingsw.am38.gui.observablemodel.TotemObservable;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.card.CardId;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.stage.Stage;
import javafx.util.Duration;

public class DebugBoardApp extends Application {

    @Override
    public void start(Stage stage) {

        GuiContext context = new GuiContext();

        context.setState(GuiState.CHOOSING_POSITION);
        context.setTotem(new Totem("Mario", ColorType.WHITE));

        VirtualGameState mockState = MockGameStateFactory.createWithTotems();

        context.setVirtualGameState(mockState);

        GuiRouter router = new GuiRouter(stage, context);

        router.init(new MockConnection());

        router.navigateTo(Screen.BOARD_GAME);

        runDebugTests(context);
    }

    private void runDebugTests(GuiContext context) {

        /*
         * TEST 1:
         * Dopo 2 secondi piazza un totem sulla prima cella.
         * Serve per verificare il binding della bidding trail.
         */
        PauseTransition testTotemOnCell = new PauseTransition(Duration.seconds(2));
        testTotemOnCell.setOnFinished(event -> {
            System.out.println("[DEBUG] TEST 1 - piazzo un totem sulla bidding cell 0");

            if (context.getGameStateObservable() == null ||
                    context.getGameStateObservable().getBiddingTrail() == null ||
                    context.getGameStateObservable().getBiddingTrail().getBiddingCells().isEmpty()) {
                System.out.println("[DEBUG] Bidding trail non disponibile");
                return;
            }

            VirtualTotem virtualTotem = new VirtualTotem(
                    ColorType.BLACK,
                    "Luigi"
            );

            context.getGameStateObservable()
                    .getBiddingTrail()
                    .getBiddingCells()
                    .get(0)
                    .setTotem(new TotemObservable(virtualTotem));
        });

        /*
         * TEST 2:
         * Dopo 4 secondi rimuove una carta dalla upper row.
         * Serve per verificare se rebuildUpperRow() parte dai listener sulle liste.
         */
        PauseTransition testRemoveUpperCard = new PauseTransition(Duration.seconds(4));
        testRemoveUpperCard.setOnFinished(event -> {
            System.out.println("[DEBUG] TEST 2 - rimuovo una carta dalla upper row");

            if (context.getGameStateObservable() == null ||
                    context.getGameStateObservable().getCardOnBoard() == null ||
                    context.getGameStateObservable().getCardOnBoard().getUpperRow() == null) {
                System.out.println("[DEBUG] Upper row non disponibile");
                return;
            }

            var upperRow = context.getGameStateObservable()
                    .getCardOnBoard()
                    .getUpperRow();

            if (!upperRow.getBuildings().isEmpty()) {
                CardId removed = upperRow.getBuildings().remove(0);
                System.out.println("[DEBUG] Rimossa building upper: " + removed);
            } else if (!upperRow.getCharacters().isEmpty()) {
                CardId removed = upperRow.getCharacters().remove(0);
                System.out.println("[DEBUG] Rimosso character upper: " + removed);
            } else if (!upperRow.getEvents().isEmpty()) {
                CardId removed = upperRow.getEvents().remove(0);
                System.out.println("[DEBUG] Rimosso event upper: " + removed);
            } else {
                System.out.println("[DEBUG] Upper row vuota");
            }
        });

        /*
         * TEST 3:
         * Dopo 6 secondi aggiunge una carta alla mano del primo player.
         * Serve per verificare se rebuildPlayers() parte dal listener su getPlayerCards().
         */
        PauseTransition testAddCardToPlayer = new PauseTransition(Duration.seconds(6));
        testAddCardToPlayer.setOnFinished(event -> {
            System.out.println("[DEBUG] TEST 3 - aggiungo una carta al primo player");

            if (context.getGameStateObservable() == null ||
                    context.getGameStateObservable().getPlayerHands() == null ||
                    context.getGameStateObservable().getPlayerHands().isEmpty()) {
                System.out.println("[DEBUG] Player hands non disponibili");
                return;
            }

            context.getGameStateObservable()
                    .getPlayerHands()
                    .get(0)
                    .addCard(CardId.SHAMAN_E1_STAR_1);

            System.out.println("[DEBUG] Carta aggiunta al primo player");
        });

        testTotemOnCell.play();
        testRemoveUpperCard.play();
        testAddCardToPlayer.play();
    }

    public static void main(String[] args) {
        launch();
    }
}