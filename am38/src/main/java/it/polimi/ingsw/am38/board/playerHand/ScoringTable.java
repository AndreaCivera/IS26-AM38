package it.polimi.ingsw.am38.board.playerHand;

import it.polimi.ingsw.am38.card.characters.*;
import it.polimi.ingsw.am38.utilities.Invention;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

public class ScoringTable{

    private ModifierTable modifiers;
    private FoodPoint foodPoints;
    private PrestigePoint prestigePoints;
    private Map<CharacterType, Integer> numOfCharacters;
    private Map<Invention, Integer> numOfInventions;
    private Integer shamanStars;
    private FoodPoint buildingDiscountPoints;

    public ScoringTable(){
        this.modifiers = new ModifierTable();
        this.foodPoints = new FoodPoint(0);
        this.prestigePoints = new PrestigePoint(0);
        this.numOfInventions = new EnumMap<>(Invention.class);
        this.numOfCharacters = new HashMap<>();
        this.shamanStars = 0;
        buildingDiscountPoints = new FoodPoint(0);

        for(CharacterType type: CharacterType.values()){
            numOfCharacters.put(type, 0);
        }
    }

    public <T> void put(ModifierKey<T> key, T value) {
        modifiers.put(key, value);
    }

    public <T> T get(ModifierKey<T> key) {
        return modifiers.get(key);
    }

    public ModifierTable getModifiers() {
        return modifiers;
    }

    public PrestigePoint getPrestigePoints() {
        return prestigePoints;
    }

    public FoodPoint getFoodPoints() {
        return foodPoints;
    }

    public void addPrestigePoints(PrestigePoint point){
        this.prestigePoints.add(point);
    }

    public void addFoodPoints(FoodPoint food){
        this.foodPoints.add(food);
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

    public void incrementCharacters(CharacterType type) {
        numOfCharacters.computeIfAbsent(type, t -> 0);
        numOfCharacters.put(type, numOfCharacters.get(type) + 1);
    }

    public void incrementInventions(Invention invention) {
        numOfInventions.computeIfAbsent(invention, i -> 0);
        numOfInventions.put(invention, numOfInventions.get(invention) + 1);
    }

    public void addShamanStars(Integer shamanStars){
        this.shamanStars += shamanStars;
    }

    public Integer getNumofInventions(Invention invention){

        return numOfInventions.getOrDefault( invention, 0);
    }

    public Integer getShamanStars() { return shamanStars; }

    public FoodPoint getBuildingDiscountPoints() { return buildingDiscountPoints; }

    public void addFoodDiscountPoints(FoodPoint point){ buildingDiscountPoints.add(point); }

    public Map<CharacterType, Integer> getNumOfCharactersMap() {
        return numOfCharacters;
    }

    public Map<Invention, Integer> getNumOfInventionsMap() {
        return numOfInventions;
    }
}