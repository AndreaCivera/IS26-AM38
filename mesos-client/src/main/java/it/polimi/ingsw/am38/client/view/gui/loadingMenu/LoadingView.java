package it.polimi.ingsw.am38.client.view.gui.loadingMenu;

import it.polimi.ingsw.am38.client.view.gui.GameView;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Loading screen view.
 * <p>
 * This view displays a progress indicator and a loading message while the GUI
 * waits for server data.
 * </p>
 */
public class LoadingView implements GameView {

    /**
     * The root container of the view.
     */
    private final StackPane root;

    /**
     * The action executed when this view is destroyed.
     */
    private Runnable onDestroyAction;

    /**
     * Indicates whether this view has already been destroyed.
     */
    private boolean destroyed = false;

    /**
     * Creates a new loading view.
     */
    public LoadingView() {
        root = new StackPane();
        root.getStyleClass().add("loading-root");

        ProgressIndicator progressIndicator = new ProgressIndicator();
        progressIndicator.getStyleClass().add("loading-indicator");

        Label label = new Label("Caricamento in corso...");
        label.getStyleClass().add("loading-label");

        VBox container = new VBox(progressIndicator, label);
        container.getStyleClass().add("loading-container");

        root.getChildren().add(container);

        root.getStylesheets().add(
                getClass().getResource("/it/polimi/ingsw/am38/styles/LoadingStyle.css").toExternalForm()
        );
    }

    /**
     * Sets the action executed when this view is destroyed.
     *
     * @param onDestroyAction the destroy action
     */
    public void setOnDestroyAction(Runnable onDestroyAction) {
        this.onDestroyAction = onDestroyAction;
    }

    /**
     * Destroys this view and releases its resources.
     */
    @Override
    public void destroy() {
        if (destroyed) {
            return;
        }

        destroyed = true;

        if (onDestroyAction != null) {
            onDestroyAction.run();
            onDestroyAction = null;
        }

        root.getChildren().clear();
        root.getStylesheets().clear();
        root.setStyle(null);
    }

    /**
     * Returns the root node of this view.
     *
     * @return the root node of this view
     */
    @Override
    public Parent getRoot() {
        return root;
    }
}