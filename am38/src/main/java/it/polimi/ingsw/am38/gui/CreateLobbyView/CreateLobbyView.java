package it.polimi.ingsw.am38.gui.CreateLobbyView;

import it.polimi.ingsw.am38.gui.GameView;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
<<<<<<< Updated upstream
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
=======
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
>>>>>>> Stashed changes

public class CreateLobbyView implements GameView {

    private final StackPane root;

    public CreateLobbyView(CreateLobbyController controller) {

        root = new StackPane();

<<<<<<< Updated upstream
        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(25));

        // ✅ NUMERO GIOCATORI
        Label lblNumero = new Label("Numero Giocatori:");
        TextField tfNumero = new TextField();
        tfNumero.setPromptText("es. 2-4");

        grid.add(lblNumero, 0, 1);
        grid.add(tfNumero, 1, 1);


        Label lblGameName = new Label("Nome Partita:");
        TextField tfGameName = new TextField();
        tfGameName.setPromptText("es. Partita1");

        grid.add(lblGameName, 0, 2);
        grid.add(tfGameName, 1, 2);

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: red;");
        grid.add(errorLabel, 1, 3);

        Button btnConfirm = new Button("Conferma");
        btnConfirm.setOnAction(e -> controller.handleCreateGame());
        Button btnBack = new Button("Back");


        HBox hbButtons = new HBox(10);
        hbButtons.setAlignment(Pos.CENTER_RIGHT);
        hbButtons.getChildren().addAll(btnConfirm, btnBack);

        grid.add(hbButtons, 1, 4);

        btnConfirm.setOnAction(e -> {

            String numeroText = tfNumero.getText();
            String gameName = tfGameName.getText();

            // ✅ validazione base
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

                // ✅ chiamata controller CORRETTA
                controller.handleCreateGame(numeroText, gameName);

            } catch (NumberFormatException ex) {
                errorLabel.setText("Numero giocatori non valido");
            }
=======
        // 🌅 BACKGROUND "MESOS"
        Pane background = createMesosBackground();

        // 📜 CARD CENTRALE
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

        // ✅ CAMPI
        TextField tfNumero = createStyledField("Numero Giocatori");
        TextField tfNomi = createStyledField("Nomi Giocatori");

        // ✅ BOTTONI
        Button btnConfirm = createMesosButton("Conferma");
        Button btnBack = createMesosButton("Back");

        btnConfirm.setOnAction(e -> {
            controller.handleLoading();
            System.out.println("Game creato!");
>>>>>>> Stashed changes
        });

        btnBack.setOnAction(e ->
                controller.handleMenuForm()
        );

<<<<<<< Updated upstream
        root.getChildren().add(grid);
    }

=======
        HBox buttons = new HBox(10, btnConfirm, btnBack);
        buttons.setAlignment(Pos.CENTER);

        card.getChildren().addAll(title, tfNumero, tfNomi, buttons);

        root.getChildren().addAll(background, card);

        playFadeIn(card);
    }

    // 🌅 BACKGROUND STILE MESOS
    private Pane createMesosBackground() {

        Pane pane = new Pane();

        LinearGradient gradient = new LinearGradient(
                0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#3b2a1a")),   // marrone scuro
                new Stop(1, Color.web("#c49a6c"))    // sabbia
        );

        pane.setBackground(new Background(new BackgroundFill(gradient, null, null)));

        return pane;
    }

    // 📥 CAMPi INPUT STILIZZATI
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

    // 🎯 BOTTONI STILE GIOCO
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

    // ✨ ANIMAZIONE ENTRATA
    private void playFadeIn(VBox node) {

        node.setOpacity(0);

        FadeTransition ft = new FadeTransition(Duration.seconds(1), node);
        ft.setToValue(1);
        ft.play();
    }

>>>>>>> Stashed changes
    @Override
    public Parent getRoot() {
        return root;
    }
}