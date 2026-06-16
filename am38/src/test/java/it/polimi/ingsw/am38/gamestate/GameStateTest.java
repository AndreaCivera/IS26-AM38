package it.polimi.ingsw.am38.gamestate;

import it.polimi.ingsw.am38.DTO.*;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.model.API.IVirtualView;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.card.characters.Characters;
import it.polimi.ingsw.am38.model.gamestate.GameState;
import it.polimi.ingsw.am38.model.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.model.turnmachine.GamePhase;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.ErrorType;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GameStateTest {

    private FakeVirtualView view;
    private GameState gameState;

    private Totem p1;
    private Totem p2;
    private GameConfiguration twoPlayerConfig;

    // =========================
    // FAKE VIEW
    // =========================
    private static class FakeVirtualView implements IVirtualView {
        boolean startGameCalled = false;
        boolean setPositionCalled = false;
        boolean chooseCardCalled = false;
        boolean roundEndedCalled = false;
        boolean disconnectedCalled = false;
        boolean reconnectedCalled = false;
        boolean endGameCalled = false;

        int newPlayerOrderCallCount = 0;

        TotemDTO lastChooseCardTotem;
        List<CardDTO> lastChosenCards;
        Integer lastFoodPoints;
        Integer lastPrestigePoints;

        TotemDTO lastDisconnectedTotem;
        GamePhase lastDisconnectedPhase;

        List<PlayerTurnDTO> lastPlayerOrder;

        @Override
        public void updateStartGame(GameStateDTO gameStateDTO) {
            startGameCalled = true;
        }

        @Override
        public void updateSetPosition(TotemDTO t, Integer p) {
            setPositionCalled = true;
        }

        @Override
        public void updateRoundEnded(GameStateEndRoundDTO dto, Integer r) {
            roundEndedCalled = true;
        }

        @Override
        public void updateEndGame(ScoringResultsDTO dto) {
            endGameCalled = true;
        }

        @Override
        public void updateChooseCard(TotemDTO t,
                                     List<CardDTO> c,
                                     Integer newFoodPoint,
                                     Integer newPrestigePoint) {
            chooseCardCalled = true;
            lastChooseCardTotem = t;
            lastChosenCards = c;
            lastFoodPoints = newFoodPoint;
            lastPrestigePoints = newPrestigePoint;
        }

        @Override
        public void updateGameException(GameException e) {
            // not needed
        }

        @Override
        public void updatePlayerDisconnected(TotemDTO t, GamePhase gamePhase) {
            disconnectedCalled = true;
            lastDisconnectedTotem = t;
            lastDisconnectedPhase = gamePhase;
        }

        @Override
        public void updateEventApplied(List<EventEffect> e, CardDTO c) {
            // not needed
        }

        @Override
        public void updateNewPlayerOrder(List<PlayerTurnDTO> playerTurnDTOList) {
            newPlayerOrderCallCount++;
            lastPlayerOrder = playerTurnDTOList;
        }

        @Override
        public void activateReconnectedPlayer(Totem totem, GameStateDTO gameStateDTO) {
            reconnectedCalled = true;
        }
    }

    // =========================
    // SETUP
    // =========================
    @BeforeEach
    void setUp() {
        view = new FakeVirtualView();
        gameState = new GameState(view);

        p1 = new Totem("P1", ColorType.BLACK);
        p2 = new Totem("P2", ColorType.WHITE);

        twoPlayerConfig = new GameConfiguration(
                2,
                BigInteger.ONE,
                "game-test",
                List.of(p1, p2)
        );
    }

    private void startTwoPlayerGame() {
        gameState.notifyStartGame(twoPlayerConfig);
    }

    private void completePositionPhase() {
        gameState.notifySetPosition(p1, 1);
        gameState.notifySetPosition(p2, 2);
    }

    private void enterChooseCardPhase() {
        startTwoPlayerGame();
        completePositionPhase();
        gameState.notifyNewOrder();
    }

    private List<Characters> pickOneBottomCharacter() {
        List<Characters> result = new ArrayList<>();

        if (!gameState.getCardOnBoard().getBottomRow().getCharacters().isEmpty()) {
            result.add(gameState.getCardOnBoard().getBottomRow().getCharacters().getFirst());
        }

        return result;
    }

    private List<Characters> pickOneUpperCharacter() {
        List<Characters> result = new ArrayList<>();

        if (!gameState.getCardOnBoard().getUpperRow().getCharacters().isEmpty()) {
            result.add(gameState.getCardOnBoard().getUpperRow().getCharacters().getFirst());
        }

        return result;
    }

    private static GameConfiguration createConfig(String gameName, Totem... totems) {
        return new GameConfiguration(
                totems.length,
                BigInteger.ONE,
                gameName,
                List.of(totems)
        );
    }

    // =========================
    // START GAME
    // =========================
    @Test
    void notifyStartGame_shouldInitializePlayersAndNotifyView() {
        startTwoPlayerGame();

        assertAll(
                () -> assertTrue(view.startGameCalled),
                () -> assertEquals(2, gameState.getPlayers().size()),
                () -> assertEquals("game-test", gameState.getGameName()),
                () -> assertNotNull(gameState.getCardOnBoard()),
                () -> assertNotNull(gameState.getBiddingTrail())
        );
    }

    @Test
    void notifyStartGame_shouldAssignInitialFoodCorrectlyForTwoPlayers() {
        startTwoPlayerGame();

        PlayerHand first = gameState.getPlayers().get(0);
        PlayerHand second = gameState.getPlayers().get(1);

        assertAll(
                () -> assertEquals(2, first.getScoringTable().getFoodPoints().getValue()),
                () -> assertEquals(3, second.getScoringTable().getFoodPoints().getValue())
        );
    }

    @Test
    void notifyStartGame_shouldAssignInitialFoodCorrectlyForFourPlayers() {
        Totem p3 = new Totem("P3", ColorType.BLACK);
        Totem p4 = new Totem("P4", ColorType.YELLOW);

        GameConfiguration fourPlayerConfig = createConfig("game-4p", p1, p2, p3, p4);

        gameState.notifyStartGame(fourPlayerConfig);

        List<PlayerHand> players = gameState.getPlayers();

        assertAll(
                () -> assertEquals(4, players.size()),
                () -> assertEquals(2, players.get(0).getScoringTable().getFoodPoints().getValue()),
                () -> assertEquals(3, players.get(1).getScoringTable().getFoodPoints().getValue()),
                () -> assertEquals(3, players.get(2).getScoringTable().getFoodPoints().getValue()),
                () -> assertEquals(4, players.get(3).getScoringTable().getFoodPoints().getValue())
        );
    }

    // =========================
    // POSITION PHASE
    // =========================
    @Test
    void notifySetPosition_validTurn_shouldWorkAndNotifyView() {
        startTwoPlayerGame();

        assertDoesNotThrow(() -> gameState.notifySetPosition(p1, 1));
        assertTrue(view.setPositionCalled);
    }

    @Test
    void notifySetPosition_wrongTurn_shouldThrowGameException() {
        startTwoPlayerGame();

        GameException ex = assertThrows(GameException.class, () ->
                gameState.notifySetPosition(p2, 1)
        );

        assertAll(
                () -> assertEquals("Not your turn", ex.getMessage()),
                () -> assertEquals(ErrorType.NO_CURRENT_PLAYER, ex.getErrorType())
        );
    }

    @Test
    void notifySetPosition_whenAllPlayersAlreadyPositioned_shouldThrowGameException() {
        startTwoPlayerGame();
        completePositionPhase();

        GameException ex = assertThrows(GameException.class, () ->
                gameState.notifySetPosition(p1, 1)
        );

        assertAll(
                () -> assertEquals("No players left for positioning", ex.getMessage()),
                () -> assertEquals(ErrorType.NO_ACTION_ALLOWED, ex.getErrorType())
        );
    }

    @Test
    void validRemainingPlayer_shouldReturnFalseAfterAllPlayersPositioned() {
        startTwoPlayerGame();

        assertTrue(gameState.validRemainingPlayer());

        gameState.notifySetPosition(p1, 1);
        assertTrue(gameState.validRemainingPlayer());

        gameState.notifySetPosition(p2, 2);
        assertFalse(gameState.validRemainingPlayer());
    }

    // =========================
    // CHOOSE CARD PHASE
    // =========================
    @Test
    void notifyChooseCard_validTurnAfterNotifyNewOrder_shouldWorkAndNotifyView() {
        enterChooseCardPhase();

        List<Characters> selected = pickOneBottomCharacter();
        assertFalse(selected.isEmpty(), "Bottom row should contain at least one character for this test");

        assertDoesNotThrow(() ->
                gameState.notifyChooseCard(selected, new ArrayList<>(), p1)
        );

        PlayerHand currentPlayer = gameState.getPlayers()
                .stream()
                .filter(ph -> ph.getTotem().equals(p1))
                .findFirst()
                .orElseThrow();

        assertAll(
                () -> assertTrue(view.chooseCardCalled),
                () -> assertNotNull(view.lastChooseCardTotem),
                () -> assertEquals(currentPlayer.getScoringTable().getFoodPoints().getValue(), view.lastFoodPoints),
                () -> assertEquals(currentPlayer.getScoringTable().getPrestigePoints().getValue(), view.lastPrestigePoints),
                () -> assertNotNull(view.lastChosenCards),
                () -> assertEquals(1, view.lastChosenCards.size())
        );
    }

    @Test
    void notifyChooseCard_withNullBuildings_shouldWorkForValidSelection() {
        enterChooseCardPhase();

        List<Characters> selected = pickOneBottomCharacter();
        assertFalse(selected.isEmpty(), "Bottom row should contain at least one character for this test");

        assertDoesNotThrow(() ->
                gameState.notifyChooseCard(selected, null, p1)
        );

        assertTrue(view.chooseCardCalled);
    }

    @Test
    void notifyChooseCard_withoutPositioning_shouldThrowGameException() {
        startTwoPlayerGame();

        List<Characters> selected = pickOneBottomCharacter();
        assertFalse(selected.isEmpty(), "Bottom row should contain at least one character for this test");

        GameException ex = assertThrows(GameException.class, () ->
                gameState.notifyChooseCard(selected, new ArrayList<>(), p1)
        );

        assertEquals(ErrorType.NO_ACTION_ALLOWED, ex.getErrorType());
    }

    @Test
    void notifyChooseCard_afterPositioningButBeforeNotifyNewOrder_shouldThrowGameException() {
        startTwoPlayerGame();
        completePositionPhase();

        List<Characters> selected = pickOneBottomCharacter();
        assertFalse(selected.isEmpty(), "Bottom row should contain at least one character for this test");

        GameException ex = assertThrows(GameException.class, () ->
                gameState.notifyChooseCard(selected, new ArrayList<>(), p1)
        );

        assertAll(
                () -> assertEquals("No players available", ex.getMessage()),
                () -> assertEquals(ErrorType.NO_ACTION_ALLOWED, ex.getErrorType())
        );
    }

    @Test
    void notifyChooseCard_wrongCurrentPlayer_shouldThrowGameException() {
        enterChooseCardPhase();

        List<Characters> selected = pickOneUpperCharacter();
        assertFalse(selected.isEmpty(), "Upper row should contain at least one character for this test");

        GameException ex = assertThrows(GameException.class, () ->
                gameState.notifyChooseCard(selected, new ArrayList<>(), p2)
        );

        assertAll(
                () -> assertEquals("Not your turn", ex.getMessage()),
                () -> assertEquals(ErrorType.NO_CURRENT_PLAYER, ex.getErrorType())
        );
    }

    @Test
    void notifyChooseCard_afterSuccessfulAction_shouldAdvanceTurnOrder() {
        enterChooseCardPhase();

        List<Characters> firstPlayerSelection = pickOneBottomCharacter();
        List<Characters> secondPlayerSelection = pickOneUpperCharacter();

        assertFalse(firstPlayerSelection.isEmpty(), "Bottom row should contain at least one character for this test");
        assertFalse(secondPlayerSelection.isEmpty(), "Upper row should contain at least one character for this test");

        assertDoesNotThrow(() ->
                gameState.notifyChooseCard(firstPlayerSelection, new ArrayList<>(), p1)
        );

        GameException samePlayerAgain = assertThrows(GameException.class, () ->
                gameState.notifyChooseCard(firstPlayerSelection, new ArrayList<>(), p1)
        );

        assertEquals(ErrorType.NO_CURRENT_PLAYER, samePlayerAgain.getErrorType());

        assertDoesNotThrow(() ->
                gameState.notifyChooseCard(secondPlayerSelection, new ArrayList<>(), p2)
        );
    }

    @Test
    void notifyChooseCard_whenCurrentPlayerWasDisconnected_shouldThrowGameException() {
        enterChooseCardPhase();

        gameState.notifyDisconnectedPlayer(p1, GamePhase.CHOOSE_CARD);

        List<Characters> selected = pickOneBottomCharacter();
        assertFalse(selected.isEmpty(), "Bottom row should contain at least one character for this test");

        GameException ex = assertThrows(GameException.class, () ->
                gameState.notifyChooseCard(selected, new ArrayList<>(), p1)
        );

        assertEquals(ErrorType.NO_CURRENT_PLAYER, ex.getErrorType());
    }

    // =========================
    // EVENT / ROUND
    // =========================
    @Test
    void notifyEventApplication_shouldNotThrow() {
        startTwoPlayerGame();

        assertDoesNotThrow(() -> gameState.notifyEventApplication());
    }

    @Test
    void getCurrentRound_shouldReturnNonNull() {
        startTwoPlayerGame();

        assertNotNull(gameState.getCurrentRound());
    }

    @Test
    void notifyEndRound_shouldNotifyViewAndPublishNewOrder() {
        startTwoPlayerGame();
        completePositionPhase();

        assertDoesNotThrow(() -> gameState.notifyEndRound());

        assertAll(
                () -> assertTrue(view.roundEndedCalled),
                () -> assertTrue(view.newPlayerOrderCallCount >= 1),
                () -> assertNotNull(view.lastPlayerOrder)
        );
    }

    @Test
    void notifyNewOrder_whenPlayerOrderAlreadyPresent_shouldDoNothing() {
        startTwoPlayerGame();

        gameState.notifyNewOrder();

        assertEquals(0, view.newPlayerOrderCallCount);
    }

    @Test
    void notifyNewOrder_afterPositionPhase_shouldPublishNewOrder() {
        startTwoPlayerGame();
        completePositionPhase();

        assertDoesNotThrow(() -> gameState.notifyNewOrder());

        assertAll(
                () -> assertEquals(1, view.newPlayerOrderCallCount),
                () -> assertNotNull(view.lastPlayerOrder),
                () -> assertFalse(view.lastPlayerOrder.isEmpty())
        );
    }

    @Test
    void notifyNewOrder_whenNoPlayersInBiddingTrail_shouldThrowGameException() {
        startTwoPlayerGame();

        gameState.notifyDisconnectedPlayer(p1, GamePhase.CHOOSE_CARD);
        gameState.notifyDisconnectedPlayer(p2, GamePhase.CHOOSE_CARD);

        GameException ex = assertThrows(GameException.class, () ->
                gameState.notifyNewOrder()
        );

        assertAll(
                () -> assertEquals("No players in bidding trail", ex.getMessage()),
                () -> assertEquals(ErrorType.NO_ACTION_ALLOWED, ex.getErrorType())
        );
    }

    // =========================
    // DISCONNECT / RECONNECT
    // =========================
    @Test
    void notifyDisconnectedPlayer_shouldNotifyView() {
        startTwoPlayerGame();

        assertDoesNotThrow(() ->
                gameState.notifyDisconnectedPlayer(p1, GamePhase.POSITION)
        );

        assertAll(
                () -> assertTrue(view.disconnectedCalled),
                () -> assertNotNull(view.lastDisconnectedTotem),
                () -> assertEquals(GamePhase.POSITION, view.lastDisconnectedPhase)
        );
    }

    @Test
    void notifyReconnection_shouldNotifyView() {
        startTwoPlayerGame();

        assertDoesNotThrow(() -> gameState.notifyReconnection(p1));
        assertTrue(view.reconnectedCalled);
    }

    @Test
    void notifyDisconnectedPlayer_thenNotifyNewOrder_withOnlyOneRemainingPlayer_shouldStillWork() {
        startTwoPlayerGame();

        gameState.notifySetPosition(p1, 1);
        gameState.notifySetPosition(p2, 2);
        gameState.notifyDisconnectedPlayer(p2, GamePhase.CHOOSE_CARD);

        assertDoesNotThrow(() -> gameState.notifyNewOrder());

        assertAll(
                () -> assertTrue(view.newPlayerOrderCallCount >= 1),
                () -> assertNotNull(view.lastPlayerOrder),
                () -> assertFalse(view.lastPlayerOrder.isEmpty())
        );
    }

    // =========================
    // END GAME
    // =========================
    @Test
    void notifyEndGame_shouldNotifyView() {
        startTwoPlayerGame();

        assertDoesNotThrow(() -> gameState.notifyEndGame());
        assertTrue(view.endGameCalled);
    }
}