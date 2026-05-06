package it.polimi.ingsw.am38;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.am38.network.server.LobbyGameManager;
import it.polimi.ingsw.am38.network.servermessage.GameLobbyListUpdate;
import it.polimi.ingsw.am38.network.servermessage.ServerMessage;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        ServerMessage message = new GameLobbyListUpdate(LobbyGameManager.getAllGamesAsList());

        System.out.println(mapper.writeValueAsString(message));
    }
}
