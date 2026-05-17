package it.polimi.ingsw.am38.turnmachine;

import it.polimi.ingsw.am38.DTO.*;
import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.characters.Characters;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;
import it.polimi.ingsw.am38.network.update.IVirtualView;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TurnMachineTest {

    // =========================
    // ✅ FAKE VIEW
    // =========================
    private static class FakeVirtualView implements IVirtualView {

        boolean exceptionCalled = false;
        boolean reconnectionCalled = false;
        boolean startGameCalled = false;
        boolean roundEndedCalled = false;

        @Override
        public void updateStartGame(GameStateDTO gameStateDTO) {
            startGameCalled = true;
        }

        @Override public void updateSetPosition(TotemDTO t, Integer p) {}

        @Override
        public void updateRoundEnded(GameStateDTO dto, Integer r) {
            roundEndedCalled = true;
        }

        @Override public void updateEndGame(ScoringResultsDTO dto) {}

        @Override public void updateChooseCard(TotemDTO t, List<CardDTO> c, Integer newFoodPoint, Integer newPrestigePoint) {}

        @Override
        public void updateGameException(GameException e) {
            exceptionCalled = true;
        }

        @Override public void updatePlayerDisconnected(TotemDTO t) {}

        @Override
        public void updatePlayerReconnected(TotemDTO t) {
            reconnectionCalled = true;
        }

        @Override public void updateEventApllied(List<EventEffect> e, CardDTO c) {}
    }

    private TurnMachine initTM(FakeVirtualView view) {
        TurnMachine tm = new TurnMachine(view);

        List<Totem> totems = List.of(
                new Totem("P1", ColorType.BLACK),
                new Totem("P2", ColorType.WHITE)   // ✅ AGGIUNTO
        );

        GameConfiguration config =
                new GameConfiguration(2, BigInteger.ONE, "game", totems);

        tm.startGame(config);

        return tm;
    }

    // =========================
    // ✅ START GAME
    // =========================
    @Test
    void startGame_shouldInitializeGameState_andNotifyView() {
        FakeVirtualView view = new FakeVirtualView();
        TurnMachine tm = new TurnMachine(view);

        List<Totem> totems = List.of(
                new Totem("P1", ColorType.BLACK),
                new Totem("P2", ColorType.WHITE) // ✅ aggiunto
        );

        GameConfiguration config =
                new GameConfiguration(2, BigInteger.ONE, "game", totems); // ✅ 2

        tm.startGame(config);

        assertNotNull(tm.getGameState());
        assertTrue(view.startGameCalled);
    }

    // =========================
    // ✅ SET POSITION REAL FLOW
    // =========================
    @Test
    void setPosition_validFlow_shouldAdvanceState() {
        FakeVirtualView view = new FakeVirtualView();
        TurnMachine tm = initTM(view);

        Totem player = new Totem("P1", ColorType.BLACK);

        // siamo in CHOOSE_ACTION
        assertDoesNotThrow(() ->
                tm.setPosition(player, 1)
        );

        // ora dovrebbe passare a PLAYER_TURN → chooseCard non deve crashare
        assertDoesNotThrow(() ->
                tm.chooseCard(new ArrayList<>(), new ArrayList<>(), player)
        );
    }

    // =========================
    // ❌ CHOOSE CARD IN STATO SBAGLIATO
    // =========================
    @Test
    void chooseCard_invalidState_shouldTriggerExceptionView() {
        FakeVirtualView view = new FakeVirtualView();
        TurnMachine tm = new TurnMachine(view);

        // senza startGame → stato IDLE
        tm.chooseCard(new ArrayList<>(), new ArrayList<>(),
                new Totem("P1", ColorType.BLACK));

        assertTrue(view.exceptionCalled);
    }

    // =========================
    // ✅ DISCONNECT
    // =========================
    @Test
    void playerDisconnected_shouldNotThrow() {
        FakeVirtualView view = new FakeVirtualView();
        TurnMachine tm = initTM(view);

        Totem player = new Totem("P1", ColorType.BLACK);

        assertDoesNotThrow(() ->
                tm.playerDisconnected(player)
        );
    }

    // =========================
    // ✅ RECONNECT
    // =========================
    @Test
    void playerReconnected_shouldNotifyView() {
        FakeVirtualView view = new FakeVirtualView();
        TurnMachine tm = new TurnMachine(view);

        Totem player = new Totem("P1", ColorType.BLACK);

        tm.playerReconnetected(player);

        assertTrue(view.reconnectionCalled);
    }

    // =========================
    // ✅ MULTI RECONNECT
    // =========================
    @Test
    void multipleReconnections_shouldNotCrash() {
        FakeVirtualView view = new FakeVirtualView();
        TurnMachine tm = new TurnMachine(view);

        Totem player = new Totem("P1", ColorType.BLACK);

        assertDoesNotThrow(() -> {
            tm.playerReconnetected(player);
            tm.playerReconnetected(player);
            tm.playerReconnetected(player);
        });
    }

    // =========================
    // ✅ NEXT ROUND TRANSITION
    // =========================
    @Test
    void nextRound_transition_shouldCallEndRound() {
        FakeVirtualView view = new FakeVirtualView();
        TurnMachine tm = initTM(view);

        // forziamo lo stato
        tm.setState(TurnMachineState.NEXT_ROUND);

        TurnMachineState.NEXT_ROUND.transitionToNextState(tm);

        assertTrue(view.roundEndedCalled);
    }


}