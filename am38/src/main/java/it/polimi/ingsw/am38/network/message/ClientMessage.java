package it.polimi.ingsw.am38.network.message;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

/**
 * Represents a generic message sent by a client.
 *
 * <p>This class is the common superclass for all client message types handled by
 * the network layer. Jackson uses the {@code type} property in the serialized JSON
 * representation to determine which concrete subclass must be instantiated during
 * deserialization.</p>
 *
 * <p>Each supported client message subclass is registered through {@link JsonSubTypes}
 * with the corresponding message type name expected in the JSON payload.</p>
 */
@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = Ping.class, name = "PING"),
        @JsonSubTypes.Type(value = AddPlayerMessage.class, name = "ADD_PLAYER_MESSAGE"),
        @JsonSubTypes.Type(value = ReadyToPlayMessage.class, name = "READY_TO_PLAY_MESSAGE"),
        @JsonSubTypes.Type(value = SetPositionMessage.class, name = "SET_POSITION_MESSAGE"),
        @JsonSubTypes.Type(value = ChooseCardMessage.class, name = "CHOOSE_CARD_MESSAGE"),
        @JsonSubTypes.Type(value = SelectLobbyGameMessage.class, name = "SELECT_LOBBY_GAME"),
        @JsonSubTypes.Type(value = ShowGameLobbyMessage.class, name = "SHOW_GAME_LOBBY"),
        @JsonSubTypes.Type(value = ShowPlayerInLobbyMessage.class, name = "SHOW_PLAYER_IN_LOBBY"),
        @JsonSubTypes.Type(value = ReconnectMessage.class, name = "RECONNECT"),
        @JsonSubTypes.Type(value = AddNewGameLobbyMessage.class, name = "ADD_NEW_GAME_LOBBY"),
        @JsonSubTypes.Type(value = QuitFromGameMessage.class, name = "QUIT"),
        @JsonSubTypes.Type(value = DBScoringMessage.class, name = "DATABASE")
})
public abstract class ClientMessage {
}