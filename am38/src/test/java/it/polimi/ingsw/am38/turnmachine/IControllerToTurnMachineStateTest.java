package it.polimi.ingsw.am38.turnmachine;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.characters.Characters;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.exceptions.NoValidGameStartCallException;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.ErrorType;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class IControllerToTurnMachineStateTest {

    // =========================
    // ✅ FAKE IMPLEMENTATION
    // =========================
    private static class FakeState implements IControllerToTurnMachineState {
        @Override
        public void transitionToNextState(ITurnMachineNextStateSetter ctx) {
            // non serve fare nulla
        }
        @Override
        public boolean isAutomatic() {
            return false;
        }
    }

    // =========================
    // ❌ startGame default
    // =========================
    @Test
    void startGame_shouldThrowByDefault() {
        FakeState state = new FakeState();

        assertThrows(NoValidGameStartCallException.class, () ->
                state.startGame(null, null)
        );
    }

    // =========================
    // ❌ setPosition default
    // =========================
    @Test
    void setPosition_shouldThrowByDefault() {
        FakeState state = new FakeState();

        Totem t = new Totem("P1", ColorType.BLACK);

        GameException ex = assertThrows(GameException.class, () ->
                state.setPosition(null, t, 1)
        );

        assertEquals(ErrorType.NO_ACTION_ALLOWED, ex.getErrorType());
    }

    // =========================
    // ❌ chooseCard default
    // =========================
    @Test
    void chooseCard_shouldThrowByDefault() {
        FakeState state = new FakeState();

        Totem t = new Totem("P1", ColorType.BLACK);

        GameException ex = assertThrows(GameException.class, () ->
                state.chooseCard(null,
                        new ArrayList<>(),
                        new ArrayList<>(),
                        t)
        );

        assertEquals(ErrorType.NO_ACTION_ALLOWED, ex.getErrorType());
    }

    // =========================
    // ✅ reconnectPlayers default
    // =========================
    @Test
    void reconnectPlayers_shouldNotThrow() {
        FakeState state = new FakeState();

        List<Totem> players = new ArrayList<>();
        players.add(new Totem("P1", ColorType.BLACK));

        assertDoesNotThrow(() ->
                state.reconnectPlayers(players, null)
        );
    }

    // =========================
    // ✅ transitionToNextState
    // =========================
    @Test
    void transitionToNextState_shouldBeCallable() {
        FakeState state = new FakeState();

        assertDoesNotThrow(() ->
                state.transitionToNextState(null)
        );
    }
}