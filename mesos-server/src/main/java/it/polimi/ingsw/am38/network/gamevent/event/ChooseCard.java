package it.polimi.ingsw.am38.network.gamevent.event;

import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;

import java.util.List;

/**
 * Represents an event produced when a player chooses cards.
 *
 * <p>This event contains the player {@link Totem} and the lists of selected
 * character and building cards. It is sent from the network layer to the game
 * event processing pipeline so that the chosen cards can be applied to the game
 * controller.</p>
 */
public class ChooseCard extends GameEvent {
    private final List<CardDTO> characterCards;
    private final List<CardDTO> buildingCards;
    private final Totem totem;

    /**
     * Creates a new choose-card event.
     *
     * @param totem the totem of the player who chose the cards
     * @param characterCards the selected character cards
     * @param buildingCards the selected building cards
     */
    public ChooseCard(Totem totem, List<CardDTO> characterCards, List<CardDTO> buildingCards) {
        this.characterCards = characterCards;
        this.buildingCards = buildingCards;
        this.totem = totem;
    }

    /**
     * Returns the selected character cards.
     *
     * @return the selected character cards
     */
    public List<CardDTO> getCharacterCards() {
        return characterCards;
    }

    /**
     * Returns the selected building cards.
     *
     * @return the selected building cards
     */
    public List<CardDTO> getBuildingCards() {
        return buildingCards;
    }

    /**
     * Returns the totem of the player who chose the cards.
     *
     * @return the player's totem
     */
    public Totem getTotem() {
        return totem;
    }
}