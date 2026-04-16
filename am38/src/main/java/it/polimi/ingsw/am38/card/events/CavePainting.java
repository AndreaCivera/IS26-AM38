package it.polimi.ingsw.am38.card.events;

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

public class CavePainting extends Event{
    private final PrestigePoint prestigePointBonus;
    private final PrestigePoint prestigePointMalus;
    private final Integer maxArtistsForMalus;
    private final Integer minArtistsForBonus;

    private final EventType type = EventType.CAVEPAINTING;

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
                player.getScoringTable().addPrestigePoints(new PrestigePoint(-prestigePointMalus.getValue()));
            }
            else if (numArtists>=minArtistsForBonus){
                int totalBonus = numArtists * prestigePointBonus.getValue();
                player.getScoringTable().addPrestigePoints(new  PrestigePoint(totalBonus));
            }
        }

        if(buildings == null && !buildings.isEmpty()){
            for(Building building : buildings){
                building.applyEffect();
            }
        }
    }


    @Override
    protected Map<String, Object> buildAttributesMap() {
        Map<String, Object> attributes = super.buildAttributesMap();

        attributes.put("EventType", EventType.CAVEPAINTING);

        attributes.put("prestigePointBonus", prestigePointBonus.getValue());
        attributes.put("prestigePointMalus", prestigePointMalus.getValue());
        attributes.put("maxArtistsForMalus", maxArtistsForMalus);
        attributes.put("minArtistsForBonus", minArtistsForBonus);

        return attributes;
    }

    @Override
    public List<BuildingOnEventEffect> chooseBuildingOnEventObserver(IBuildingEventParserVisitor visitor) {
        return visitor.selectBuildingOnEvent(this);
    }


}
