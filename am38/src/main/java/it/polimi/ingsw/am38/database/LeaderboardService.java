package it.polimi.ingsw.am38.database;

import it.polimi.ingsw.am38.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.observers.endgame.scoringresults.ScoringResults;

import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


public class LeaderboardService {

    private final LeaderboardRepository repository;

    public LeaderboardService() {
        this.repository = new LeaderboardRepository();
    }

    public LeaderboardService(LeaderboardRepository repository) {
        this.repository = repository;
    }

    public record EndGameResult(
            int                   position,
            int                   totalGames,
            List<GameResultEntry> leaderboard
    ) {}

    public Map<Totem, EndGameResult> saveAndGetRankings(List<PlayerHand> players)
            throws SQLException {

        if (players == null || players.isEmpty())
            throw new IllegalArgumentException("La lista dei giocatori non può essere vuota");

        int numPlayers = players.size();
        Map<Totem, EndGameResult> results = new LinkedHashMap<>();

        for (PlayerHand player : players) {
            Totem  totem    = player.getTotem();
            String nickname = totem.getPlayerName();
            int    score    = player.getScoringTable().getPrestigePoints().getValue();

            // 1. Salva e ottieni posizione
            SaveResult saved = repository.saveResult(nickname, score, numPlayers);

            // 2. Carica la classifica completa per questo numPlayers
            List<GameResultEntry> leaderboard = repository.getLeaderboard(numPlayers);

            results.put(totem, new EndGameResult(
                    saved.position(),
                    saved.totalGames(),
                    leaderboard
            ));
        }

        return results;
    }

    public List<GameResultEntry> getLeaderboard(int numPlayers) throws SQLException {
        return repository.getLeaderboard(numPlayers);
    }
}
