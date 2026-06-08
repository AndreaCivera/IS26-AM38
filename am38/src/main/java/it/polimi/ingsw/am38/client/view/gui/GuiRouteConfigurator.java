package it.polimi.ingsw.am38.client.view.gui;


import it.polimi.ingsw.am38.client.network.api.IConnectionToServer;
import it.polimi.ingsw.am38.client.view.gui.Credits.CreditsController;
import it.polimi.ingsw.am38.client.view.gui.Credits.CreditsView;
import it.polimi.ingsw.am38.client.view.gui.FormMenu.FormMenuController;
import it.polimi.ingsw.am38.client.view.gui.FormMenu.FormMenuView;
import it.polimi.ingsw.am38.client.view.gui.GuiContext;
import it.polimi.ingsw.am38.client.view.gui.GuiRouter;
import it.polimi.ingsw.am38.client.view.gui.Menu.MainMenuController;
import it.polimi.ingsw.am38.client.view.gui.Menu.MainMenuView;
import it.polimi.ingsw.am38.client.view.gui.Screen;
import it.polimi.ingsw.am38.client.view.gui.boardGame.BoardGameController;
import it.polimi.ingsw.am38.client.view.gui.boardGame.BoardGameView;
import it.polimi.ingsw.am38.client.view.gui.gameresults.GameResultsController;
import it.polimi.ingsw.am38.client.view.gui.gameresults.GameResultsView;
import it.polimi.ingsw.am38.client.view.gui.joinLobby.JoinLobbyController;
import it.polimi.ingsw.am38.client.view.gui.joinLobby.JoinLobbyView;
import it.polimi.ingsw.am38.client.view.gui.loadingMenu.LoadingController;
import it.polimi.ingsw.am38.client.view.gui.loadingMenu.LoadingView;
import it.polimi.ingsw.am38.client.view.gui.lobbydetails.LobbyDetailsController;
import it.polimi.ingsw.am38.client.view.gui.lobbydetails.LobbyDetailsView;

public class GuiRouteConfigurator {

    private final IConnectionToServer connectionToServer;

    private final GuiContext guiModelContext;
    private final GuiNotificationContext guiNotificationContext;

    public GuiRouteConfigurator(IConnectionToServer connectionToServer, GuiContext guiContext, GuiNotificationContext guiNotificationContext) {
        this.connectionToServer = connectionToServer;
        this.guiModelContext = guiContext;
        this.guiNotificationContext = guiNotificationContext;
    }

    public void configure(GuiRouter router) {

        // Registrazione del Main Menu tramite Lambda.
        // NESSUN oggetto viene allocato finché non viene chiamato "navigateTo(Screen.MAIN_MENU)"


        /* concettualmente:
        router.registerRoute(Screen.MAIN_MENU, new ViewFactory() {
            @Override
            public GameView createView(GuiRouter routerRef) {
                MainMenuView view = new MainMenuView();
                new MainMenuController(routerRef, view, connectionToServer);
                return view;
            }
        });
         */


        router.registerRoute(Screen.MAIN_MENU, routerRef -> {
            MainMenuView view = new MainMenuView();
            new MainMenuController(routerRef, view, guiNotificationContext);
            return view;
        });

        router.registerRoute(Screen.FORM_MENU, routerRef -> {
            FormMenuView view = new FormMenuView();
            new FormMenuController(routerRef, view, guiNotificationContext);
            return view;
        });

        router.registerRoute(Screen.CREDITS, routerRef -> {
            CreditsView view = new CreditsView();
            new CreditsController(routerRef, guiNotificationContext, view);
            return view;
        });

        router.registerRoute(Screen.JOIN_LOBBY, routerRef ->{
            JoinLobbyView view = new JoinLobbyView();
            new JoinLobbyController(routerRef, connectionToServer, guiModelContext, guiNotificationContext, view);
            return view;
        });

        router.registerRoute(Screen.SCOREBOARD, routerRef ->{
            GameResultsView view = new GameResultsView();
            new GameResultsController(router, connectionToServer, guiModelContext, guiNotificationContext, view);
            return view;
        });

        router.registerRoute(Screen.LOBBY_DETAILS, routerRef ->{
            LobbyDetailsView view = new LobbyDetailsView();
            new LobbyDetailsController(routerRef, connectionToServer, guiModelContext, guiNotificationContext, view);
            return view;
        });

        router.registerRoute(Screen.BOARD_GAME, routerRef -> {
            BoardGameView view =
                    new BoardGameView(
                            guiModelContext.getGameStateObservable(),
                            guiModelContext.getGuiStateProperty(),
                            guiModelContext.gameNameProperty(),
                            guiModelContext.roundNumberPropertyProperty()
                    );
            new BoardGameController(routerRef, guiModelContext, guiNotificationContext, connectionToServer, view);
            return view;
        });


        router.registerRoute(Screen.LOADING, routerRef->{
            LoadingView view = new LoadingView();
            LoadingController loadingController = new LoadingController(routerRef, connectionToServer, guiModelContext);
            return view;
        });
    }
}