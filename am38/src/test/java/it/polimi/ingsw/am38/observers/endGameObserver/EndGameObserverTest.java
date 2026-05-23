package it.polimi.ingsw.am38.observers.endGameObserver;

import it.polimi.ingsw.am38.DTO.*;
import it.polimi.ingsw.am38.database.GameResultEntry;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.model.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.turnmachine.GamePhase;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;
import it.polimi.ingsw.am38.model.API.IVirtualView;
import it.polimi.ingsw.am38.model.observers.endgame.EndGameObserver;
import it.polimi.ingsw.am38.model.observers.endgame.scoringresults.ScoringResults;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EndGameObserverTest {

    // =============================
    // TEST PLAYER REGISTRATION
    // =============================

    @Test
    void applyEndGameScoring_withRegisteredPlayer_shouldReturnScoringResultsContainingPlayer() {
        EndGameObserver observer = new EndGameObserver(new FakeVirtualView());

        PlayerHand player = new PlayerHand(new Totem("P1", ColorType.BLACK));
        player.getScoringTable().addPrestigePoints(new PrestigePoint(15));

        observer.addPlayerListener(player);

        ScoringResults results = observer.applyEndGameScoring();

        assertEquals(1, results.getResults().size());
        assertEquals(15, results.getResults().get(player.getTotem()));
    }

    @Test
    void applyEndGameScoring_withMultiplePlayers_shouldReturnAllPlayersResults() {
        EndGameObserver observer = new EndGameObserver(new FakeVirtualView());

        PlayerHand p1 = new PlayerHand(new Totem("P1", ColorType.BLACK));
        PlayerHand p2 = new PlayerHand(new Totem("P2", ColorType.WHITE));

        p1.getScoringTable().addPrestigePoints(new PrestigePoint(10));
        p2.getScoringTable().addPrestigePoints(new PrestigePoint(20));

        observer.addPlayerListener(p1);
        observer.addPlayerListener(p2);

        ScoringResults results = observer.applyEndGameScoring();

        assertEquals(2, results.getResults().size());
        assertEquals(10, results.getResults().get(p1.getTotem()));
        assertEquals(20, results.getResults().get(p2.getTotem()));
    }

    // =============================
    // TEST EMPTY STATE
    // =============================

    @Test
    void applyEndGameScoring_withoutPlayers_shouldReturnEmptyResults() {
        EndGameObserver observer = new EndGameObserver(new FakeVirtualView());

        ScoringResults results = observer.applyEndGameScoring();

        assertNotNull(results);
        assertTrue(results.getResults().isEmpty());
    }

    // =============================
    // TEST CURRENT IMPLEMENTATION LIMIT
    // =============================

    @Test
    void applyEndGameScoring_currentImplementation_shouldNotApplyComputedBonusToPlayerPrestige() {
        EndGameObserver observer = new EndGameObserver(new FakeVirtualView());

        PlayerHand player = new PlayerHand(new Totem("P1", ColorType.BLACK));
        player.getScoringTable().addPrestigePoints(new PrestigePoint(10));

        observer.addPlayerListener(player);

        ScoringResults results = observer.applyEndGameScoring();

        assertEquals(10, results.getResults().get(player.getTotem()));
    }

    // =============================
    // FAKE VIRTUAL VIEW
    // =============================

    private static class FakeVirtualView implements IVirtualView {

        @Override
        public void updateStartGame(GameStateDTO gameStateDTO) {
        }

        @Override
        public void updateSetPosition(TotemDTO totemDTO, Integer position) {
        }

        @Override
        public void updateRoundEnded(GameStateEndRoundDTO gameStateDTO, Integer roundNumber) {
        }

        @Override
        public void updateEndGame(ScoringResultsDTO scoringResultsDTO) {
        }

        @Override
        public void updateChooseCard(TotemDTO totemDTO,
                                     List<CardDTO> cardDTOList,
                                     Integer newFoodPoints,
                                     Integer newPrestigePoints) {
        }

        @Override
        public void updateGameException(GameException gameException) {
        }

        @Override
        public void updatePlayerDisconnected(TotemDTO totemDTO, GamePhase gamePhase) {
        }

        @Override
        public void updatePlayerReconnected(TotemDTO totemDTO) {
        }

        @Override
        public void updateEventApplied(List<EventEffect> eventEffects, CardDTO event) {
        }

        @Override
        public void updateDatabaseScoring(List<GameResultEntry> scoringResults) {
        }
    }
}