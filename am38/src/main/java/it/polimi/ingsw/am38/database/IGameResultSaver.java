package it.polimi.ingsw.am38.database;

import it.polimi.ingsw.am38.model.observers.endgame.scoringresults.ScoringResults;

public interface IGameResultSaver {
    void save(ScoringResults scoringResults);
}