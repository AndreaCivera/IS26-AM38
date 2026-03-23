package it.polimi.ingsw.am38.board.playerHand;

import it.polimi.ingsw.am38.card.characters.*;
import it.polimi.ingsw.am38.utilities.Name;
import java.util.HashMap;
import java.util.Map;

public class ScoringTable{

    private ModifierTable modifiers;
    private FoodPoint foodPoints;
    private PrestigePoint prestigePoints;
    private Map<CharacterType, Integer> numOfCharacters;
    private Map<String, Integer> numOfInventions;

    /*
    private FoodPoint foodDiscountPoints;
    private Integer shamanStars;
    private Boolean drawAdditionalCardModifier;
    private PrestigePoint bonusEndGamePrestigePoint;
    */

    public ScoringTable(){
        this.modifiers = new ModifierTable();
        this.foodPoints = new FoodPoint(0);
        this.prestigePoints = new PrestigePoint(0);
        this.foodDiscountPoints = new FoodPoint(0);
        this.shamanStars = 0;
        this.numOfInventions = new HashMap<>();
        this.numOfCharacters = new HashMap<>();

        drawAdditionalCardModifier = false;
        for(CharacterType type: CharacterType.values()){
            numOfCharacters.put(type, 0);
        }

        for (String name : Name.getInventionNames()){
            numOfInventions.put(name,0);
        }
    }
    public void addPrestigePoints(PrestigePoint pp){
        prestigePoints.add(pp);
    }

    public void addFoodPoints(FoodPoint fp){
        foodPoints.add(fp);
    }

    public FoodPoint getFoodPoint(){
        return foodPoints;
    }

    public PrestigePoint getPrestigePoint(){
        return prestigePoints;
    }

    public Integer getShamanStars(){
        return shamanStars;
    }

    public Integer getNumOfCharacters(){
        int sumOfCharacters = 0;
        for (Integer i: numOfCharacters.values()){
            sumOfCharacters += i;
        }
        return sumOfCharacters;
    }

    public Integer getNumOfInvention(){
        int sumOfInventions = 0;
        for (Integer i: numOfInventions.values()){
            sumOfInventions += i;
        }
        return sumOfInventions;
    }

    public Integer getNumOfCharacters(CharacterType characterType){
        return numOfCharacters.getOrDefault(characterType, 0);
    }

    public Integer getNumOfInvention(String invention){
        return numOfInventions.getOrDefault(invention, 0);
    }

    public FoodPoint getFoodDiscountPoints(){
        return foodDiscountPoints;
    }

    public void incrementCharacters(CharacterType characterType){
        numOfCharacters.put(characterType, numOfCharacters.getOrDefault(characterType,0)+1);
    }
    public void addShamanStars(Integer ss){
        shamanStars += ss;
    }
    public void incrementInventions(String invention) {
        numOfInventions.put(invention, numOfInventions.getOrDefault(invention, 0) + 1);
    }
    public void addFoodDiscountPoints(FoodPoint fp){
        foodDiscountPoints.add(fp);
    }
}