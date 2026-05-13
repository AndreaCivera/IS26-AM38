package it.polimi.ingsw.am38.DTO;

import it.polimi.ingsw.am38.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.card.characters.CharacterType;
import it.polimi.ingsw.am38.utilities.Invention;

import java.io.Serializable;
import java.util.Map;

public record PlayerHandDTO(
        TotemDTO totem,
        FoodPointDTO foodPoints,
        PrestigePointDTO prestigePoints,
        Integer totalCharacters,
        Map<CharacterType, Integer> charactersByType,
        Map<Invention, Integer> inventionsByType,
        Integer shamanStars,
        Integer buildingDiscountPoints,
        ModifierDTO modifiers
) implements Serializable {
}
