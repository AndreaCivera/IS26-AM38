package it.polimi.ingsw.am38.observers.endgame.scoringresults;

import it.polimi.ingsw.am38.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.DTO.TotemDTO;

import java.util.*;

public class ScoringResults{
    private final List<PlayerHand> players;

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

    public List<TotemDTO> getOrder(){
        return players.stream().
                sorted(Comparator.comparingInt(player -> player.getScoringTable().getPrestigePoints().getValue())).
                map(PlayerHand::getTotem).
                map(TotemDTO::new).toList();
    }

    public List<TotemDTO> getWinners(){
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
                .map(PlayerHand::getTotem)
                .map(TotemDTO::new).toList();
    }

    public Map<Totem, Integer> getBestResults() {

        Map<Totem, Integer> bestResults = new HashMap<>();

        Comparator<PlayerHand> cmp = Comparator
                .comparingInt((PlayerHand p) -> p.getScoringTable().getPrestigePoints().getValue())
                .reversed()
                .thenComparingInt(p -> p.getScoringTable().getFoodPoints().getValue())
                .reversed();
        
        PlayerHand best = players.stream()
                .max(cmp)
                .orElseThrow(() -> new IllegalArgumentException("Lista vuota"));

        int bestPrestige = best.getScoringTable().getPrestigePoints().getValue();
        int bestFood = best.getScoringTable().getFoodPoints().getValue();

        for (PlayerHand p : players) {
            int prestige = p.getScoringTable().getPrestigePoints().getValue();
            int food = p.getScoringTable().getFoodPoints().getValue();

            if (prestige == bestPrestige && food == bestFood) {
                bestResults.put(p.getTotem(), prestige);
            }
        }

        return bestResults;
    }
}
