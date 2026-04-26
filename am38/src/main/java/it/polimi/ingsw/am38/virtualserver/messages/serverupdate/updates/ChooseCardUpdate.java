package it.polimi.ingsw.am38.virtualserver.messages.serverupdate.updates;

import it.polimi.ingsw.am38.virtualview.DTO.CardDTO;
import it.polimi.ingsw.am38.virtualview.DTO.TotemDTO;

import java.util.List;

public class ChooseCardUpdate extends ServerMessage {
    private final List<CardDTO> chosenCard;
    private final TotemDTO playerTotem;

    public ChooseCardUpdate(List<CardDTO> chosenCard, TotemDTO playerTotem) {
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
