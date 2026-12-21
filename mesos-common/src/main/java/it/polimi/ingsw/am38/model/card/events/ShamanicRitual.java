package it.polimi.ingsw.am38.model.card.events;

import it.polimi.ingsw.am38.model.board.playerHand.ModifierKey;
import it.polimi.ingsw.am38.model.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.model.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.buildings.onevent.BuildingOnEventEffect;
import it.polimi.ingsw.am38.model.observers.event.IBuildingEventParserVisitor;
import it.polimi.ingsw.am38.model.card.CardId;

import java.util.List;

/**
 * Represents the Shamanic Ritual event card.
 * <p>
 * This event rewards players with the most religion stars, multiplied by their
 * modifier, and penalizes those with the fewest stars unless they have Shaman
 * immunity. Building effects are applied first.
 * </p>
 */
public class ShamanicRitual extends Event{

    /**
     * The prestige points awarded to players with the most Shaman stars.
     */
    private final PrestigePoint prestigePointBonus;

    /**
     * The prestige points applied as a penalty to players with the fewest Shaman stars.
     */
    private final PrestigePoint prestigePointMalus;

    /**
     * The type of this event.
     */
    private final EventType type = EventType.SHAMANICRITUAL;

    /**
     * Creates a new Shamanic Ritual event card.
     *
     * @param era the era in which the event belongs
     * @param prestigePointBonus prestige points multiplied by the player's ritual multiplier for the winner
     * @param prestigePointMalus prestige penalty for the player with fewest stars if not immune
     * @param cardId the identifier of the card
     */
    public ShamanicRitual(Integer era, Integer prestigePointBonus, Integer prestigePointMalus, CardId cardId) {
        super(era, cardId);
        this.prestigePointBonus = new PrestigePoint(prestigePointBonus);
        this.prestigePointMalus = new PrestigePoint(prestigePointMalus);
    }

    /**
     * Applies the Shamanic Ritual effect to all players.
     * <p>
     * First, building effects are applied. Then, players with the most Shaman
     * stars receive a prestige bonus, and players with the fewest Shaman stars
     * receive a prestige penalty unless they have Shaman immunity.
     * </p>
     *
     * @param players the list of players affected
     * @param buildings the list of buildings to apply effects from
     */
    @Override
    public void apply(List<PlayerHand> players, List<BuildingOnEventEffect> buildings){


        if(buildings != null && !buildings.isEmpty()){
            for(Building building : buildings){
                building.applyEffect();
            }
        }

        int maxShamanStars = Integer.MIN_VALUE;
        int minShamanStars = Integer.MAX_VALUE;

        for(PlayerHand player : players){
            int shamanStars = player.getModifierTable().get(ModifierKey.SHAMANSTARS);
            if(shamanStars > maxShamanStars){
                maxShamanStars = shamanStars;
            }
            if(shamanStars < minShamanStars){
                minShamanStars = shamanStars;
            }
        }

        for(PlayerHand player : players){
            int numShamansStars = player.getModifierTable().get(ModifierKey.SHAMANSTARS);
            if(numShamansStars == maxShamanStars){
                int multiplier = player.getModifierTable().get(ModifierKey.SHAMANICRITUALMULTIPLIER);
                int totalBonus = prestigePointBonus.getValue() * multiplier;
                player.getScoringTable().addPrestigePoints(new PrestigePoint(totalBonus));
            }
        }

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

    /**
     * Selects the buildings that listen to this Shamanic Ritual event.
     *
     * @param visitor the visitor used to select matching event buildings
     * @return the list of buildings that react to this event
     */
    @Override
    public List<BuildingOnEventEffect> chooseBuildingOnEventObserver(IBuildingEventParserVisitor visitor) {
        return visitor.selectBuildingOnEvent(this);
    }
}