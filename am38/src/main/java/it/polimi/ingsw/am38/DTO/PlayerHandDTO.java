package it.polimi.ingsw.am38.DTO;

import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import it.polimi.ingsw.am38.model.card.characters.Invention;

import java.io.Serializable;
import java.util.Map;

public record PlayerHandDTO(
        TotemDTO totem,
        Integer foodPoints,
        Integer prestigePoints,
        Integer totalCharacters,
        Map<CharacterType, Integer> charactersByType,
        Map<Invention, Integer> inventionsByType,
        Integer shamanStars,
        Integer buildingDiscountPoints,
        ModifierDTO modifiers
) implements Serializable {
}
