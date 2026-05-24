package it.polimi.ingsw.am38.gui;

import it.polimi.ingsw.am38.client.view.cli.IConnectionToServer;
import it.polimi.ingsw.am38.gui.CreateLobbyView.CreateLobbyFactory;
import it.polimi.ingsw.am38.gui.Credits.CreditsFactory;
import it.polimi.ingsw.am38.gui.FormMenuView.FormMenuFactory;
import it.polimi.ingsw.am38.gui.Menu.MainMenuFactory;
import it.polimi.ingsw.am38.gui.Settings.SettingsFactory;
import it.polimi.ingsw.am38.gui.ShamanDelirium.ShamanDeliriumFactory;
import it.polimi.ingsw.am38.gui.boardGame.BoardGameController;
import it.polimi.ingsw.am38.gui.boardGame.BoardGameFactory;
import it.polimi.ingsw.am38.gui.joinLobby.JoinLobbyFactory;
import it.polimi.ingsw.am38.gui.loadingMenu.LoadingFactory;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.util.EnumMap;
import java.util.Map;

public class GuiRouter {

    private final Stage stage;
    private Scene scene;
    private final GuiContext context;
    private IConnectionToServer connectionToServer;
    private RefreshableView  currentRefreshable;
    private Screen currentScreen;

    // every View is built by a ViewFactory
    private final Map<Screen, ViewFactory> factories = new EnumMap<>(Screen.class);

    public GuiRouter(Stage stage, GuiContext guiContext) {

        this.stage = stage;
        this.context = guiContext;

        this.stage.setTitle("Mesos");
        this.stage.setMaximized(true);

        registerRoutes(guiContext);

        this.context.setRouter(this);

    }

    private void registerRoutes(GuiContext guiContext) {

        // ogni view con la sua factory per crearla
        factories.put(Screen.MAIN_MENU, new MainMenuFactory());
        factories.put(Screen.SETTINGS, new SettingsFactory());
        factories.put(Screen.SHAMAN_DELIRIUM, new ShamanDeliriumFactory());
        factories.put(Screen.CREDITS, new CreditsFactory());
        factories.put(Screen.FORM_MENU, new FormMenuFactory());
        factories.put(Screen.CREATE_LOBBY, new CreateLobbyFactory());
        factories.put(Screen.LOADING, new LoadingFactory());
        factories.put(Screen.JOIN_LOBBY, new JoinLobbyFactory());

        // factories che hanno bisogno di un virtualModel
        factories.put(Screen.BOARD_GAME, new BoardGameFactory(guiContext));


    }

    public void navigateTo(Screen screen) {

        ViewFactory factory = factories.get(screen);
        if (factory == null) {
            System.err.println("This " + screen + " is not registered to the routes");
            return;
        }

        Parent root = factory.createView(this);

        this.currentScreen = screen;

        if (scene == null) {
            scene = new Scene(root, 500, 500);
            stage.setScene(scene);
            stage.show();
        } else {
            scene.setRoot(root);
        }
    }

    public void init(IConnectionToServer connectionToServer) {
        this.connectionToServer = connectionToServer;
    }

    public GuiContext getContext() {
        return context;
    }

    public IConnectionToServer getConnectionToServer() {
        return connectionToServer;
    }

    public void setCurrentRefreshable(RefreshableView currentRefreshable) {
        this.currentRefreshable = currentRefreshable;
    }

    public void refreshCurrentView() {
        if (currentRefreshable != null) {
            currentRefreshable.refresh();
        }
    }

    public Screen getCurrentScreen() {
        return currentScreen;
    }

}