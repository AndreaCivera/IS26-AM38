package it.polimi.ingsw.am38.observers.endGameObserver;

import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.DTO.GameStateDTO;
import it.polimi.ingsw.am38.DTO.GameStateEndRoundDTO;
import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.DTO.TotemDTO;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.model.API.IVirtualView;
import it.polimi.ingsw.am38.model.board.playerHand.*;
import it.polimi.ingsw.am38.model.card.characters.CharacterType;
import it.polimi.ingsw.am38.model.card.characters.Invention;
import it.polimi.ingsw.am38.model.observers.endgame.EndGameObserver;
import it.polimi.ingsw.am38.model.observers.endgame.scoringresults.ScoringResults;
import it.polimi.ingsw.am38.model.turnmachine.GamePhase;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;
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

        PlayerHand player = createPlayer("P1", ColorType.BLACK, 15);
        observer.addPlayerListener(player);

        ScoringResults results = observer.applyEndGameScoring();

        assertNotNull(results);
        assertEquals(1, results.getResults().size(), "Dovrebbe esserci un solo player nei risultati");
        assertTrue(results.getResults().containsKey(player.getTotem()), "Il totem del player dovrebbe essere presente");
        assertEquals(15, results.getResults().get(player.getTotem()), "Il punteggio finale dovrebbe restare invariato");
    }

    @Test
    void applyEndGameScoring_withMultiplePlayers_shouldReturnAllPlayersResults() {
        EndGameObserver observer = new EndGameObserver(new FakeVirtualView());

        PlayerHand p1 = createPlayer("P1", ColorType.BLACK, 10);
        PlayerHand p2 = createPlayer("P2", ColorType.WHITE, 20);

        observer.addPlayerListener(p1);
        observer.addPlayerListener(p2);

        ScoringResults results = observer.applyEndGameScoring();

        assertNotNull(results);
        assertEquals(2, results.getResults().size(), "Dovrebbero esserci due player nei risultati");

        assertEquals(10, results.getResults().get(p1.getTotem()), "Punteggio errato per P1");
        assertEquals(20, results.getResults().get(p2.getTotem()), "Punteggio errato per P2");
    }

    // =============================
    // TEST EMPTY STATE
    // =============================

    @Test
    void applyEndGameScoring_withoutPlayers_shouldReturnEmptyResults() {
        EndGameObserver observer = new EndGameObserver(new FakeVirtualView());

        ScoringResults results = observer.applyEndGameScoring();

        assertNotNull(results, "I risultati non dovrebbero essere null");
        assertTrue(results.getResults().isEmpty(), "I risultati dovrebbero essere vuoti");
    }

    // =============================
    // TEST NO BONUS CASE
    // =============================

    @Test
    void applyEndGameScoring_withPlayerWithoutEndGameBonuses_shouldKeepOriginalPrestige() {
        EndGameObserver observer = new EndGameObserver(new FakeVirtualView());

        PlayerHand player = createPlayer("P1", ColorType.BLACK, 10);
        observer.addPlayerListener(player);

        ScoringResults results = observer.applyEndGameScoring();

        assertEquals(10, results.getResults().get(player.getTotem()),
                "Senza bonus di endgame il prestigio finale dovrebbe restare invariato");
    }

    // =============================
    // TEST INTERNAL CONSISTENCY
    // =============================

    @Test
    void applyEndGameScoring_shouldReturnResultsConsistentWithPlayersPrestige() {
        EndGameObserver observer = new EndGameObserver(new FakeVirtualView());

        PlayerHand p1 = createPlayer("P1", ColorType.BLACK, 7);
        PlayerHand p2 = createPlayer("P2", ColorType.WHITE, 13);
        PlayerHand p3 = createPlayer("P3", ColorType.WHITE, 0);

        observer.addPlayerListener(p1);
        observer.addPlayerListener(p2);
        observer.addPlayerListener(p3);

        ScoringResults results = observer.applyEndGameScoring();

        assertEquals(7, results.getResults().get(p1.getTotem()));
        assertEquals(13, results.getResults().get(p2.getTotem()));
        assertEquals(0, results.getResults().get(p3.getTotem()));
    }


    // =============================
    // TEST END GAME BONUSES
    // =============================

    @Test
    void applyEndGameScoring_shouldAddBuildingPrintedPrestigeBonus() {
        EndGameObserver observer = new EndGameObserver(new FakeVirtualView());

        PlayerHand player = new PlayerHand(new Totem("P1", ColorType.BLACK));
        player.getScoringTable().addPrestigePoints(new PrestigePoint(10));

        PrestigePoint buildingBonus =
                player.getModifierTable().get(ModifierKey.BONUSBUILDINGENDGAME);

        buildingBonus.add(new PrestigePoint(8));

        observer.addPlayerListener(player);

        ScoringResults results = observer.applyEndGameScoring();

        assertEquals(18, results.getResults().get(player.getTotem()));
    }

    @Test
    void applyEndGameScoring_shouldAddTenPrestigeForEveryTwoArtists() {
        EndGameObserver observer = new EndGameObserver(new FakeVirtualView());

        PlayerHand player = new PlayerHand(new Totem("P1", ColorType.BLACK));
        player.getScoringTable().addPrestigePoints(new PrestigePoint(10));

        player.getScoringTable().incrementCharacters(CharacterType.ARTIST);
        player.getScoringTable().incrementCharacters(CharacterType.ARTIST);
        player.getScoringTable().incrementCharacters(CharacterType.ARTIST);

        observer.addPlayerListener(player);

        ScoringResults results = observer.applyEndGameScoring();

        assertEquals(20, results.getResults().get(player.getTotem()));
    }

    @Test
    void applyEndGameScoring_shouldAddInventorBonus() {
        EndGameObserver observer = new EndGameObserver(new FakeVirtualView());

        PlayerHand player = new PlayerHand(new Totem("P1", ColorType.BLACK));
        player.getScoringTable().addPrestigePoints(new PrestigePoint(10));

        player.getScoringTable().incrementCharacters(CharacterType.INVENTOR);
        player.getScoringTable().incrementCharacters(CharacterType.INVENTOR);
        player.getScoringTable().incrementCharacters(CharacterType.INVENTOR);

        player.getScoringTable().incrementInventions(Invention.FISHING);
        player.getScoringTable().incrementInventions(Invention.NAVIGATION);

        observer.addPlayerListener(player);

        ScoringResults results = observer.applyEndGameScoring();


        assertEquals(16, results.getResults().get(player.getTotem()));
    }

    @Test
    void applyEndGameScoring_shouldAddBuildersEndGameBonus() {
        EndGameObserver observer = new EndGameObserver(new FakeVirtualView());

        PlayerHand player = new PlayerHand(new Totem("P1", ColorType.BLACK));
        player.getScoringTable().addPrestigePoints(new PrestigePoint(10));

        PrestigePoint buildersBonus =
                player.getModifierTable().get(ModifierKey.BUILDERSENDGAMEBONUS);

        buildersBonus.add(new PrestigePoint(6));

        observer.addPlayerListener(player);

        ScoringResults results = observer.applyEndGameScoring();

        assertEquals(16, results.getResults().get(player.getTotem()));
    }

    @Test
    void applyEndGameScoring_shouldAddAllEndGameBonusesTogether() {
        EndGameObserver observer = new EndGameObserver(new FakeVirtualView());

        PlayerHand player = new PlayerHand(new Totem("P1", ColorType.BLACK));
        player.getScoringTable().addPrestigePoints(new PrestigePoint(10));

        PrestigePoint buildingBonus =
                player.getModifierTable().get(ModifierKey.BONUSBUILDINGENDGAME);
        buildingBonus.add(new PrestigePoint(8));

        PrestigePoint buildersBonus =
                player.getModifierTable().get(ModifierKey.BUILDERSENDGAMEBONUS);
        buildersBonus.add(new PrestigePoint(6));

        player.getScoringTable().incrementCharacters(CharacterType.ARTIST);
        player.getScoringTable().incrementCharacters(CharacterType.ARTIST);

        player.getScoringTable().incrementCharacters(CharacterType.INVENTOR);
        player.getScoringTable().incrementCharacters(CharacterType.INVENTOR);

        player.getScoringTable().incrementInventions(Invention.FISHING);
        player.getScoringTable().incrementInventions(Invention.NAVIGATION);

        observer.addPlayerListener(player);

        ScoringResults results = observer.applyEndGameScoring();

        /*
         * Base: 10
         * PP building stampati: +8
         * Bonus builders: +6
         * Artisti: 2 artisti = +10
         * Inventori: 2 inventori * 2 invenzioni diverse = +4
         * Totale = 38
         */
        assertEquals(38, results.getResults().get(player.getTotem()));
    }
    // =============================
    // HELPERS
    // =============================

    private PlayerHand createPlayer(String name, ColorType colorType, int prestige) {
        PlayerHand player = new PlayerHand(new Totem(name, colorType));
        player.getScoringTable().addPrestigePoints(new PrestigePoint(prestige));
        return player;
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
        public void updateEventApplied(List<EventEffect> eventEffects, CardDTO event) {
        }

        @Override
        public void activateReconnectedPlayer(Totem totem, GameStateDTO gameStateDTO) {
        }

    }


}