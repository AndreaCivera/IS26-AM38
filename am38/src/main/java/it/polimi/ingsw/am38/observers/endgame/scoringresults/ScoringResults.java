package it.polimi.ingsw.am38.observers.endgame.scoringresults;

import it.polimi.ingsw.am38.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.board.playerHand.Totem;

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

    private List<Totem> getOrder(){
        return players.stream().
                sorted(Comparator.comparingInt(player -> player.getScoringTable().getPrestigePoints().getValue())).
                map(PlayerHand::getTotem).
                collect(Collectors.toList());
    }

    private List<Totem> getWinners(){
        List<Totem> winners = new ArrayList<Totem>();

        Comparator<PlayerHand> cmp = Comparator
                .comparingInt((PlayerHand p) -> p.getScoringTable().getPrestigePoints().getValue())
                .reversed()
                .thenComparingInt(p -> p.getScoringTable().getFoodPoints().getValue())
                .reversed();


        PlayerHand best = players.stream()
                .max(cmp)
                .orElseThrow(() -> new IllegalArgumentException("Lista vuota"));




        return players.stream()
                .filter(p ->
                        p.getScoringTable().getPrestigePoints().getValue() ==
                                best.getScoringTable().getPrestigePoints().getValue() &&
                                p.getScoringTable().getFoodPoints().getValue() ==
                                        best.getScoringTable().getFoodPoints().getValue()
                )
                .map(p -> p.getTotem())
                .toList();
    }

    public ScoringResultsRecord getRecord(){
        List<Totem> winners = getWinners();
        List<Totem> order = getOrder();
        return new ScoringResultsRecord(winners, order);
    }
}
