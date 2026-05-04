package it.polimi.ingsw.am38.network.game.gamevent.event;

import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.board.playerHand.Totem;

import it.polimi.ingsw.am38.utilities.CardId;

import java.util.List;

public class ChooseCard extends GameEvent {
    private final List<CardDTO> characterCards;
    private final List<CardDTO> buildingCards;
    private final Totem  totem;

    public ChooseCard(Totem totem, List<CardDTO> characterCards, List<CardDTO> buildingCards) {
        this.characterCards = characterCards;
        this.buildingCards = buildingCards;
        this.totem = totem;
    }

    public List<CardDTO> getCharacterCards() {
        return characterCards;
    }

    public List<CardDTO> getBuildingCards() {
        return buildingCards;
    }

    public Totem getTotem() {
        return totem;
    }
}
