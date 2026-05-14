package it.polimi.ingsw.am38.network.game.gamevent.event;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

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