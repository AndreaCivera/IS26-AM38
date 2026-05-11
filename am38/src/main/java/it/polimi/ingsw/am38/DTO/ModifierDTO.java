package it.polimi.ingsw.am38.DTO;

import java.io.Serializable;

public record ModifierDTO(
        Boolean extraCard,
        Integer builderDiscount,
        Integer shamanStars
) implements Serializable {
}
