package it.polimi.ingsw.am38.card.events;

import it.polimi.ingsw.am38.board.*;

import java.util.List;

public class Hunting extends Event{
    private PrestigePoint prestigePointBonus;
    private FoodPoint foodPointBonus;

    public Hunting(Integer era, Integer prestigePointBonus, Integer foodPointBonus) {
        super(era);
        this.prestigePointBonus = new PrestigePoint(prestigePointBonus);
        this.foodPointBonus = new FoodPoint(foodPointBonus);
    }
    @Override
    public String showType(){
        return "Hunting";
    }
    @Override
    public void apply(List<PlayerHand> players) {
        for(PlayerHand player : players){
            Integer numHunters = player.getScoringTable().getNumOfCharacters("Hunter");
            int totalFood = numHunters * foodPointBonus.getValue();
            int totalPrestige =  numHunters * prestigePointBonus.getValue();
            player.getScoringTable().addPrestigePoints(new PrestigePoint(totalPrestige));
            player.getScoringTable().addFoodPoints(new FoodPoint(totalFood));
        }
    }
}
