package it.polimi.ingsw.am38.model.card.events;

import it.polimi.ingsw.am38.model.board.playerHand.ModifierKey;
import it.polimi.ingsw.am38.model.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.model.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.buildings.onevent.BuildingOnEventEffect;
import it.polimi.ingsw.am38.model.observers.event.IBuildingEventParserVisitor;
import it.polimi.ingsw.am38.model.card.CardId;

import java.util.List;
import java.util.Map;

public class ShamanicRitual extends Event{
    private final PrestigePoint prestigePointBonus;
    private final PrestigePoint prestigePointMalus;

    private final EventType type = EventType.SHAMANICRITUAL;

    public ShamanicRitual(Integer era, Integer prestigePointBonus, Integer prestigePointMalus, CardId cardId) {
        super(era, cardId);
        this.prestigePointBonus = new PrestigePoint(prestigePointBonus);
        this.prestigePointMalus = new PrestigePoint(prestigePointMalus);
    }
    @Override
    public void apply(List<PlayerHand> players, List<BuildingOnEventEffect> buildings){

        //prima applico gli effetti delle building ON EVENT

        if(buildings != null && !buildings.isEmpty()){
            for(Building building : buildings){
                building.applyEffect();
            }
        }

        int maxShamanStars = Integer.MIN_VALUE;
        int minShamanStars = Integer.MAX_VALUE;

        //Ciclo per trovare massimo e minimo numero di stelle
        for(PlayerHand player : players){
            int shamanStars = player.getModifierTable().get(ModifierKey.SHAMANSTARS);
            if(shamanStars > maxShamanStars){
                maxShamanStars = shamanStars;
            }
            if(shamanStars < minShamanStars){
                minShamanStars = shamanStars;
            }
        }
        //Prima assegno tutti i bonus
        for(PlayerHand player : players){
            int numShamansStars = player.getModifierTable().get(ModifierKey.SHAMANSTARS);
            if(numShamansStars == maxShamanStars){
                int multiplier = player.getModifierTable().get(ModifierKey.SHAMANICRITUALMULTIPLIER);
                int totalBonus = prestigePointBonus.getValue() * multiplier;
                player.getScoringTable().addPrestigePoints(new PrestigePoint(totalBonus));
            }
        }

        //Poi assegno tutti i malus
        for(PlayerHand player : players){
            int numShamansStars = player.getModifierTable().get(ModifierKey.SHAMANSTARS);
            if(numShamansStars == minShamanStars){
                boolean immunity = player.getModifierTable().get(ModifierKey.SHAMANIMMUNITY);
                if(!immunity){
                    player.getScoringTable().addPrestigePoints(prestigePointMalus);
                }
            }
        }
    }

    @Override
    protected Map<String, Object> buildAttributesMap() {
        Map<String, Object> attributes = super.buildAttributesMap();

        attributes.put("EventType", EventType.SHAMANICRITUAL);

        attributes.put("prestigePointBonus", prestigePointBonus.getValue());
        attributes.put("prestigePointMalus", prestigePointMalus.getValue());

        return attributes;
    }

    @Override
    public List<BuildingOnEventEffect> chooseBuildingOnEventObserver(IBuildingEventParserVisitor visitor) {
        return visitor.selectBuildingOnEvent(this);
    }
}
