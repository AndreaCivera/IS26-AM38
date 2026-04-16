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

public class Hunting extends Event{
    private PrestigePoint prestigePointBonus;
    private FoodPoint foodPointBonus;
    private final EventType type = EventType.HUNTING;

    public Hunting(Integer era, Integer prestigePointBonus, Integer foodPointBonus, CardId cardId) {
        super(era, cardId);
        this.prestigePointBonus = new PrestigePoint(prestigePointBonus);
        this.foodPointBonus = new FoodPoint(foodPointBonus);
    }
    @Override
    public void apply(List<PlayerHand> players, List<BuildingOnEventEffect> buildings) {
        for (PlayerHand player : players) {
            Integer numHunters = player.getScoringTable().getNumOfCharacters(CharacterType.HUNTER);
            int totalFood = numHunters * foodPointBonus.getValue();
            int totalPrestige = numHunters * prestigePointBonus.getValue();
            player.getScoringTable().addPrestigePoints(new PrestigePoint(totalPrestige));
            player.getScoringTable().addFoodPoints(new FoodPoint(totalFood));
        }

        if(buildings != null && !buildings.isEmpty()){
            for (Building building : buildings) {
                building.applyEffect();
            }
        }
    }

    @Override
    protected Map<String, Object> buildAttributesMap() {
        Map<String, Object> attributes = super.buildAttributesMap();

        attributes.put("EventType", EventType.HUNTING);

        attributes.put("prestigePointBonus", prestigePointBonus.getValue());
        attributes.put("foodPointBonus", foodPointBonus.getValue());

        return attributes;
    }

    @Override
    public List<BuildingOnEventEffect> chooseBuildingOnEventObserver(IBuildingEventParserVisitor visitor) {
        return visitor.selectBuildingOnEvent(this);
    }


}
