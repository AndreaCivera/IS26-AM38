package it.polimi.ingsw.am38.client.virtualmodel;


import it.polimi.ingsw.am38.board.playerHand.*;
import it.polimi.ingsw.am38.card.characters.CharacterType;
import it.polimi.ingsw.am38.utilities.CardId;
import it.polimi.ingsw.am38.utilities.Invention;
import java.util.Map;

import static it.polimi.ingsw.am38.utilities.CardId.isCharacter;

public class VirtualScoringTable  {

    private VirtualModifierTable modifiers;
    private FoodPoint foodPoints;
    private PrestigePoint prestigePoints;
    private Map<CharacterType, Integer> numOfCharacters;
    private Map<Invention, Integer> numOfInventions;
    private Integer buildingDiscountPoints;

    public VirtualScoringTable(VirtualModifierTable modifiers, FoodPoint foodPoints, PrestigePoint prestigePoints,
                               Map<CharacterType, Integer> numOfCharacters,
                               Map<Invention, Integer> numOfInventions, Integer buildingDiscountPoints) {
        this.modifiers = modifiers;
        this.foodPoints = foodPoints;
        this.prestigePoints = prestigePoints;
        this.numOfCharacters = numOfCharacters;
        this.numOfInventions = numOfInventions;
        this.buildingDiscountPoints = buildingDiscountPoints;
    }

    public VirtualModifierTable getModifiers() {
        return modifiers;
    }

    public PrestigePoint getPrestigePoints() {
        return prestigePoints;
    }

    public FoodPoint getFoodPoints() {
        return foodPoints;
    }

    public int getTotalCharacters() {
        int total = 0;
        for (Integer count : numOfCharacters.values()) {
            total += count;
        }
        return total;
    }

    public Integer getNumOfCharacters(CharacterType type){
        return numOfCharacters.get(type);
    }
    public Integer getNumofInventions(Invention invention){
        return numOfInventions.getOrDefault( invention, 0);
    }

    public Map<CharacterType, Integer> getNumOfCharactersMap() {
        return numOfCharacters;
    }

    public Map<Invention, Integer> getNumOfInventionsMap() {
        return numOfInventions;
    }

    public void setPrestigePoints(PrestigePoint prestigePoints) {
        this.prestigePoints = prestigePoints;
    }

    public void setFoodPoints(FoodPoint foodPoints) {
        this.foodPoints = foodPoints;
    }

    public void addInvention(Invention invention) {
        numOfInventions.put(
                invention,
                numOfInventions.getOrDefault(invention, 0) + 1
        );
    }

    public void addCharacters(Map<CharacterType, Integer> toAdd) {
        for (Map.Entry<CharacterType, Integer> entry : toAdd.entrySet()) {
            CharacterType type = entry.getKey();
            Integer value = entry.getValue();

            numOfCharacters.put(type,
                    numOfCharacters.getOrDefault(type, 0) + value);
        }
    }

    public void addCharacter(CharacterType type) {
        numOfCharacters.put(type, numOfCharacters.getOrDefault(type, 0) + 1);
    }


}
