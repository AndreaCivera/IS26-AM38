package it.polimi.ingsw.am38.gui.CreateLobbyView;

import it.polimi.ingsw.am38.gui.GameView;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.util.Duration;

public class CreateLobbyView implements GameView {

    private final StackPane root;

    public CreateLobbyView(CreateLobbyController controller) {

        root = new StackPane();
        root.getStyleClass().add("root-pane");

        root.getStylesheets().add(getClass().getResource(
                "/it/polimi/ingsw/am38/styles/CreateLobbyStyle.css"
        ).toExternalForm());

        VBox card = new VBox(18);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(40));
        card.setMaxWidth(420);
        card.setMaxHeight(400);
        card.getStyleClass().add("lobby-card");

        Label title = new Label("CREATE GAME");
        title.getStyleClass().add("lobby-title");

        TextField tfNumero = createField("Players (2-4)");
        TextField tfGameName = createField("Game Name");

        Label errorLabel = new Label();
        errorLabel.getStyleClass().add("error-label");


        // Bottoni
        Button confirm = createButton("Confirm");
        Button back = createButton("Back");
        Button menu = createButton("Main Menu");

        confirm.setOnAction(e ->
                controller.handleCreateGame(tfNumero.getText(), tfGameName.getText())
        );
        back.setOnAction(e -> controller.handleMenuForm());
        menu.setOnAction(e -> controller.handleBackToMenu());


        // Contenitore bottoni
        HBox buttons = new HBox(15, confirm, back, menu);
        buttons.setAlignment(Pos.CENTER);

        card.getChildren().addAll(title, tfNumero, tfGameName, errorLabel, buttons);
        root.getChildren().add(card);

        playIntro(card);
    }

    private TextField createField(String placeholder) {
        TextField tf = new TextField();
        tf.setPromptText(placeholder);
        tf.getStyleClass().add("input-field");
        // Toglie il focus automatico all'apertura per non nascondere il placeholder
        tf.setFocusTraversable(false);
        return tf;
    }

    private Button createButton(String text) {
        Button b = new Button(text);
        b.getStyleClass().add("btn-create");

        ScaleTransition hover = new ScaleTransition(Duration.millis(120), b);
        DropShadow glow = new DropShadow(15, Color.web("#ffd79e"));

        b.setOnMouseEntered(e -> {
            b.setEffect(glow);
            hover.setFromX(b.getScaleX());
            hover.setFromY(b.getScaleY());
            hover.setToX(1.05); // Animazione più raffinata
            hover.setToY(1.05);
            hover.playFromStart();
        });

        b.setOnMouseExited(e -> {
            b.setEffect(null);
            hover.setFromX(b.getScaleX());
            hover.setFromY(b.getScaleY());
            hover.setToX(1.0);
            hover.setToY(1.0);
            hover.playFromStart();
        });

        return b;
    }

    private void playIntro(VBox node) {
        node.setOpacity(0);
        node.setTranslateY(30);

        FadeTransition ft = new FadeTransition(Duration.seconds(0.8), node);
        ft.setToValue(1);

        TranslateTransition tt = new TranslateTransition(Duration.seconds(0.8), node);
        tt.setToY(0);

        new ParallelTransition(ft, tt).play();
    }

    @Override
    public Parent getRoot() {
        return root;
    }
}