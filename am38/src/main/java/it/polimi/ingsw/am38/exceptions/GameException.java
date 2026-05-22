package it.polimi.ingsw.am38.exceptions;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.ErrorType;


@JsonIgnoreProperties({
        "stackTrace",
        "cause",
        "suppressed",
        "localizedMessage"
})

public class GameException extends RuntimeException {

    private final ErrorType errorType;
    private final Totem totem;

    @JsonCreator
    public GameException(
            @JsonProperty("message") String message,
            @JsonProperty("errorType") ErrorType errorType,
            @JsonProperty("totem") Totem totem
    ) {
        super(message);
        this.errorType = errorType;
        this.totem = totem;
    }

    public ErrorType getErrorType() {
        return errorType;
    }

    public Totem getTotem() {
        return totem;
    }
}
