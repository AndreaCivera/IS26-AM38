package it.polimi.ingsw.am38.client.view.gui;

import it.polimi.ingsw.am38.client.network.api.IConnectionToServer;
import it.polimi.ingsw.am38.client.view.gui.Credits.CreditsFactory;
import it.polimi.ingsw.am38.client.view.gui.FormMenu.FormMenuFactory;
import it.polimi.ingsw.am38.client.view.gui.Menu.MainMenuFactory;
import it.polimi.ingsw.am38.client.view.gui.boardGame.BoardGameFactory;
import it.polimi.ingsw.am38.client.view.gui.gameresults.GameResultsFactory;
import it.polimi.ingsw.am38.client.view.gui.joinLobby.JoinLobbyFactory;
import it.polimi.ingsw.am38.client.view.gui.loadingMenu.LoadingFactory;
import it.polimi.ingsw.am38.client.view.gui.lobbydetails.LobbyDetailsFactory;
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
    private final GuiContext guiContext;
    private IConnectionToServer connectionToServer;


    private Screen currentScreen = null;
    private GameView currentView;

    // every View is built by a ViewFactory
    private final Map<Screen, ViewFactory> factories = new EnumMap<>(Screen.class);

    public GuiRouter(Stage stage, GuiContext guiContext) {

        this.stage = stage;
        this.guiContext = guiContext;

        this.stage.setTitle("Mesos");
        this.stage.setMaximized(true);
        registerRoutes(guiContext);
    }

    private void registerRoutes(GuiContext guiContext) {

        // ogni view con la sua factory per crearla
        factories.put(Screen.MAIN_MENU, new MainMenuFactory());
        factories.put(Screen.CREDITS, new CreditsFactory());
        factories.put(Screen.FORM_MENU, new FormMenuFactory());
        factories.put(Screen.LOADING, new LoadingFactory());
        factories.put(Screen.SCOREBOARD, new GameResultsFactory());

        // factories che hanno bisogno di un virtualModel
        factories.put(Screen.BOARD_GAME, new BoardGameFactory(guiContext) );
        factories.put(Screen.JOIN_LOBBY, new JoinLobbyFactory(guiContext) );

        factories.put(Screen.LOBBY_DETAILS, new LobbyDetailsFactory(guiContext));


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

    public void init(IConnectionToServer connectionToServer) {
        this.connectionToServer = connectionToServer;
    }

    public IConnectionToServer getConnectionToServer() {
        return connectionToServer;
    }

    public GuiContext getGuiContext() { return guiContext; }

    public Screen getCurrentScreen() {
        return currentScreen;
    }



    // da eliminare
    // guiRouter è un concetto che cambia scena, non le crea
    public void showOverlayDialog(String title, String message, String type) {

        StackPane root = getRoot();
        if (root == null) return;

        StackPane overlay = new StackPane();

        overlay.getStyleClass().add("overlay");

        VBox dialog = new VBox(15);
        dialog.getStyleClass().addAll("dialog", type);
        dialog.setMaxWidth(320);
        dialog.setAlignment(Pos.CENTER);

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("dialogTitle");

        Label textLabel = new Label(message);
        textLabel.getStyleClass().add("dialogText");
        textLabel.setWrapText(true);

        Button ok = new Button("OK");
        ok.getStyleClass().add("confirmButton");

        ok.setOnAction(e -> root.getChildren().remove(overlay));

        dialog.getChildren().addAll(titleLabel, textLabel, ok);
        overlay.getChildren().add(dialog);

        root.getChildren().add(overlay);

        // ✅ animazione
        dialog.setScaleX(0.85);
        dialog.setScaleY(0.85);

        ScaleTransition st = new ScaleTransition(Duration.millis(150), dialog);
        st.setToX(1);
        st.setToY(1);
        st.play();
    }
}