package it.polimi.ingsw.am38.network.servermessage;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.DTO.TotemDTO;

import java.util.List;

/**
 * Represents a server update notifying clients about a card choice.
 *
 * <p>This update contains the cards involved in the choice, the totem of the player
 * associated with the choice and the updated food and prestige points of that player.</p>
 *
 * <p>The constructor is annotated for Jackson deserialization, allowing the update
 * to be reconstructed from a JSON payload containing the {@code chosenCard},
 * {@code playerTotem}, {@code foodpoints} and {@code prestigepoints} properties.</p>
 */
public class ChooseCardUpdate extends ServerMessage {

    private final List<CardDTO> chosenCard;
    private final TotemDTO playerTotem;
    private final Integer newPrestigePoints;
    private final Integer newFoodPoints;

    /**
     * Creates a new choose-card update.
     *
     * @param chosenCard the list of cards involved in the choice
     * @param playerTotem the DTO representing the player associated with the choice
     * @param newFoodPoints the updated amount of food points of the player
     * @param newPrestigePoints the updated amount of prestige points of the player
     */
    @JsonCreator
    public ChooseCardUpdate(
            @JsonProperty("chosenCard") List<CardDTO> chosenCard,
            @JsonProperty("playerTotem") TotemDTO playerTotem,
            @JsonProperty("foodpoints") Integer newFoodPoints,
            @JsonProperty("prestigepoints") Integer newPrestigePoints
    ) {
        this.chosenCard = chosenCard;
        this.playerTotem = playerTotem;
        this.newFoodPoints = newFoodPoints;
        this.newPrestigePoints = newPrestigePoints;
    }

    /**
     * Returns the cards involved in the choice.
     *
     * @return the chosen card DTOs
     */
    public List<CardDTO> getChosenCard() {
        return chosenCard;
    }

    /**
     * Returns the player associated with the choice.
     *
     * @return the player's totem DTO
     */
    public TotemDTO getPlayerTotem() {
        return playerTotem;
    }

    /**
     * Returns the updated amount of food points of the player.
     *
     * @return the updated food points
     */
    public Integer getNewFoodPoints() {
        return newFoodPoints;
    }

    /**
     * Returns the updated amount of prestige points of the player.
     *
     * @return the updated prestige points
     */
    public Integer getNewPrestigePoints() {
        return newPrestigePoints;
    }
}