package it.polimi.ingsw.am38.network.game.gamestate;

import it.polimi.ingsw.am38.DTO.*;
import it.polimi.ingsw.am38.database.GameResultEntry;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.model.API.IVirtualView;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.card.buildings.Building;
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
    private GameConfiguration config;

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
        public void updateChooseCard(TotemDTO t, List<CardDTO> c, Integer newFoodPoint, Integer newPrestigePoint) {
            chooseCardCalled = true;
        }

        @Override
        public void updateGameException(GameException e) {}

        @Override
        public void updatePlayerDisconnected(TotemDTO t, GamePhase gamePhase) {
            disconnectedCalled = true;
        }

        @Override
        public void updatePlayerReconnected(TotemDTO t) {
            reconnectedCalled = true;
        }

        @Override
        public void updateEventApplied(List<EventEffect> e, CardDTO c) {}

        @Override
        public void updateDatabaseScoring(List<GameResultEntry> scoringResults) {}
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

        config = new GameConfiguration(
                2,
                BigInteger.ONE,
                "game-test",
                List.of(p1, p2)
        );
    }

    private void startGame() {
        gameState.notifyStartGame(config);
    }

    /**
     * Posiziona i due player in modo coerente per passare alla fase chooseCard.
     * P1 posizione 1 -> in genere pesca 1 dalla bottom
     * P2 posizione 2 -> in genere pesca 1 dalla upper
     */
    private void completePositionPhase() {
        gameState.notifySetPosition(p1, 1);
        gameState.notifySetPosition(p2, 2);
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

    // =========================
    // START GAME
    // =========================
    @Test
    void notifyStartGame_shouldInitializePlayersAndNotifyView() {
        startGame();

        assertAll(
                () -> assertTrue(view.startGameCalled),
                () -> assertEquals(2, gameState.getPlayers().size()),
                () -> assertEquals("game-test", gameState.getGameName()),
                () -> assertNotNull(gameState.getCardOnBoard()),
                () -> assertNotNull(gameState.getBiddingTrail())
        );
    }

    @Test
    void notifyStartGame_shouldAssignInitialFoodCorrectly() {
        startGame();

        PlayerHand first = gameState.getPlayers().get(0);
        PlayerHand second = gameState.getPlayers().get(1);

        assertAll(
                () -> assertEquals(2, first.getScoringTable().getFoodPoints().getValue()),
                () -> assertEquals(3, second.getScoringTable().getFoodPoints().getValue())
        );
    }

    // =========================
    // POSITION PHASE
    // =========================
    @Test
    void notifySetPosition_validTurn_shouldWork() {
        startGame();

        assertDoesNotThrow(() -> gameState.notifySetPosition(p1, 1));
        assertTrue(view.setPositionCalled);
    }

    @Test
    void notifySetPosition_wrongTurn_shouldThrow() {
        startGame();

        GameException ex = assertThrows(GameException.class, () ->
                gameState.notifySetPosition(p2, 1)
        );

        assertEquals("Not your turn", ex.getMessage());
    }

    @Test
    void notifySetPosition_allPlayers_shouldFinishPositionPhase() {
        startGame();

        gameState.notifySetPosition(p1, 1);
        gameState.notifySetPosition(p2, 2);

        assertFalse(gameState.validRemainingPlayer());
    }

    // =========================
    // CHOOSE CARD PHASE
    // =========================
    @Test
    void notifyChooseCard_validTurn_shouldWorkAfterPositioning() {
        startGame();
        completePositionPhase();

        List<Characters> selected = pickOneBottomCharacter();

        assertDoesNotThrow(() ->
                gameState.notifyChooseCard(selected, new ArrayList<>(), p1)
        );

        assertTrue(view.chooseCardCalled);
    }

    @Test
    void notifyChooseCard_wrongCurrentPlayer_shouldThrow() {
        startGame();
        completePositionPhase();

        List<Characters> selected = pickOneUpperCharacter();

        GameException ex = assertThrows(GameException.class, () ->
                gameState.notifyChooseCard(selected, new ArrayList<>(), p2)
        );

        assertEquals("Not your turn", ex.getMessage());
    }

    @Test
    void notifyChooseCard_withoutPositioning_shouldThrow() {
        startGame();

        List<Characters> selected = pickOneBottomCharacter();

        assertThrows(GameException.class, () ->
                gameState.notifyChooseCard(selected, new ArrayList<>(), p1)
        );
    }

    @Test
    void notifyChooseCard_withNullLists_shouldThrow_ifActionRequiresCards() {
        startGame();
        completePositionPhase();

        GameException ex = assertThrows(GameException.class, () ->
                gameState.notifyChooseCard(null, null, p1)
        );

        assertEquals(ErrorType.NO_VALID_DRAWN_CARD, ex.getErrorType());
    }

    // =========================
    // EVENT / END ROUND
    // =========================
    @Test
    void notifyEventApplication_shouldNotThrow() {
        startGame();

        assertDoesNotThrow(() -> gameState.notifyEventApplication());
    }

    @Test
    void notifyEndRound_shouldNotifyView() {
        startGame();

        assertDoesNotThrow(() -> gameState.notifyEndRound());
        assertTrue(view.roundEndedCalled);
    }

    @Test
    void getCurrentRound_shouldReturnNonNull() {
        startGame();
        assertNotNull(gameState.getCurrentRound());
    }

    // =========================
    // DISCONNECT / RECONNECT
    // =========================
    @Test
    void notifyDisconnectedPlayer_shouldNotifyView() {
        startGame();

        assertDoesNotThrow(() -> gameState.notifyDisconnectedPlayer(p1));
        assertTrue(view.disconnectedCalled);
    }

    @Test
    void notifyReconnection_shouldNotifyView() {
        startGame();

        assertDoesNotThrow(() -> gameState.notifyReconnection(p1));
        assertTrue(view.reconnectedCalled);
    }

    @Test
    void notifyReconnection_shouldNotDuplicatePlayerInOrder() {
        startGame();

        gameState.notifyReconnection(p1);
        gameState.notifyReconnection(p1);

        long occurrences = gameState.getPlayers()
                .stream()
                .filter(ph -> ph.getTotem().equals(p1))
                .count();

        // i player reali non devono duplicarsi
        assertEquals(1, occurrences);
    }

    // =========================
    // END GAME
    // =========================
    @Test
    void notifyEndGame_shouldNotifyView() {
        startGame();

        assertDoesNotThrow(() -> gameState.notifyEndGame());
        assertTrue(view.endGameCalled);
    }

    @Test
    void notifyChooseCard_withNullBuildingInsideList_shouldThrowNotEnoughFoodGameException() {
        startGame();
        completePositionPhase();

        List<Building> invalidBuildings = new ArrayList<>();
        invalidBuildings.add(null);

        GameException ex = assertThrows(GameException.class, () ->
                gameState.notifyChooseCard(new ArrayList<>(), invalidBuildings, p1)
        );

        assertEquals("Not enough pecunia", ex.getMessage());
        assertEquals(ErrorType.NOT_ENOUGH_FOOD_FOR_BUILDING, ex.getErrorType());
    }

    @Test
    void notifyChooseCard_whenNoPlayersInBiddingTrail_shouldThrow() {
        startGame();

        // Completo la fase di posizionamento UNA SOLA VOLTA
        gameState.notifySetPosition(p1, 1);
        gameState.notifySetPosition(p2, 2);

        // Tolgo i player dal bidding trail
        gameState.notifyDisconnectedPlayer(p1);
        gameState.notifyDisconnectedPlayer(p2);

        GameException ex = assertThrows(GameException.class, () ->
                gameState.notifyChooseCard(new ArrayList<>(), new ArrayList<>(), p1)
        );

        assertEquals(ErrorType.NO_ACTION_ALLOWED, ex.getErrorType());
    }

}

