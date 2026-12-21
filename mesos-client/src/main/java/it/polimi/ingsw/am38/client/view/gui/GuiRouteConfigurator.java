package it.polimi.ingsw.am38.client.view.gui;

import it.polimi.ingsw.am38.client.network.api.IConnectionToServer;
import it.polimi.ingsw.am38.client.view.gui.Credits.CreditsController;
import it.polimi.ingsw.am38.client.view.gui.Credits.CreditsView;
import it.polimi.ingsw.am38.client.view.gui.FormMenu.FormMenuController;
import it.polimi.ingsw.am38.client.view.gui.FormMenu.FormMenuView;
import it.polimi.ingsw.am38.client.view.gui.Menu.MainMenuController;
import it.polimi.ingsw.am38.client.view.gui.Menu.MainMenuView;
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

/**
 * Configures the routes used by the GUI router.
 * <p>
 * This class registers each available screen with the factory that creates
 * its corresponding view and controller.
 * </p>
 */
public class GuiRouteConfigurator {

    /**
     * The connection used by GUI controllers to communicate with the server.
     */
    private final IConnectionToServer connectionToServer;

    /**
     * The shared GUI model context.
     */
    private final GuiContext guiModelContext;

    /**
     * The shared GUI notification context.
     */
    private final GuiNotificationContext guiNotificationContext;

    /**
     * Creates a new route configurator.
     *
     * @param connectionToServer the connection used to communicate with the server
     * @param guiContext the shared GUI model context
     * @param guiNotificationContext the shared GUI notification context
     */
    public GuiRouteConfigurator(IConnectionToServer connectionToServer, GuiContext guiContext, GuiNotificationContext guiNotificationContext) {
        this.connectionToServer = connectionToServer;
        this.guiModelContext = guiContext;
        this.guiNotificationContext = guiNotificationContext;
    }

    /**
     * Registers all GUI routes on the specified router.
     *
     * @param router the router to configure
     */
    public void configure(GuiRouter router) {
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
            new LobbyDetailsController(connectionToServer, guiModelContext, guiNotificationContext, view);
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


        router.registerRoute(Screen.LOADING, routerRef -> {
            LoadingView view = new LoadingView();
            new LoadingController(routerRef, connectionToServer, guiModelContext, view);
            return view;
        });
    }
}