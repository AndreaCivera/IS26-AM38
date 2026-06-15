
package it.polimi.ingsw.am38.network.servermessage;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type"
)

@JsonSubTypes({
        @JsonSubTypes.Type(value = NewPlayerConnectedUpdate.class, name = "NEW_PLAYER_CONNECTED"),
        @JsonSubTypes.Type(value = DatabaseScoringUpdate.class, name = "DB_SCORING" ),
        @JsonSubTypes.Type(value = NewPlayerStateUpdate.class, name = "NEW_PLAYER_STATE"),
        @JsonSubTypes.Type(value = RoundEndedUpdate.class, name = "ROUND_ENDED"),
        @JsonSubTypes.Type(value = EndGameScoringUpdate.class, name = "END_GAME_SCORING"),
        @JsonSubTypes.Type(value = SetPositionUpdate.class, name = "SET_POSITION"),
        @JsonSubTypes.Type(value = ChooseCardUpdate.class, name = "CHOOSE_CARD"),
        @JsonSubTypes.Type(value = ErrorGameMessage.class, name = "ERROR"),
        @JsonSubTypes.Type(value = AcceptedConnectionUpdate.class, name = "ACCEPTED_CONNECTION"),
        @JsonSubTypes.Type(value = GameLobbyListUpdate.class, name = "GAME_LOBBY_LIST"),
        @JsonSubTypes.Type(value = PlayerInLobbyUpdate.class, name = "PLAYER_IN_LOBBY"),
        @JsonSubTypes.Type(value = Pong.class, name = "PONG"),
        @JsonSubTypes.Type(value = StartGameUpdate.class, name = "START_GAME"),
        @JsonSubTypes.Type(value = ErrorConnectionMessage.class, name = "CONNECTION_ERROR"),
        @JsonSubTypes.Type(value = EventEffectUpdate.class, name = "APPLY_EVENT"),
        @JsonSubTypes.Type(value = PlayerReconnectedUpdate.class, name= "PLAYER_RECONNECTED"),
        @JsonSubTypes.Type(value = PlayerDisconnectedUpdate.class, name = "PLAYER_DISCONNECTED"),
        @JsonSubTypes.Type(value = QuitFromLobbyUpdate.class, name = "QUIT_UPDATE"),
        @JsonSubTypes.Type(value = ReconnectionWaitingUpdate.class, name = "RECONNECTION_WAITING"),
        @JsonSubTypes.Type(value = ReconnectionAcceptedUpdate.class, name = "RECONNECTION_ACCEPTED"),
        @JsonSubTypes.Type(value = NewPlayerTurnUpdate.class, name = "NEW_PLAYER_TURN")
})

public abstract class ServerMessage {

    protected ServerMessage() {
        // necessario per Jackson
    }
}
