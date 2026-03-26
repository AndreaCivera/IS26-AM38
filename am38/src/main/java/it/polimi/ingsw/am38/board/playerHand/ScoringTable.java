package it.polimi.ingsw.am38.board.playerHand;

import it.polimi.ingsw.am38.card.characters.*;
import it.polimi.ingsw.am38.card.characters.Character;
import it.polimi.ingsw.am38.utilities.Name;
import java.util.HashMap;
import java.util.Map;

public class ScoringTable{

    private ModifierTable modifiers;
    private FoodPoint foodPoints;
    private PrestigePoint prestigePoints;
    private Map<CharacterType, Integer> numOfCharacters;
    private Map<String, Integer> numOfInventions;

    public ScoringTable(){
        this.modifiers = new ModifierTable();
        this.foodPoints = new FoodPoint(0);
        this.prestigePoints = new PrestigePoint(0);
        this.numOfInventions = new HashMap<>();
        this.numOfCharacters = new HashMap<>();

        for(CharacterType type: CharacterType.values()){
            numOfCharacters.put(type, 0);
        }

        for (String name : Name.getInventionNames()){
            numOfInventions.put(name,0);
        }
    }

    public <T> void put(ModifierKey<T> key, T value) {
        modifiers.put(key, value);
    }

    public <T> T get(ModifierKey<T> key) {
        return modifiers.get(key);
    }

    public PrestigePoint getPrestigePoints() {
        return prestigePoints;
    }

    public FoodPoint getFoodPoints() {
        return foodPoints;
    }

    public void addFoodPoints(FoodPoint food){
        this.foodPoints.add(food);
    }

    public void addPrestigePoints(PrestigePoint point){
        this.prestigePoints.add(point);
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

    public ModifierTable getModifiers() {
        return modifiers;
    }

    public void incrementCharacters(CharacterType type) {
        numOfCharacters.put(type, numOfCharacters.get(type) + 1);
    }

    public void incrementInventions(String inventionSymbol) {
        numOfInventions.put(inventionSymbol, numOfInventions.get(inventionSymbol) + 1);
    }

    public Integer getNumofInventions(String invention){
        return numOfInventions.get(invention);
    }
}