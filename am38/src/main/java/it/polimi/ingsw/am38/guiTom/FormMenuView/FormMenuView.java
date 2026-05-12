package it.polimi.ingsw.am38.guiTom.FormMenuView;

import it.polimi.ingsw.am38.guiTom.GameView;
import it.polimi.ingsw.am38.guiTom.Menu.MainMenuController;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class FormMenuView implements GameView {

    private final StackPane root;

    public FormMenuView(FormMenuController controller) {


        root = new StackPane();

        Button createLobbyButton = new Button("Create Lobby");
        createLobbyButton.setOnAction(e -> controller.handleCreateLobby());

        Button joinLobbyButton = new Button("Join Lobby");
        joinLobbyButton.setOnAction(e -> controller.handleJoinLobby());

        Button getGames = new Button("Get Games");
        getGames.setOnAction(e -> controller.handleGetGames());

        Button menuButton = new Button("Back to menu");
        menuButton.setOnAction(e -> controller.handleMenu());

        VBox vbox = new VBox(50, createLobbyButton, joinLobbyButton, getGames, menuButton);
        vbox.setAlignment(Pos.CENTER);
        root.getChildren().add(vbox);

    }


    @Override
    public Parent getRoot() {
        return root;
    }
}
