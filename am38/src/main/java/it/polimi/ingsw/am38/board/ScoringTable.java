package it.polimi.ingsw.am38.board;
import it.polimi.ingsw.am38.card.charactercard.*;
import it.polimi.ingsw.am38.utilities.Name;
import java.util.HashMap;
import java.util.Map;

public class ScoringTable{

    private FoodPoint foodPoints;
    private PrestigePoint prestigePoints;
    private Map<String, Integer> numOfCharacters;
    private Integer shamanStars;
    private Map<String, Integer> numOfInventions;
    private FoodPoint foodDiscountPoints;

    public ScoringTable(){
        this.foodPoints = new FoodPoint(0);
        this.prestigePoints = new PrestigePoint(0);
        this.foodDiscountPoints = new FoodPoint(0);
        this.numOfCharacters = new HashMap<>();
        for (String name : Name.getCharacterNames()){
            numOfCharacters.put(name,0);
        }
        this.numOfInventions = new HashMap<>();
        for (String name : Name.getInventionNames()){
            numOfInventions.put(name,0);
        }
        this.shamanStars = 0;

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

    public Integer getNumOfCharacters(String characterType){
        return numOfCharacters.getOrDefault(characterType, 0);
    }

    public Integer getNumOfInvention(String invention){
        //return numOfInventions.get(invention);
        return numOfInventions.getOrDefault(invention, 0);
    }

    public FoodPoint getFoodDiscountPoints(){
        return foodDiscountPoints;
    }

    public void incrementCharacters(String charaterType){
        numOfCharacters.put(charaterType, numOfCharacters.get(charaterType)+1);
    }

    public void addShamanStars(Integer ss){
        shamanStars += ss;
    }

    /*public void incrementInventions(String invention){
        numOfInventions.put(invention, numOfInventions.get(invention)+1);
    }*/
    public void incrementInventions(String invention) {
        numOfInventions.put(invention, numOfInventions.getOrDefault(invention, 0) + 1);
    }
    public void addFoodDiscountPoints(FoodPoint fp){
        foodDiscountPoints.add(fp);
    }
}