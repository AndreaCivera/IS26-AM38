package it.polimi.ingsw.am38.network.message;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.DTO.CardDTO;

import java.util.List;

/**
 * Represents a client message containing the cards chosen by a player.
 *
 * <p>This message is sent by the client when the player selects character and/or
 * building cards from the available cards. The server receives the selected card
 * DTOs and forwards the choice to the game event processing pipeline.</p>
 *
 * <p>The constructor is annotated for Jackson deserialization, allowing the message
 * to be reconstructed from a JSON payload containing the {@code characterCard} and
 * {@code buildingCard} properties.</p>
 */
public class ChooseCardMessage extends ClientMessage {

    private final List<CardDTO> characterCard;
    private final List<CardDTO> buildingCard;

    /**
     * Creates a new choose-card message.
     *
     * @param characterCard the selected character cards
     * @param buildingCard the selected building cards
     */
    @JsonCreator
    public ChooseCardMessage(
            @JsonProperty("characterCard") List<CardDTO> characterCard,
            @JsonProperty("buildingCard") List<CardDTO> buildingCard
    ) {
        this.characterCard = characterCard;
        this.buildingCard = buildingCard;
    }

    /**
     * Returns the selected character cards.
     *
     * @return the selected character cards
     */
    public List<CardDTO> getCharacterCard() {
        return characterCard;
    }

    /**
     * Returns the selected building cards.
     *
     * @return the selected building cards
     */
    public List<CardDTO> getBuildingCard() {
        return buildingCard;
    }
}