package it.polimi.ingsw.am38.DTO;

import java.io.Serializable;

/**
 * Serializable snapshot of player modifiers relevant to client rendering.
 *
 * @param extraCard whether an extra-card effect is active
 * @param builderDiscount the current building cost discount
 * @param shamanStars the total shaman star value
 */
public record ModifierDTO(
        Boolean extraCard,
        Integer builderDiscount,
        Integer shamanStars
) implements Serializable {
}