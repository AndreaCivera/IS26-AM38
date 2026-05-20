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

        // 🌅 BACKGROUND
        Pane background = createMesosBackground();

        // 📜 CARD
        VBox card = new VBox(15);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(30));
        card.setMaxWidth(350);

        card.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #f5e6c8, #e8d3a5);" +
                        "-fx-background-radius: 20;" +
                        "-fx-border-color: #8b5e3c;" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 20;"
        );

        // ✅ TITOLO
        Label title = new Label("CREATE GAME");
        title.setStyle(
                "-fx-font-size: 28px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #5a3e2b;"
        );

        // ✅ CAMPI INPUT
        TextField tfNumero = createStyledField("Numero Giocatori (2-4)");
        TextField tfGameName = createStyledField("Nome Partita");

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: red;");

        // ✅ BOTTONI
        Button btnConfirm = createMesosButton("Conferma");
        Button btnBack = createMesosButton("Back");

        btnConfirm.setOnAction(e -> {
            String numeroText = tfNumero.getText();
            String gameName = tfGameName.getText();

            if (numeroText.isEmpty() || gameName.isEmpty()) {
                errorLabel.setText("Inserisci tutti i campi");
                return;
            }

            try {
                int numero = Integer.parseInt(numeroText);

                if (numero < 2 || numero > 4) {
                    errorLabel.setText("Numero giocatori deve essere tra 2 e 4");
                    return;
                }

                // ✅ chiamata controller
                controller.handleCreateGame(numeroText, gameName);

            } catch (NumberFormatException ex) {
                errorLabel.setText("Numero giocatori non valido");
            }
        });

        btnBack.setOnAction(e -> controller.handleMenuForm());

        HBox buttons = new HBox(10, btnConfirm, btnBack);
        buttons.setAlignment(Pos.CENTER);

        card.getChildren().addAll(title, tfNumero, tfGameName, errorLabel, buttons);

        root.getChildren().addAll(background, card);

        playFadeIn(card);
    }

    // 🌅 BACKGROUND
    private Pane createMesosBackground() {

        Pane pane = new Pane();

        LinearGradient gradient = new LinearGradient(
                0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#3b2a1a")),
                new Stop(1, Color.web("#c49a6c"))
        );

        pane.setBackground(new Background(new BackgroundFill(gradient, null, null)));

        return pane;
    }

    // 📥 INPUT
    private TextField createStyledField(String placeholder) {

        TextField tf = new TextField();
        tf.setPromptText(placeholder);

        tf.setStyle(
                "-fx-background-color: rgba(255,255,255,0.8);" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-radius: 10;" +
                        "-fx-border-color: #8b5e3c;" +
                        "-fx-padding: 8;"
        );

        return tf;
    }

    // 🎯 BOTTONI
    private Button createMesosButton(String text) {

        Button button = new Button(text);

        button.setStyle(
                "-fx-background-color: linear-gradient(#a97142, #8b5e3c);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 10;"
        );

        ScaleTransition hover = new ScaleTransition(Duration.millis(150), button);
        hover.setToX(1.08);
        hover.setToY(1.08);
        hover.setInterpolator(Interpolator.EASE_BOTH);

        button.setOnMouseEntered(e -> hover.playFromStart());

        button.setOnMouseExited(e -> {
            button.setScaleX(1);
            button.setScaleY(1);
        });

        return button;
    }

    // ✨ ANIMAZIONE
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