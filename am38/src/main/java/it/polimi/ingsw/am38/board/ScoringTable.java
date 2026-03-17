public ScoringTable{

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
        return numOfCharacters;
    }

    public Integer getNumOfInvention(){
        return numOfInventions;
    }

    public Integer getNumOfCharacters(String characterType){
        return numOfCharacters;
    }

    public Integer getNumOfInvention(String invention){
        return numOfInventions;
    }

    public FoodPoint getFoodDiscountPoints(){
        return foodDiscountPoints;
    }

    public void incrementCharacters(String charaterType){
        numOfCharacters++;
    }

    public void addShamanStars(Integer ss){
        shamanStars += ss;
    }

    public void incrementInventions(String invention){
        // ?
    }

}