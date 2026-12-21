package it.polimi.ingsw.am38.network.gamevent.event;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

/**
 * Represents a generic event sent by a client to the server during the game.
 *
 * <p>This class is the common superclass for all game event types. Jackson uses the
 * {@code type} property in the serialized JSON representation to determine which
 * concrete subclass must be instantiated during deserialization.</p>
 *
 * <p>Each supported event subclass is registered through {@link JsonSubTypes} with
 * the corresponding event type name expected in the JSON payload.</p>
 */
@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type"
)
@JsonSubTypes({
        @JsonSubTypes.Type(
                value = AddSocketPlayer.class,
                name = "ADD_SOCKET_PLAYER"
        ),
        @JsonSubTypes.Type(
                value = ChooseCard.class,
                name = "CHOOSE_CARD"
        ),
        @JsonSubTypes.Type(
                value = ReadyToPlay.class,
                name = "READY_TO_PLAY"
        ),
        @JsonSubTypes.Type(
                value = SetPosition.class,
                name = "SET_POSITION"
        ),
        @JsonSubTypes.Type(
                value = PlayerDisconnected.class,
                name = "PLAYER_DISCONNECTED"
        ),
        @JsonSubTypes.Type(
                value = AddRmiPlayer.class,
                name = "ADD_RMI_PLAYER"
        ),
        @JsonSubTypes.Type(
                value = PlayerReconnected.class,
                name = "PLAYER_RECONNECTED"
        ),
})
public abstract class GameEvent {
}