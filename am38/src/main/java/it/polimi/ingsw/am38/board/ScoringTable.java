package it.polimi.ingsw.am38.board;
import java.util.Map;

public class ScoringTable{

    private FoodPoint foodPoints;
    private PrestigePoint prestigePoints;
    private Map<String, Integer> numOfCharacters;
    private Integer shamanStars;
    private Map<String, Integer> numOfInventions;
    private FoodPoint foodDiscountPoints;

    private void setPrestigePoints(PrestigePoint pp){
        prestigePoints = pp;
    }

    private void setFoodPoints(FoodPoint fp){
        foodPoints = fp;
    }

    public FoodPoint getFoodPoint(){
        return foodPoints;
    }

    public PrestigePoint getPrestigePoint(){
        return prestigePoints;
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
        return numOfCharacters.get(characterType);
    }

    public Integer getNumOfInvention(String invention){
        return numOfInventions.get(invention);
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

    public void incrementInventions(String invention){
        numOfInventions.put(invention, numOfInventions.get(invention)+1);
    }

}