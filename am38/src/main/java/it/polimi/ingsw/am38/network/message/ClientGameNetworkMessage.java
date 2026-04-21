package it.polimi.ingsw.am38.network.message;

public class ClientGameNetworkMessage extends ClientNetworkMessage {
    private final String jsonGameMessage;

    public ClientGameNetworkMessage(String jsonGameMessage) {
        this.jsonGameMessage = jsonGameMessage;
    }

    public String getJsonGameMessage() {
        return jsonGameMessage;
    }
}
