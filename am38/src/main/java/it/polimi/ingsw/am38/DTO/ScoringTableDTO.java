package it.polimi.ingsw.am38.DTO;

import it.polimi.ingsw.am38.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.board.playerHand.ScoringTable;
import it.polimi.ingsw.am38.card.characters.CharacterType;
import it.polimi.ingsw.am38.utilities.Invention;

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
