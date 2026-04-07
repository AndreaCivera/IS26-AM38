package it.polimi.ingsw.am38.observers.endgame.scoringresults;

import it.polimi.ingsw.am38.board.playerHand.Totem;

import java.util.List;

public record ScoringResultsRecord(List<Totem> winners, List<Totem> order) {

    public ScoringResultsRecord {
        winners = List.copyOf(winners);
        order = List.copyOf(order);
    }
}
