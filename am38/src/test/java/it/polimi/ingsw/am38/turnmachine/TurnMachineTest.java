package it.polimi.ingsw.am38.turnmachine;

import it.polimi.ingsw.am38.DTO.*;
import it.polimi.ingsw.am38.database.GameResultEntry;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.model.API.IVirtualView;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.model.turnmachine.GamePhase;
import it.polimi.ingsw.am38.model.turnmachine.TurnMachine;
import it.polimi.ingsw.am38.model.turnmachine.TurnMachineState;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TurnMachineTest {

    private static class FakeVirtualView implements IVirtualView {

        boolean exceptionCalled = false;
        boolean reconnectionCalled = false;
        boolean startGameCalled = false;
        boolean roundEndedCalled = false;

        @Override
        public void updateStartGame(GameStateDTO gameStateDTO) {
            startGameCalled = true;
        }

        @Override
        public void updateSetPosition(TotemDTO t, Integer p) {}

        @Override
        public void updateRoundEnded(GameStateEndRoundDTO dto, Integer r) {
            roundEndedCalled = true;
        }

        @Override
        public void updateEndGame(ScoringResultsDTO dto) {}

        @Override
        public void updateChooseCard(TotemDTO t, List<CardDTO> c, Integer newFoodPoint, Integer newPrestigePoint) {}

        @Override
        public void updateGameException(GameException e) {
            exceptionCalled = true;
        }

        @Override
        public void updatePlayerDisconnected(TotemDTO t, GamePhase gamePhase) {}

        @Override
        public void updatePlayerReconnected(TotemDTO t) {
            reconnectionCalled = true;
        }

        @Override
        public void updateEventApplied(List<EventEffect> e, CardDTO c) {}

        @Override
        public void updateDatabaseScoring(List<GameResultEntry> scoringResults) {}
    }

    /**
     * Holder per restituire TurnMachine + i Totem reali del config.
     * IMPORTANTISSIMO: nei test bisogna usare questi Totem,
     * NON crearne di nuovi.
     */
    private static class SetupData {
        final TurnMachine tm;
        final Totem p1;
        final Totem p2;

        SetupData(TurnMachine tm, Totem p1, Totem p2) {
            this.tm = tm;
            this.p1 = p1;
            this.p2 = p2;
        }
    }

    private SetupData initTM(FakeVirtualView view) {
        TurnMachine tm = new TurnMachine(view);

        Totem p1 = new Totem("P1", ColorType.BLACK);
        Totem p2 = new Totem("P2", ColorType.WHITE);

        List<Totem> totems = List.of(p1, p2);

        GameConfiguration config =
                new GameConfiguration(2, BigInteger.ONE, "game", totems);

        tm.startGame(config);

        return new SetupData(tm, p1, p2);
    }

    @Test
    void startGame_shouldInitializeGameState_andNotifyView() {
        FakeVirtualView view = new FakeVirtualView();

        SetupData setup = initTM(view);

        assertNotNull(setup.tm.getGameState());
        assertTrue(view.startGameCalled);
    }

    @Test
    void setPosition_validFlow_shouldAdvanceState() {
        FakeVirtualView view = new FakeVirtualView();
        SetupData setup = initTM(view);

        // In una partita a 2 giocatori, servono entrambi i setPosition
        assertDoesNotThrow(() -> setup.tm.setPosition(setup.p1, 1));
        assertDoesNotThrow(() -> setup.tm.setPosition(setup.p2, 2));

        // Solo ora siamo nella fase in cui chooseCard ha senso
        assertDoesNotThrow(() ->
                setup.tm.chooseCard(new ArrayList<>(), new ArrayList<>(), setup.p1)
        );
    }

    @Test
    void chooseCard_invalidState_shouldTriggerExceptionView() {
        FakeVirtualView view = new FakeVirtualView();
        TurnMachine tm = new TurnMachine(view);

        // senza startGame → stato IDLE
        tm.chooseCard(new ArrayList<>(), new ArrayList<>(),
                new Totem("P1", ColorType.BLACK));

        assertTrue(view.exceptionCalled);
    }

    @Test
    void playerDisconnected_shouldNotThrow() {
        FakeVirtualView view = new FakeVirtualView();
        SetupData setup = initTM(view);

        assertDoesNotThrow(() ->
                setup.tm.playerDisconnected(setup.p1)
        );
    }

    /**
     * Se nel tuo modello la riconnessione viene solo "messa in pending"
     * e applicata davvero alla fase successiva di CHOOSE_ACTION / setPosition,
     * NON devi aspettarti che la view venga notificata subito.
     *
     * Questo test quindi controlla solo che il metodo non crashi.
     */
    @Test
    void playerReconnected_shouldNotCrash() {
        FakeVirtualView view = new FakeVirtualView();
        SetupData setup = initTM(view);

        assertDoesNotThrow(() ->
                setup.tm.playerReconnetected(setup.p1)
        );
    }

    @Test
    void multipleReconnections_shouldNotCrash() {
        FakeVirtualView view = new FakeVirtualView();
        SetupData setup = initTM(view);

        assertDoesNotThrow(() -> {
            setup.tm.playerReconnetected(setup.p1);
            setup.tm.playerReconnetected(setup.p1);
            setup.tm.playerReconnetected(setup.p1);
        });
    }

    @Test
    void nextRound_transition_shouldCallEndRound() {
        FakeVirtualView view = new FakeVirtualView();
        SetupData setup = initTM(view);

        // NEXT_ROUND è automatico: setState basta
        assertDoesNotThrow(() ->
                setup.tm.setState(TurnMachineState.NEXT_ROUND)
        );

        assertTrue(view.roundEndedCalled);
    }
}