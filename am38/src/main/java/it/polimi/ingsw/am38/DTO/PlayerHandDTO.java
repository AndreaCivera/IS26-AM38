package it.polimi.ingsw.am38.DTO;

import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import it.polimi.ingsw.am38.model.card.characters.Invention;

import java.io.Serializable;
import java.util.Map;

/**
 * Serializable snapshot of a player's hand and scoring state.
 *
 * @param totem the player identity
 * @param foodPoints the current food points
 * @param prestigePoints the current prestige points
 * @param totalCharacters the total number of characters owned
 * @param charactersByType the character counts grouped by type
 * @param inventionsByType the invention counts grouped by type
 * @param shamanStars the total shaman star value
 * @param buildingDiscountPoints the current building discount value
 * @param modifiers the active client-relevant modifiers
 */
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