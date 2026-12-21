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
 * Represents the Starvation event card.
 * <p>
 * This event forces all players to pay food based on their total characters,
 * with a discount based on the number of Picker characters they have.
 * If a player lacks sufficient food, the deficit is converted to prestige penalties.
 * </p>
 */
public class Starvation extends Event{

    /**
     * The prestige penalty applied for each missing food point.
     */
    private final PrestigePoint prestigePointMalus;

    /**
     * The type of this event.
     */
    private final EventType type = EventType.STARVATION;

    /**
     * Creates a new Starvation event card.
     *
     * @param era the era in which the event belongs
     * @param prestigePointMalus prestige penalty per missing food point
     * @param cardId the identifier of the card
     */
    public Starvation(Integer era, Integer prestigePointMalus, CardId cardId) {
        super(era, cardId);
        this.prestigePointMalus = new PrestigePoint(prestigePointMalus);
    }

    /**
     * Applies the Starvation effect to all players and affected buildings.
     * <p>
     * Building effects are applied first. Then each player must pay food equal
     * to their total characters minus a discount from Picker characters, equal
     * to 3 food points per Picker. If a player lacks food, the deficit is
     * converted to prestige penalties.
     * </p>
     *
     * @param players the list of players affected by starvation
     * @param buildings the list of buildings that may be affected
     */
    @Override
    public void apply(List<PlayerHand> players, List<BuildingOnEventEffect> buildings) {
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
                player.getScoringTable().addPrestigePoints(new PrestigePoint(missingFood * prestigePointMalus.getValue()));
            }
        }
    }

    /**
     * Selects the buildings that listen to this Starvation event.
     *
     * @param visitor the visitor used to select matching event buildings
     * @return the list of buildings that react to this event
     */
    @Override
    public List<BuildingOnEventEffect> chooseBuildingOnEventObserver(IBuildingEventParserVisitor visitor) {
        return visitor.selectBuildingOnEvent(this);
    }
}