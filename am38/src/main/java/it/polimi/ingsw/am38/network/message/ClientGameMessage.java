package it.polimi.ingsw.am38.network.message;

import it.polimi.ingsw.am38.DTO.CardDTO;

import java.util.List;

public class ClientGameMessage extends ClientMessage {
    private final List<CardDTO> selectedCharacters;
    private final List<CardDTO> selectedBuilding;

    public ClientGameMessage(List<CardDTO> selectedCharacters, List<CardDTO> selectedBuilding) {
        this.selectedCharacters = selectedCharacters;
        this.selectedBuilding = selectedBuilding;
    }

    public List<CardDTO> getSelectedCharacters() {
        return selectedCharacters;
    }

    public List<CardDTO> getSelectedBuilding() {
        return selectedBuilding;
    }

}
