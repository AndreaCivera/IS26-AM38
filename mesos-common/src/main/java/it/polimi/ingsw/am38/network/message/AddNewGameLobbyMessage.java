package it.polimi.ingsw.am38.network.message;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.network.GameParameters;

/**
 * Represents a client message requesting the creation of a new game lobby.
 *
 * <p>This message contains the {@link GameParameters} used by the server to create
 * and register a new lobby game.</p>
 *
 * <p>The constructor is annotated for Jackson deserialization, allowing the message
 * to be reconstructed from a JSON payload containing the {@code gameParameters}
 * property.</p>
 */
public class AddNewGameLobbyMessage extends ClientMessage {

    private final GameParameters gameParameters;

    /**
     * Creates a new add-new-game-lobby message.
     *
     * @param gameParameters the parameters of the game lobby to create
     */
    @JsonCreator
    public AddNewGameLobbyMessage(
            @JsonProperty("gameParameters") GameParameters gameParameters
    ) {
        this.gameParameters = gameParameters;
    }

    /**
     * Returns the parameters of the game lobby to create.
     *
     * @return the game lobby parameters
     */
    public GameParameters getGameParameters() {
        return gameParameters;
    }
}