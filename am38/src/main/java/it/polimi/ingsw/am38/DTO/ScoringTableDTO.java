package it.polimi.ingsw.am38.DTO;

import it.polimi.ingsw.am38.model.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.model.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import it.polimi.ingsw.am38.model.card.characters.Invention;

import java.io.Serializable;
import java.util.Map;

public record ScoringTableDTO(
        ModifierDTO modifiers,

        FoodPoint foodPoints,
        PrestigePoint prestigePoints,

        Map<CharacterType, Integer> numOfCharacters,
        Map<Invention, Integer> numOfInventions,

        Integer buildingDiscountPoints
) implements Serializable {
}
