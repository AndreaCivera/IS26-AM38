package it.polimi.ingsw.am38.client.network.virtualmodel;


import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import it.polimi.ingsw.am38.model.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.model.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.model.card.characters.Invention;
import java.util.Map;

public class VirtualScoringTable  {
    private FoodPoint foodPoints;
    private PrestigePoint prestigePoints;
    private final Map<CharacterType, Integer> numOfCharacters;
    private final Map<Invention, Integer> numOfInventions;

    public VirtualScoringTable(FoodPoint foodPoints, PrestigePoint prestigePoints,
                               Map<CharacterType, Integer> numOfCharacters, Map<Invention, Integer> numOfInventions ) {
        this.foodPoints = foodPoints;
        this.prestigePoints = prestigePoints;
        this.numOfCharacters = numOfCharacters;
        this.numOfInventions = numOfInventions;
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

    public void addCharacter(CharacterType type) {
        numOfCharacters.put(type, numOfCharacters.getOrDefault(type, 0) + 1);
    }


}
