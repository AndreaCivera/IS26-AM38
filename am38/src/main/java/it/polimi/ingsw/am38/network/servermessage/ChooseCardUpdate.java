package it.polimi.ingsw.am38.network.servermessage;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.DTO.TotemDTO;

import java.util.List;

public class ChooseCardUpdate extends ServerMessage {

    private final List<CardDTO> chosenCard;
    private final TotemDTO playerTotem;

    @JsonCreator
    public ChooseCardUpdate(
            @JsonProperty("chosenCard") List<CardDTO> chosenCard,
            @JsonProperty("playerTotem") TotemDTO playerTotem
    ) {
        this.chosenCard = chosenCard;
        this.playerTotem = playerTotem;
    }

    public List<CardDTO> getChosenCard() {
        return chosenCard;
    }

    public TotemDTO getPlayerTotem() {
        return playerTotem;
    }
}