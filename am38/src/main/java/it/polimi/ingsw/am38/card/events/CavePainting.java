package it.polimi.ingsw.am38.card.events;

import it.polimi.ingsw.am38.board.*;
import it.polimi.ingsw.am38.card.charactercard.CharacterType;

import java.util.List;

public class CavePainting extends Event{
    private final PrestigePoint prestigePointBonus;
    private final PrestigePoint prestigePointMalus;
    private final Integer maxArtistsForMalus;
    private final Integer minArtistsForBonus;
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
    public String showType(){
        return "CavePainting";
    }
    @Override
    public void apply(List<PlayerHand> players) {
        for(PlayerHand player : players){
            Integer numArtists = player.getScoringTable().getNumOfCharacters(CharacterType.ARTIST);
            if(numArtists <= maxArtistsForMalus){
                player.getScoringTable().addPrestigePoints(new PrestigePoint(-prestigePointMalus.getValue()));
            }
            else if (numArtists>=minArtistsForBonus){
                int totalBonus = numArtists * prestigePointBonus.getValue();
                player.getScoringTable().addPrestigePoints(new  PrestigePoint(totalBonus));
            }
        };
    }
}
