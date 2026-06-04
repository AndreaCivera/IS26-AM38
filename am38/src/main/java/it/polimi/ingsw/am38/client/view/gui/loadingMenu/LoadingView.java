package it.polimi.ingsw.am38.client.view.gui.loadingMenu;

import it.polimi.ingsw.am38.client.view.gui.GameView;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class LoadingView implements GameView {

    private final StackPane root;

    public LoadingView(LoadingController controller) {

        root = new StackPane();

        // La rotellina (indeterminate = gira sempre)
        ProgressIndicator progressIndicator = new ProgressIndicator();

        // Opzionale: impostare una dimensione specifica
        progressIndicator.setMaxSize(100, 100);

        // Opzionale: aggiungi un testo sotto la rotellina
        Label label = new Label("Caricamento in corso...");
        label.setStyle("-fx-font-weight: bold; -fx-text-fill: white;");

        VBox container = new VBox(15, progressIndicator, label);
        container.setAlignment(Pos.CENTER);

        root.getChildren().add(container);

        // Sfondo scuro opzionale per far risaltare la rotellina
        root.setStyle("-fx-background-color: rgba(0, 0, 0, 0.7);");

    }

    @Override
    public void destroy() {
        root.getChildren().clear();
        root.setStyle(null);
    }

    @Override
    public Parent getRoot() {
        return root;
    }
}
