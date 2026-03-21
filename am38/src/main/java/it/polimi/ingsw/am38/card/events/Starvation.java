package it.polimi.ingsw.am38.card.events;

import it.polimi.ingsw.am38.board.FoodPoint;
import it.polimi.ingsw.am38.board.PlayerHand;
import it.polimi.ingsw.am38.board.PrestigePoint;
import it.polimi.ingsw.am38.card.charactercard.CharacterType;

import java.util.List;

public class Starvation extends Event{
    private final PrestigePoint prestigePointMalus;

    public Starvation(Integer era, Integer prestigePointMalus) {
        super(era);
        this.prestigePointMalus = new PrestigePoint(prestigePointMalus);
    }
    @Override
    public String showType(){
        return "Starvation";
    }
    @Override
    public void apply(List<PlayerHand> players) {
        for(PlayerHand player : players){
            int totalCharacters= player.getScoringTable().getNumOfCharacters();
            int pickers = player.getScoringTable().getNumOfCharacters(CharacterType.PICKER);
            int discount = pickers * 3;

            int requiredFood = Math.max(0, totalCharacters-discount);
            int availableFood = player.getScoringTable().getFoodPoint().getValue();

            if(availableFood >= requiredFood){
                player.getScoringTable().addFoodPoints(new FoodPoint(-requiredFood));
            }
            else{
                int missingFood = requiredFood - availableFood;
                player.getScoringTable().addFoodPoints(new FoodPoint(-availableFood));
                player.getScoringTable().addPrestigePoints(new PrestigePoint(-missingFood * prestigePointMalus.getValue()));
            }
        }
    }
}
