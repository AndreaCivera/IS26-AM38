package it.polimi.ingsw.am38.guiTom.CreateLobbyView;

import it.polimi.ingsw.am38.guiTom.GameView;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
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

        // ... (campi numero e nomi giocatori come prima) ...
        Label lblNumero = new Label("Numero Giocatori:");
        TextField tfNumero = new TextField();
        grid.add(lblNumero, 0, 1);
        grid.add(tfNumero, 1, 1);

        Label lblNomi = new Label("Nomi Giocatori:");
        TextField tfNomi = new TextField();
        grid.add(lblNomi, 0, 2);
        grid.add(tfNomi, 1, 2);

        // --- SEZIONE PULSANTI ---

        Button btnConfirm = new Button("Conferma");
        Button btnBack = new Button("Back");

        // Creiamo un HBox per mettere i pulsanti uno accanto all'altro
        HBox hbButtons = new HBox(10); // 10 è lo spazio tra i pulsanti
        hbButtons.setAlignment(Pos.CENTER_RIGHT); // Allinea i pulsanti a destra della cella
        hbButtons.getChildren().addAll(btnConfirm, btnBack);

        // Aggiungiamo l'HBox alla griglia (colonna 1, riga 4)
        grid.add(hbButtons, 1, 4);

        // Azioni dei pulsanti
        btnConfirm.setOnAction(e -> {
            controller.handleLoading();
            System.out.println("Lobby creata!");
        });

        btnBack.setOnAction(e -> {
            controller.handleMenuForm();
        });

        // 5. Preparazione della Scena
        root.getChildren().add(grid);

    }


    @Override
    public Parent getRoot() {
        return root;
    }
}
