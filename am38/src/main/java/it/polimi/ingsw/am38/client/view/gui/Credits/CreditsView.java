package it.polimi.ingsw.am38.client.view.gui.Credits;

import it.polimi.ingsw.am38.client.view.gui.GameView;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;

public class CreditsView implements GameView {

    private final StackPane root;

    private Runnable backBtnAction;

    public CreditsView() {
        root = new StackPane();
        root.getStyleClass().add("credits-screen");

        // Pannello centrale "Effetto Pergamena/Pietra"
        VBox glassPane = new VBox(25);
        glassPane.setAlignment(Pos.CENTER);
        glassPane.setMaxSize(700, 600);
        glassPane.getStyleClass().add("glass-container");

        // Titolo con ombra portata
        Label title = new Label("CREDITS");
        title.getStyleClass().add("main-title");

        // Separatore stilizzato
        Line sep1 = new Line(0, 0, 300, 0);
        sep1.setStroke(Color.web("#e67e22"));
        sep1.setStrokeWidth(2);

        // Contenitore Nomi
        VBox namesBox = new VBox(12);
        namesBox.setAlignment(Pos.CENTER);
        String[] members = {"Bramanti Aurora", "Cannella Marco",
                            "Civera Andrea", "Danese Tommaso"};

        for (String name : members) {
            Label n = new Label(name);
            n.getStyleClass().add("team-member");
            namesBox.getChildren().add(n);
        }

        // Sezione Gioco Originale
        VBox bottomInfo = new VBox(5);
        bottomInfo.setAlignment(Pos.CENTER);
        Label inspiredBy = new Label("Inspired by the board game by");
        inspiredBy.getStyleClass().add("inspired-text");
        Label authors = new Label("Yaniv Kahana & Simone Luciani");
        authors.getStyleClass().add("author-names");
        bottomInfo.getChildren().addAll(inspiredBy, authors);

        // Bottone Back
        Button backBtn = new Button("RETURN TO CAMPFIRE");
        backBtn.setOnAction(event -> backBtnAction.run());
        backBtn.getStyleClass().add("custom-button");

        glassPane.getChildren().addAll(title, sep1, namesBox, bottomInfo, backBtn);
        root.getChildren().add(glassPane);

        root.getStylesheets().add(getClass().getResource("/it/polimi/ingsw/am38/styles/CreditsStyle.css").toExternalForm());
    }

    public void setBackBtnAction(Runnable backBtnAction) {
        this.backBtnAction = backBtnAction;
    }

    @Override
    public void destroy() {
        root.getChildren().clear();
    }

    @Override
    public Parent getRoot() {
        return root;
    }
}