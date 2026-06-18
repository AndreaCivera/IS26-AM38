package it.polimi.ingsw.am38.model.card.events;

import it.polimi.ingsw.am38.model.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.model.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.model.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.buildings.onevent.BuildingOnEventEffect;
import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import it.polimi.ingsw.am38.model.observers.event.IBuildingEventParserVisitor;
import it.polimi.ingsw.am38.model.card.CardId;

import java.util.List;

/**
 * Represents the Hunting event card.
 * <p>
 * When triggered, this event distributes food and prestige points to all players
 * based on their number of Hunter characters. It may also trigger building effects.
 * </p>
 */
public class Hunting extends Event{

    /**
     * The prestige points awarded for each Hunter.
     */
    private final PrestigePoint prestigePointBonus;

    /**
     * The food points awarded for each Hunter.
     */
    private final FoodPoint foodPointBonus;

    /**
     * The type of this event.
     */
    private final EventType type = EventType.HUNTING;

    /**
     * Creates a new Hunting event card.
     *
     * @param era the era in which the event belongs
     * @param prestigePointBonus prestige points per hunter
     * @param foodPointBonus food points per hunter
     * @param cardId the identifier of the card
     */
    public Hunting(Integer era, Integer prestigePointBonus, Integer foodPointBonus, CardId cardId) {
        super(era, cardId);
        this.prestigePointBonus = new PrestigePoint(prestigePointBonus);
        this.foodPointBonus = new FoodPoint(foodPointBonus);
    }

    /**
     * Applies the Hunting effect to all players and affected buildings.
     *
     * @param players the list of players who receive food and prestige based on their hunters
     * @param buildings the list of buildings that may be affected
     */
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

    /**
     * Selects the buildings that listen to this Hunting event.
     *
     * @param visitor the visitor used to select matching event buildings
     * @return the list of buildings that react to this event
     */
    @Override
    public List<BuildingOnEventEffect> chooseBuildingOnEventObserver(IBuildingEventParserVisitor visitor) {
        return visitor.selectBuildingOnEvent(this);
    }
}