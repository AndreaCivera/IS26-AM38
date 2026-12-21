package it.polimi.ingsw.am38.DTO;

import it.polimi.ingsw.am38.model.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.model.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import it.polimi.ingsw.am38.model.card.characters.Invention;

import java.io.Serializable;
import java.util.Map;

/**
 * Serializable snapshot of a player's scoring table.
 *
 * @param modifiers the active scoring modifiers
 * @param foodPoints the current food points
 * @param prestigePoints the current prestige points
 * @param numOfCharacters the character counts grouped by type
 * @param numOfInventions the invention counts grouped by type
 * @param buildingDiscountPoints the current building discount value
 */
public record ScoringTableDTO(
        ModifierDTO modifiers,

        FoodPoint foodPoints,
        PrestigePoint prestigePoints,

        Map<CharacterType, Integer> numOfCharacters,
        Map<Invention, Integer> numOfInventions,

        Integer buildingDiscountPoints
) implements Serializable {
}