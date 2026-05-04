package it.polimi.ingsw.am38.network.message;

import it.polimi.ingsw.am38.DTO.CardDTO;

import java.util.List;

public class ChooseCardMessage extends ClientMessage{
    private final List<CardDTO> characterCard;
    private final List<CardDTO> buildingCard;

    public ChooseCardMessage(List<CardDTO> characterCard, List<CardDTO> buildingCard) {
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
