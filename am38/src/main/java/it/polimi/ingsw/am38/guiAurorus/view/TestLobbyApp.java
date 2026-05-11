package it.polimi.ingsw.am38.guiAurorus.view;

import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import static it.polimi.ingsw.am38.board.playerHand.ColorType.*;
public class TestLobbyApp extends Application {

    @Override
    public void start(Stage stage){
        LobbyView lobbyView = new LobbyView();

        Scene scene = new Scene(lobbyView.getRoot(), 600, 500);
        stage.setTitle("Lobby Test");
        stage.setScene(scene);
        stage.show();

        lobbyView.addPlayer(new VirtualTotem(BLACK, "Aurora", null));
        lobbyView.addPlayer(new VirtualTotem(CYAN, "Marco", null));
        lobbyView.addPlayer(new VirtualTotem(YELLOW, "Andrea", null));
        lobbyView.addPlayer(new VirtualTotem(ORANGE, "Tom", null));
    }

    public static void main(String[] args) {
        launch();
    }
}
