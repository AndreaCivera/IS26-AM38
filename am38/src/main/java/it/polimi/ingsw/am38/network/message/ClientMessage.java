package it.polimi.ingsw.am38.network.message;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type"
)

@JsonSubTypes({
        @JsonSubTypes.Type(
                value = Ping.class,
                name = "PING"
        ),
        @JsonSubTypes.Type(
                value = AddPlayerMessage.class,
                name = "ADD_PLAYER_MESSAGE"
        ),
        @JsonSubTypes.Type(
                value = ReadyToPlayMessage.class,
                name = "READY_TO_PLAY_MESSAGE"
        ),
        @JsonSubTypes.Type(
                value = SetPositionMessage.class,
                name = "SET_POSITION_MESSAGE"
        ),
        @JsonSubTypes.Type(
                value = ChooseCardMessage.class,
                name = "CHOOSE_CARD_MESSAGE"
        ),
        @JsonSubTypes.Type(
                value = SelectLobbyGameMessage.class,
                name = "SELECT_GAME_MESSAGE"
        ),
})

public abstract class ClientMessage {
}
