package it.polimi.ingsw.am38.card.events;

import it.polimi.ingsw.am38.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.buildings.onevent.BuildingOnEventEffect;
import it.polimi.ingsw.am38.card.characters.CharacterType;
import it.polimi.ingsw.am38.observers.event.IBuildingEventParserVisitor;
import it.polimi.ingsw.am38.observers.event.IBuildingOnEventVisitor;
import it.polimi.ingsw.am38.utilities.CardId;

import java.util.List;
import java.util.Map;

public class Starvation extends Event{
    private final PrestigePoint prestigePointMalus;

    private final EventType type = EventType.STARVATION;

    public Starvation(Integer era, Integer prestigePointMalus, CardId cardId) {
        super(era, cardId);
        this.prestigePointMalus = new PrestigePoint(prestigePointMalus);
    }
    @Override
    public void apply(List<PlayerHand> players, List<BuildingOnEventEffect> buildings) {
        // prima applico le building ON EVENT
        if(buildings != null && !buildings.isEmpty()){
            for (Building building : buildings) {
                building.applyEffect();
            }
        }

        for(PlayerHand player : players){
            int totalCharacters= player.getScoringTable().getTotalCharacters();
            int pickers = player.getScoringTable().getNumOfCharacters(CharacterType.PICKER);
            int discount = pickers * 3;

            int requiredFood = Math.max(0, totalCharacters-discount);
            int availableFood = player.getScoringTable().getFoodPoints().getValue();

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

    @Override
    protected Map<String, Object> buildAttributesMap() {
        Map<String, Object> attributes = super.buildAttributesMap();

        attributes.put("EventType", EventType.STARVATION);

        attributes.put("prestigePointMalus", prestigePointMalus.getValue());

        return attributes;
    }

    @Override
    public List<BuildingOnEventEffect> chooseBuildingOnEventObserver(IBuildingEventParserVisitor visitor) {
        return visitor.selectBuildingOnEvent(this);
    }
}
