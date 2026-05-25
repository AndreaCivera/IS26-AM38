package it.polimi.ingsw.am38.gui.CreateLobbyView;

import it.polimi.ingsw.am38.gui.GameView;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.util.Duration;

public class CreateLobbyView implements GameView {

    private final StackPane root;

    public CreateLobbyView(CreateLobbyController controller) {

        root = new StackPane();
        Pane background = createBackground();

        VBox card = new VBox(15);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(30));
        card.setMaxWidth(350);
        card.getStyleClass().add("lobby-card");

        Label title = new Label("CREATE GAME");
        title.getStyleClass().add("lobby-title");

        TextField tfNumero = createField("Players (2-4)");
        TextField tfGameName = createField("Game Name");

        Label errorLabel = new Label();
        errorLabel.getStyleClass().add("error-label");

        Button confirm = createButton("Confirm");
        Button back = createButton("Back");
        Button menu = createButton("Main Menu");

        confirm.setOnAction(e ->
                controller.handleCreateGame(tfNumero.getText(), tfGameName.getText())
        );

        back.setOnAction(e -> controller.handleMenuForm());
        menu.setOnAction(e -> controller.handleBackToMenu());

        HBox buttons = new HBox(10, confirm, back, menu);
        buttons.setAlignment(Pos.CENTER);

        card.getChildren().addAll(title, tfNumero, tfGameName, errorLabel, buttons);
        root.getChildren().addAll(background, card);

        playFadeIn(card);
    }

    private Pane createBackground() {
        Pane pane = new Pane();

        pane.setBackground(new Background(new BackgroundFill(
                new LinearGradient(
                        0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#3b2a1a")),
                        new Stop(1, Color.web("#c49a6c"))
                ),
                null,
                null
        )));

        return pane;
    }

    private TextField createField(String placeholder) {
        TextField tf = new TextField();
        tf.setPromptText(placeholder);
        tf.getStyleClass().add("input-field");
        return tf;
    }

    private Button createButton(String text) {
        Button b = new Button(text);
        b.getStyleClass().add("btn-create");

        ScaleTransition hover = new ScaleTransition(Duration.millis(150), b);
        hover.setToX(1.08);
        hover.setToY(1.08);
        hover.setInterpolator(Interpolator.EASE_BOTH);

        b.setOnMouseEntered(e -> hover.playFromStart());
        b.setOnMouseExited(e -> {
            b.setScaleX(1);
            b.setScaleY(1);
        });

        return b;
    }

    private void playFadeIn(VBox node) {
        node.setOpacity(0);

        FadeTransition ft = new FadeTransition(Duration.seconds(1), node);
        ft.setToValue(1);
        ft.play();
    }

    @Override
    public Parent getRoot() {
        return root;
    }
}