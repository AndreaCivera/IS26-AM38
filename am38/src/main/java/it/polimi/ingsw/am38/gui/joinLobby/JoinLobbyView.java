
package it.polimi.ingsw.am38.gui.joinLobby;

import it.polimi.ingsw.am38.gui.GameView;
import it.polimi.ingsw.am38.network.game.GameParameters;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.List;

public class JoinLobbyView implements GameView {

    private final StackPane root;

    public JoinLobbyView(JoinLobbyController controller) {

        root = new StackPane();
        /*
        root = new BorderPane();
        root.setPadding(new Insets(20));

        Label title = new Label("Available Games");
        title.setStyle("-fx-font-size: 20px;");

        VBox listBox = new VBox(10);
        listBox.setAlignment(Pos.CENTER);

        if (games.isEmpty()) {
            listBox.getChildren().add(new Label("No games available"));
        } else {
            for (GameParameters game : games) {

                Button gameButton = new Button(
                        game.gameName() + " (" + game.numberOfPlayers() + " players)"
                );

                gameButton.setOnAction(e ->
                        controller.handleSelectGame(game)
                );

                listBox.getChildren().add(gameButton);
            }
        }

        Button refresh = new Button("Refresh");
        refresh.setOnAction(e -> controller.refreshLobby());

        Button back = new Button("Back");
        back.setOnAction(e -> controller.handleBack());

        VBox bottom = new VBox(10, refresh, back);
        bottom.setAlignment(Pos.CENTER);

        root.setTop(title);
        root.setCenter(listBox);
        root.setBottom(bottom);

         */
    }

    @Override
    public Parent getRoot() {
        return root;
    }
}
