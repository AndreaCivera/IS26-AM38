package it.polimi.ingsw.am38.network.servermessage;

/**
 * Represents a server update confirming that the client has quit the current lobby.
 *
 * <p>This message is sent by the server after processing a client request to leave
 * the current lobby or game. The client uses it to reset its local state and return
 * to a disconnected or initial view state.</p>
 */
public class QuitFromLobbyUpdate extends ServerMessage {

    /**
     * Creates a new quit-from-lobby update.
     */
    public QuitFromLobbyUpdate() {
    }
}