package it.polimi.ingsw.am38.gui.CreateLobbyView;

import it.polimi.ingsw.am38.gui.GameView;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

public class CreateLobbyView implements GameView {

    private final StackPane root;

    public CreateLobbyView(CreateLobbyController controller) {

        root = new StackPane();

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

        // =========================
        // ✅ AZIONI
        // =========================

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
        });

        btnBack.setOnAction(e ->
                controller.handleMenuForm()
        );

        root.getChildren().add(grid);
    }

    @Override
    public Parent getRoot() {
        return root;
    }
}