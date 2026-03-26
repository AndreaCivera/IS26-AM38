package it.polimi.ingsw.am38.board.playerHand;

import java.util.*;
import java.util.stream.Collectors;

public class ScoringResults {
    private List<PlayerHand> players;

    public ScoringResults(List<PlayerHand> players) {
        this.players = players;
    }

    public Map<Totem,Integer> getResults(){
        Map<Totem,Integer> scoringMap = new HashMap<Totem, Integer>();
        for(PlayerHand player : players){
            scoringMap.put(player.getTotem(), player.getScoringTable().getPrestigePoints().getValue());
        }

        return scoringMap;
    }

    public List<Totem> getOrder(){
        return players.stream().
                sorted(Comparator.comparingInt(player -> player.getScoringTable().getPrestigePoints().getValue())).
                map(PlayerHand::getTotem).
                collect(Collectors.toList());
    }

}
