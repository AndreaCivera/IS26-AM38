package it.polimi.ingsw.am38.card.events;

import it.polimi.ingsw.am38.board.*;
import it.polimi.ingsw.am38.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.board.playerHand.PrestigePoint;

import java.util.List;
import java.util.Map;

public class ShamanicRitual extends Event{
    private final PrestigePoint prestigePointBonus;
    private final PrestigePoint prestigePointMalus;

    private final EventType type = EventType.SHAMANICRITUAL;

    public ShamanicRitual(Integer era, Integer prestigePointBonus, Integer prestigePointMalus ) {
        super(era);
        this.prestigePointBonus = new PrestigePoint(prestigePointBonus);
        this.prestigePointMalus = new PrestigePoint(prestigePointMalus);
    }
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
                player.getScoringTable().addPrestigePoints(prestigePointBonus);
            }
        }

        //Poi assegno tutti i malus
        for(PlayerHand player : players){
            int numShamans = player.getScoringTable().getShamanStars();
            if(numShamans == minShamanStars){
                player.getScoringTable().addPrestigePoints(prestigePointMalus);
            }
        }
    }

    @Override
    protected Map<String, Object> buildAttributesMap() {
        Map<String, Object> attributes = super.buildAttributesMap();

        attributes.put("Event", "ShamanicRitual");

        attributes.put("prestigePointBonus", prestigePointBonus.getValue());
        attributes.put("prestigePointMalus", prestigePointMalus.getValue());

        return attributes;
    }

    public EventType getType() {
        return type;
    }
}
