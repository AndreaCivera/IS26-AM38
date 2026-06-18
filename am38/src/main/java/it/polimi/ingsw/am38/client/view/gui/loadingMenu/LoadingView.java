package it.polimi.ingsw.am38.client.view.gui.loadingMenu;

import it.polimi.ingsw.am38.client.view.gui.GameView;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class LoadingView implements GameView {

    private final StackPane root;
    private Runnable onDestroyAction;
    private boolean destroyed = false;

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

    public void setOnDestroyAction(Runnable onDestroyAction) {
        this.onDestroyAction = onDestroyAction;
    }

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

    @Override
    public Parent getRoot() {
        return root;
    }
}