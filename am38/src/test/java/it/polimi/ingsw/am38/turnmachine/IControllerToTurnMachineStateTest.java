package it.polimi.ingsw.am38.turnmachine;

import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.exceptions.NoValidGameStartCallException;
import it.polimi.ingsw.am38.model.turnmachine.IControllerToTurnMachineState;
import it.polimi.ingsw.am38.model.turnmachine.ITurnMachineNextStateSetter;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.ErrorType;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class IControllerToTurnMachineStateTest {

    // =========================
    // ✅ FAKE STATE
    // =========================
    private static class FakeState implements IControllerToTurnMachineState {
        @Override
        public void transitionToNextState(ITurnMachineNextStateSetter ctx) {}

        @Override
        public boolean isAutomatic() {
            return false;
        }
    }

    // =========================
    // ✅ FAKE CONTEXT
    // =========================
    private static class FakeContext implements ITurnMachineNextStateSetter {

        private final List<Totem> pendingTotems = new ArrayList<>();

        @Override
        public void setState(it.polimi.ingsw.am38.model.turnmachine.TurnMachineState state) {}

        @Override
        public it.polimi.ingsw.am38.model.gamestate.GameState getGameState() {
            return null;
        }

        @Override
        public List<Totem> getPendingTotems() {
            return pendingTotems;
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
    // ✅ playerReconnected default
    // =========================
    @Test
    void playerReconnected_shouldAddTotem_toPendingList() {
        FakeState state = new FakeState();
        FakeContext ctx = new FakeContext();

        Totem t = new Totem("P1", ColorType.BLACK);

        state.playerReconnected(ctx, t);

        assertEquals(1, ctx.getPendingTotems().size());
        assertTrue(ctx.getPendingTotems().contains(t));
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