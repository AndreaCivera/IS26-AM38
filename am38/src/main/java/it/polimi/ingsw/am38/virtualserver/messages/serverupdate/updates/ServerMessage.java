
package it.polimi.ingsw.am38.virtualserver.messages.serverupdate.updates;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import it.polimi.ingsw.am38.board.playerHand.Totem;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type"
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = NewPlayerConnectedUpdate.class, name = "NEW_PLAYER_CONNECTED"),
        @JsonSubTypes.Type(value = PlayerTurnStartedUpdate.class, name = "PLAYER_TURN_STARTED"),
        @JsonSubTypes.Type(value = RoundEndedUpdate.class, name = "ROUND_ENDED"),
        @JsonSubTypes.Type(value = EndGameScoringUpdate.class, name = "END_GAME_SCORING"),
        @JsonSubTypes.Type(value = AllGameUpdate.class, name = "ALL_GAME_UPDATE"),
        @JsonSubTypes.Type(value = SetPositionUpdate.class, name = "SET_POSITION")
})
public abstract class ServerMessage {

    private Totem receiver;

    protected ServerMessage() {
        // necessario per Jackson
    }

    public ServerMessage(Totem receiver) {
        this.receiver = receiver;
    }

    public Totem getReceiver() {
        return receiver;
    }
}
