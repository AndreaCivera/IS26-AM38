package it.polimi.ingsw.am38.model.card.events;

import it.polimi.ingsw.am38.model.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.model.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.buildings.onevent.BuildingOnEventEffect;
import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import it.polimi.ingsw.am38.model.observers.event.IBuildingEventParserVisitor;
import it.polimi.ingsw.am38.model.card.CardId;

import java.util.List;

/**
 * Represents the Cave Painting event card.
 * <p>
 * This event penalizes players with few Artist characters with a prestige penalty,
 * while awarding a prestige bonus multiplied by the number of artists for those
 * with many artists. It may also trigger building effects.
 */
public class CavePainting extends Event{
    private final PrestigePoint prestigePointBonus;
    private final PrestigePoint prestigePointMalus;
    private final Integer maxArtistsForMalus;
    private final Integer minArtistsForBonus;

    private final EventType type = EventType.CAVEPAINTING;

    /**
     * Creates a new Cave Painting event card.
     *
     * @param era the era in which the event belongs
     * @param prestigePointBonus prestige points per artist for players meeting the bonus threshold
     * @param prestigePointMalus prestige penalty for players not meeting the bonus threshold
     * @param maxArtistsForMalus maximum artists to receive the malus effect
     * @param minArtistsForBonus minimum artists needed to receive the bonus effect
     * @param cardId the identifier of the card
     */
    public CavePainting(
            Integer era,
            Integer prestigePointBonus, Integer prestigePointMalus,
            Integer maxArtistsForMalus, Integer minArtistsForBonus,
            CardId cardId) {
        super(era, cardId);
        this.prestigePointBonus = new PrestigePoint(prestigePointBonus);
        this.prestigePointMalus = new PrestigePoint(prestigePointMalus);
        this.maxArtistsForMalus = maxArtistsForMalus;
        this.minArtistsForBonus = minArtistsForBonus;
    }

    @Override
    public void apply(List<PlayerHand> players, List<BuildingOnEventEffect> buildings) {
        for(PlayerHand player : players){
            Integer numArtists = player.getScoringTable().getNumOfCharacters(CharacterType.ARTIST);
            if(numArtists <= maxArtistsForMalus){
                player.getScoringTable().addPrestigePoints(new PrestigePoint(prestigePointMalus.getValue()));
            }
            else if (numArtists>=minArtistsForBonus){
                int totalBonus = numArtists * prestigePointBonus.getValue();
                player.getScoringTable().addPrestigePoints(new  PrestigePoint(totalBonus));
            }
        }

        if(buildings != null && !buildings.isEmpty()){
            for(Building building : buildings){
                building.applyEffect();
            }
        }
    }

    @Override
    public List<BuildingOnEventEffect> chooseBuildingOnEventObserver(IBuildingEventParserVisitor visitor) {
        return visitor.selectBuildingOnEvent(this);
    }


}
