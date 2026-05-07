package it.polimi.ingsw.am38.network.message;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.DTO.CardDTO;

import java.util.List;

public class ChooseCardMessage extends ClientMessage {

    private final List<CardDTO> characterCard;
    private final List<CardDTO> buildingCard;

    @JsonCreator
    public ChooseCardMessage(
            @JsonProperty("characterCard") List<CardDTO> characterCard,
            @JsonProperty("buildingCard") List<CardDTO> buildingCard
    ) {
        this.characterCard = characterCard;
        this.buildingCard = buildingCard;
    }

    public List<CardDTO> getCharacterCard() {
        return characterCard;
    }

    public List<CardDTO> getBuildingCard() {
        return buildingCard;
    }
}