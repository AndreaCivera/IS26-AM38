package it.polimi.ingsw.am38.client.view.gui.boardGame.testing;

import it.polimi.ingsw.am38.client.network.api.IConnectionToServer;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.view.gui.GuiContext;
import it.polimi.ingsw.am38.client.view.gui.GuiRouter;
import it.polimi.ingsw.am38.client.view.gui.GuiState;
import it.polimi.ingsw.am38.client.view.gui.Screen;
import it.polimi.ingsw.am38.client.view.gui.boardGame.BoardGameController;
import it.polimi.ingsw.am38.client.view.gui.boardGame.BoardGameView;
import it.polimi.ingsw.am38.client.view.gui.observablemodel.PlayerHandObservable;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class DebugBoardApp extends Application {

    private static final ColorType[] DEBUG_COLORS = {
            ColorType.WHITE,
            ColorType.BLACK,
            ColorType.CYAN,
            ColorType.ORANGE,
            ColorType.YELLOW
    };

    private static final String[] DEBUG_NAMES = {
            "Mario",
            "Luigi",
            "Peach",
            "Toad",
            "Yoshi"
    };

    @Override
    public void start(Stage stage) {

        GuiContext context = new GuiContext();

        context.setState(GuiState.CHOOSING_POSITION);
        context.setTotem(new Totem("Mario", ColorType.WHITE));

        VirtualGameState mockState = MockGameStateFactory.createWithTotems(2);
        context.setVirtualGameState(mockState);

        /*
         * Importante:
         * La BoardGameView legge l'order path da:
         *
         * context.getGameStateObservable().getOrderPath().getOrder()
         *
         * Quindi lo sincronizziamo subito dai player iniziali.
         */
        forceOrderPathRefreshIfAvailable(context);

        IConnectionToServer mockConnection = new MockConnection();

        GuiRouter router = new GuiRouter(stage);

        registerDebugRoutes(router, context, mockConnection);

        router.navigateTo(Screen.BOARD_GAME);

        installDebugControls(router, context);
    }

    private void registerDebugRoutes(
            GuiRouter router,
            GuiContext context,
            IConnectionToServer connectionToServer
    ) {

        router.registerRoute(Screen.BOARD_GAME, routerRef -> {

            BoardGameView view = new BoardGameView(
                    context.getGameStateObservable(),
                    context.getGuiStateProperty(),
                    context.gameNameProperty(),
                    context.roundNumberPropertyProperty()
            );

            new BoardGameController(
                    routerRef,
                    context,
                    connectionToServer,
                    view
            );

            return view;
        });
    }

    private void installDebugControls(GuiRouter router, GuiContext context) {

        StackPane root = router.getRoot();

        if (root == null) {
            System.out.println("[DEBUG] Root non disponibile");
            return;
        }

        Button addPlayerButton = new Button("+ PLAYER");
        Button resetButton = new Button("RESET 2 PLAYERS");

        addPlayerButton.setOnAction(event -> addDebugPlayer(context));
        resetButton.setOnAction(event -> resetPlayers(context));

        HBox debugBar = new HBox(10, addPlayerButton, resetButton);
        debugBar.setAlignment(Pos.TOP_CENTER);
        debugBar.setPickOnBounds(false);

        StackPane.setAlignment(debugBar, Pos.TOP_CENTER);

        root.getChildren().add(debugBar);
    }

    private void addDebugPlayer(GuiContext context) {

        if (context.getGameStateObservable() == null ||
                context.getGameStateObservable().getPlayerHands() == null) {

            System.out.println("[DEBUG] GameState o playerHands non disponibili");
            return;
        }

        int currentPlayers = context
                .getGameStateObservable()
                .getPlayerHands()
                .size();

        if (currentPlayers >= 5) {
            System.out.println("[DEBUG] Numero massimo di giocatori raggiunto");
            return;
        }

        ColorType color = DEBUG_COLORS[currentPlayers];
        String name = DEBUG_NAMES[currentPlayers];

        System.out.println("[DEBUG] Aggiungo player: " + name + " / " + color);

        PlayerHandObservable newPlayer = new PlayerHandObservable(
                MockGameStateFactory.createPlayer(
                        name,
                        color,
                        5 - currentPlayers,
                        10 - currentPlayers
                )
        );

        /*
         * Prima aggiungiamo il player.
         * rebuildOrderPath() usa playerHands.size() per scegliere:
         *
         * path_2player.png
         * path_3player.png
         * path_4player.png
         * path_5player.png
         */
        context.getGameStateObservable()
                .getPlayerHands()
                .add(newPlayer);

        /*
         * Poi aggiorniamo l'order path.
         * Questo triggera il listener della BoardGameView.
         */
        forceOrderPathRefreshIfAvailable(context);

        System.out.println("[DEBUG] Player totali: " +
                context.getGameStateObservable().getPlayerHands().size());
    }

    private void resetPlayers(GuiContext context) {

        if (context.getGameStateObservable() == null ||
                context.getGameStateObservable().getPlayerHands() == null) {

            System.out.println("[DEBUG] GameState o playerHands non disponibili");
            return;
        }

        System.out.println("[DEBUG] Reset a 2 players");

        context.getGameStateObservable()
                .getPlayerHands()
                .clear();

        MockGameStateFactory.createPlayers(2)
                .forEach(virtualPlayer ->
                        context.getGameStateObservable()
                                .getPlayerHands()
                                .add(new PlayerHandObservable(virtualPlayer))
                );

        forceOrderPathRefreshIfAvailable(context);

        System.out.println("[DEBUG] Player totali dopo reset: " +
                context.getGameStateObservable().getPlayerHands().size());
    }

    private void forceOrderPathRefreshIfAvailable(GuiContext context) {

        if (context.getGameStateObservable() == null ||
                context.getGameStateObservable().getOrderPath() == null ||
                context.getGameStateObservable().getOrderPath().getOrder() == null) {

            System.out.println("[DEBUG] OrderPath non disponibile, refresh basato solo su playerHands");
            return;
        }

        var order = context
                .getGameStateObservable()
                .getOrderPath()
                .getOrder();

        order.clear();

        context.getGameStateObservable()
                .getPlayerHands()
                .forEach(playerHand -> {
                    if (playerHand.getTotem() != null) {
                        order.add(playerHand.getTotem());
                    }
                });

        System.out.println("[DEBUG] OrderPath refreshato, totem in ordine: " + order.size());
    }
}