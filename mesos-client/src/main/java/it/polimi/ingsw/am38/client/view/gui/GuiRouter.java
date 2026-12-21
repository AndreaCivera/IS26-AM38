package it.polimi.ingsw.am38.client.view.gui;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.util.EnumMap;
import java.util.Map;

/**
 * Handles navigation between GUI screens.
 * <p>
 * The router stores a factory for each registered screen and uses it to create
 * the corresponding view when navigation is requested.
 * </p>
 */
public class GuiRouter {

    /**
     * The primary JavaFX stage used by the GUI.
     */
    private final Stage stage;

    /**
     * The scene currently displayed on the stage.
     */
    private Scene scene;

    /**
     * The screen currently displayed by the router.
     */
    private Screen currentScreen = null;

    /**
     * The view currently displayed by the router.
     */
    private GameView currentView;

    /**
     * The factories used to create views for each registered screen.
     */
    private final Map<Screen, ViewFactory> factories = new EnumMap<>(Screen.class);

    /**
     * Creates a new GUI router for the specified stage.
     *
     * @param stage the JavaFX stage managed by this router
     */
    public GuiRouter(Stage stage) {
        this.stage = stage;
        this.stage.setTitle("Mesos");
        this.stage.setMaximized(true);
    }

    /**
     * Registers a factory for the specified screen.
     *
     * @param screen the screen associated with the factory
     * @param factory the factory used to create the screen view
     */
    public void registerRoute(Screen screen, ViewFactory factory) {
        factories.put(screen, factory);
    }

    /**
     * Navigates to the specified screen.
     * <p>
     * If the requested screen is already active, the method does nothing.
     * If no factory is registered for the requested screen, an error message is
     * printed and the current view is left unchanged.
     * </p>
     *
     * @param screen the screen to navigate to
     */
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

    /**
     * Returns the root pane of the current scene.
     *
     * @return the current root pane, or {@code null} if the scene has not been created yet
     */
    public StackPane getRoot() {
        if (scene == null) return null;

        return (StackPane) scene.getRoot();
    }

    /**
     * Returns the currently displayed screen.
     *
     * @return the current screen, or {@code null} if no screen has been displayed yet
     */
    public Screen getCurrentScreen() {
        return currentScreen;
    }

}