package it.polimi.ingsw.am38.network.servermessage.messsageutils;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.am38.DTO.TotemDTO;

import java.io.Serializable;

/**
 * Represents the effect of an event on a specific player.
 *
 * <p>This class is used to describe the updated values produced by an event card
 * for a player identified by a {@link TotemDTO}. The effect contains the player's
 * updated prestige points and food points.</p>
 *
 * <p>The class is serializable and can be created from JSON through Jackson using
 * the annotated constructor.</p>
 */
public class EventEffect implements Serializable {

    private final TotemDTO totem;
    private final Integer newPrestigePoint;
    private final Integer newFoodPoint;

    /**
     * Creates a new event effect for the specified player.
     *
     * @param totem the DTO identifying the player affected by the event
     * @param newPrestigePoint the updated prestige points of the player
     * @param newFoodPoint the updated food points of the player
     */
    @JsonCreator
    public EventEffect(
            @JsonProperty("totem") TotemDTO totem,
            @JsonProperty("newPrestigePoint") Integer newPrestigePoint,
            @JsonProperty("newFoodPoint") Integer newFoodPoint
    ) {
        this.totem = totem;
        this.newPrestigePoint = newPrestigePoint;
        this.newFoodPoint = newFoodPoint;
    }

    /**
     * Returns the player affected by the event.
     *
     * @return the DTO identifying the affected player
     */
    public TotemDTO getTotem() {
        return totem;
    }

    /**
     * Returns the player's updated prestige points.
     *
     * @return the updated prestige points
     */
    public Integer getNewPrestigePoint() {
        return newPrestigePoint;
    }

    /**
     * Returns the player's updated food points.
     *
     * @return the updated food points
     */
    public Integer getNewFoodPoint() {
        return newFoodPoint;
    }
}