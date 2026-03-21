package it.polimi.ingsw.am38.card.events;

import it.polimi.ingsw.am38.board.*;

import java.util.List;

public class ShamanicRitual extends Event{
    private final PrestigePoint prestigePointBonus;
    private final PrestigePoint prestigePointMalus;

    public ShamanicRitual(Integer era, Integer prestigePointBonus, Integer prestigePointMalus ) {
        super(era);
        this.prestigePointBonus = new PrestigePoint(prestigePointBonus);
        this.prestigePointMalus = new PrestigePoint(prestigePointMalus);
    }
    @Override
    public String showType(){
        return "ShamanicRitual";
    };

    @Override
    public void apply(List<PlayerHand> players){
        int maxShamanStars = Integer.MIN_VALUE;
        int minShamanStars = Integer.MAX_VALUE;

        //Ciclo per trovare massimo e minimo numero di stelle
        for(PlayerHand player : players){
            int shamanStars = player.getScoringTable().getShamanStars();
            if(shamanStars > maxShamanStars){
                maxShamanStars = shamanStars;
            }
            if(shamanStars < minShamanStars){
                minShamanStars = shamanStars;
            }
        }
        //Prima assegno tutti i bonus
        for(PlayerHand player : players){
            int numShamans = player.getScoringTable().getShamanStars();
            if(numShamans == maxShamanStars){
                player.getScoringTable().addPrestigePoints(new PrestigePoint(prestigePointBonus.getValue()));
            }
        }

        //Poi assegno tutti i malus
        for(PlayerHand player : players){
            int numShamans = player.getScoringTable().getShamanStars();
            if(numShamans == minShamanStars){
                player.getScoringTable().addPrestigePoints(new PrestigePoint(-prestigePointMalus.getValue()));
            }
        }
    }
}
