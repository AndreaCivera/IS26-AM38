package it.polimi.ingsw.am38.network.servermessage;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.network.GameParameters;

import java.util.List;

/**
 * Represents a server update containing the list of available game lobbies.
 *
 * <p>This update is sent to the client in response to a lobby-list request.
 * It contains the {@link GameParameters} of the lobby games currently available
 * on the server.</p>
 *
 * <p>The constructor is annotated for Jackson deserialization, allowing the update
 * to be reconstructed from a JSON payload containing the {@code gameList} property.</p>
 */
public class GameLobbyListUpdate extends ServerMessage {

    private final List<GameParameters> gameList;

    /**
     * Creates a new game-lobby-list update.
     *
     * @param gameList the list of available game lobby parameters
     */
    @JsonCreator
    public GameLobbyListUpdate(
            @JsonProperty("gameList") List<GameParameters> gameList
    ) {
        this.gameList = gameList;
    }

    /**
     * Returns the list of available game lobby parameters.
     *
     * @return the available game lobby list
     */
    public List<GameParameters> getGameList() {
        return gameList;
    }
}