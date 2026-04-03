package it.polimi.ingsw.am38.card.events;

import it.polimi.ingsw.am38.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.buildings.onevent.BuildingOnCavePainting;
import it.polimi.ingsw.am38.card.characters.CharacterType;
import it.polimi.ingsw.am38.observers.event.EventObserver;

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
            Integer maxArtistsForMalus, Integer minArtistsForBonus) {
        super(era);
        this.prestigePointBonus = new PrestigePoint(prestigePointBonus);
        this.prestigePointMalus = new PrestigePoint(prestigePointMalus);
        this.maxArtistsForMalus = maxArtistsForMalus;
        this.minArtistsForBonus = minArtistsForBonus;
    }

    @Override
    public void apply(List<PlayerHand> players, List<Building> buildings) {
        for(PlayerHand player : players){
            Integer numArtists = player.getScoringTable().getNumOfCharacters(CharacterType.ARTIST);
            if(numArtists <= maxArtistsForMalus){
                player.getScoringTable().addPrestigePoints(prestigePointMalus);
            }
            else if (numArtists>=minArtistsForBonus){
                int totalBonus = numArtists * prestigePointBonus.getValue();
                player.getScoringTable().addPrestigePoints(new  PrestigePoint(totalBonus));
            }
        }
        for(Building building : buildings){
            building.applyEffect();
        }
    }

    @Override
    public void applyWithObserver(EventObserver observer){
        apply(observer.getListeners(), observer.getBuildings(EventType.CAVEPAINTING));
    }

    @Override
    protected Map<String, Object> buildAttributesMap() {
        Map<String, Object> attributes = super.buildAttributesMap();

        attributes.put("Event", "CavePainting");

        attributes.put("prestigePointBonus", prestigePointBonus.getValue());
        attributes.put("prestigePointMalus", prestigePointMalus.getValue());
        attributes.put("maxArtistsForMalus", maxArtistsForMalus);
        attributes.put("minArtistsForBonus", minArtistsForBonus);

        return attributes;
    }
}
