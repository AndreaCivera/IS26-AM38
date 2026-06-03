package it.polimi.ingsw.am38.gui;

import it.polimi.ingsw.am38.client.view.cli.IConnectionToServer;
import it.polimi.ingsw.am38.gui.Credits.CreditsFactory;
import it.polimi.ingsw.am38.gui.FormMenu.FormMenuFactory;
import it.polimi.ingsw.am38.gui.Menu.MainMenuFactory;
//import it.polimi.ingsw.am38.gui.boardGame.BoardGameFactory;
//import it.polimi.ingsw.am38.gui.gameresults.GameResultsFactory;
//import it.polimi.ingsw.am38.gui.joinLobby.JoinLobbyFactory;
import it.polimi.ingsw.am38.gui.loadingMenu.LoadingFactory;
//import it.polimi.ingsw.am38.gui.lobbydetails.LobbyDetailsFactory;
import javafx.animation.ScaleTransition;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.EnumMap;
import java.util.Map;

public class GuiRouter {

    private final Stage stage;
    private Scene scene;
    private Screen currentScreen = null;
    private GameView currentView;

    private final Map<Screen, ViewFactory> factories = new EnumMap<>(Screen.class);

    public GuiRouter(Stage stage) {
        this.stage = stage;
        this.stage.setTitle("Mesos");
        this.stage.setMaximized(true);
    }


    public void registerRoute(Screen screen, ViewFactory factory) {
        factories.put(screen, factory);
    }

    public void navigateTo(Screen screen) {

        if (screen == currentScreen) {
            return;
        }

        ViewFactory factory = factories.get(screen);
        if (factory == null) {
            System.err.println("This " + screen + " is not registered to the routes");
            return;
        }

        if (currentView != null) {
            currentView.destroy();
        }

        GameView newView = factory.createView(this);
        currentView = newView;

        Parent viewRoot = newView.getRoot();

        StackPane root = new StackPane(viewRoot);

        if (scene == null) {
            scene = new Scene(root, 500, 500);
            stage.setScene(scene);
            stage.show();
        } else {
            scene.setRoot(root);
        }

        this.currentScreen = screen;
    }

    public StackPane getRoot() {
        if (scene == null) return null;

        return (StackPane) scene.getRoot();
    }

    public Screen getCurrentScreen() {
        return currentScreen;
    }

}