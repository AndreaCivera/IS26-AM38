package it.polimi.ingsw.am38.DTO;

import it.polimi.ingsw.am38.model.API.IVirtualView;
import it.polimi.ingsw.am38.model.board.biddingTrail.*;
import it.polimi.ingsw.am38.model.board.cardOnBoard.CardOnBoard;
import it.polimi.ingsw.am38.model.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.model.card.CardId;
import it.polimi.ingsw.am38.model.card.characters.Hunter;
import it.polimi.ingsw.am38.model.card.events.Hunting;
import it.polimi.ingsw.am38.model.board.playerHand.*;
import it.polimi.ingsw.am38.model.gamestate.GameState;
import it.polimi.ingsw.am38.model.observers.endgame.scoringresults.ScoringResults;
import it.polimi.ingsw.am38.model.turnmachine.GameConfiguration;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DTOMapperTest {

    @Test
    void getDTO_card_shouldReturnCorrectDTO() {
        Hunter hunter = new Hunter(2, false, CardId.TEST_UNIT);

        CardDTO dto = DTOMapper.getDTO(hunter);

        assertNotNull(dto);
        assertEquals(CardId.TEST_UNIT, dto.Id());
    }

    @Test
    void getDTO_cardOnBoard_shouldMapRowsCorrectly() {
        CardOnBoard board = new CardOnBoard();

        Hunter c1 = new Hunter(2, false, CardId.TEST_UNIT);
        Hunting e1 = new Hunting(2, 3, 1, CardId.TEST_UNIT);

        board.getUpperRow().addCard(c1);
        board.getBottomRow().addCard(e1);

        CardOnBoardDTO dto = DTOMapper.getDTO(board);

        assertAll(
                () -> assertNotNull(dto),
                () -> assertEquals(1, dto.upperRowFromUpperRow().cardFromUpperRow().size()),
                () -> assertEquals(1, dto.bottomRowFromBottomRow().cardFromBottomRow().size()),
                () -> assertEquals(CardId.TEST_UNIT, dto.upperRowFromUpperRow().cardFromUpperRow().get(0).Id()),
                () -> assertEquals(CardId.TEST_UNIT, dto.bottomRowFromBottomRow().cardFromBottomRow().get(0).Id())
        );
    }

    @Test
    void getDTO_biddingTrail_shouldMapCells() {
        Action action = new Action(1, 2, 1);
        BiddingCell cell = new BiddingCell(action);

        BiddingTrail trail = new BiddingTrail();

        BiddingTrailDTO dto = DTOMapper.getDTO(trail);

        assertAll(
                () -> assertNotNull(dto),
                () -> assertEquals(1, dto.biddingCells().size()),
                () -> assertEquals(1, dto.biddingCells().get(0).position()),
                () -> assertEquals(2, dto.biddingCells().get(0).numOfCardsFromUpperRow()),
                () -> assertEquals(1, dto.biddingCells().get(0).numOfCardFromBottomRow())
        );
    }

    @Test
    void getDTO_playerHand_shouldMapScoringAndModifiers() {
        PlayerHand player = new PlayerHand(new Totem("AAAAAAAAAAAA", ColorType.BLACK));

        PlayerHandDTO dto = DTOMapper.getDTO(player);

        assertAll(
                () -> assertNotNull(dto),
                () -> assertNotNull(dto.modifiers()),
                () -> assertNotNull(dto.charactersByType()),
                () -> assertNotNull(dto.inventionsByType())
        );
    }

    @Test
    void getDTO_gameState_shouldMapAllFieldsCorrectly() {
        IVirtualView view = Mockito.mock(IVirtualView.class);
        GameState gameState = new GameState(view);

        GameConfiguration config =
                new GameConfiguration(2, BigInteger.ONE, "testGame", null);

        gameState.notifyStartGame(config);

        GameStateDTO dto = DTOMapper.getDTO(gameState);

        assertAll(
                () -> assertNotNull(dto),
                () -> assertEquals("testGame", dto.gameName()),

                // players
                () -> assertNotNull(dto.playerHandDTO()),
                () -> assertEquals(2, dto.playerHandDTO().size()),

                // board
                () -> assertNotNull(dto.cardOnBoardDTO()),

                // bidding trail
                () -> assertNotNull(dto.biddingTrailDTO())
        );
    }

    @Test
    void getDTO_gameState_shouldReflectPlayersCorrectly() {
        IVirtualView view = Mockito.mock(IVirtualView.class);
        GameState gameState = new GameState(view);

        GameConfiguration config =
                new GameConfiguration(3, BigInteger.ONE, "gameX", null);

        gameState.notifyStartGame(config);

        GameStateDTO dto = DTOMapper.getDTO(gameState);

        assertAll(
                () -> assertEquals(3, dto.playerHandDTO().size()),
                () -> assertEquals(gameState.getPlayers().size(), dto.playerHandDTO().size())
        );
    }

    @Test
    void getDTO_gameState_withNoPlayers_shouldReturnEmptyList() {
        IVirtualView view = Mockito.mock(IVirtualView.class);
        GameState gameState = new GameState(view);

        GameStateDTO dto = DTOMapper.getDTO(gameState);

        assertAll(
                () -> assertNotNull(dto.playerHandDTO()),
                () -> assertTrue(dto.playerHandDTO().isEmpty())
        );
    }

    @Test
    void getDTO_scoringResults_shouldMapWinnersAndOrder() {
        IVirtualView view = Mockito.mock(IVirtualView.class);
        GameState gameState = new GameState(view);
        ScoringResults scoringResults = new ScoringResults(List.of());

        ScoringResultsDTO dto = DTOMapper.getDTO(scoringResults, gameState);

        assertAll(
                () -> assertNotNull(dto),
                () -> assertNotNull(dto.winners()),
                () -> assertNotNull(dto.order()),
                () -> assertNotNull(dto.playerPointDTOS())
        );
    }

    @Test
    void getEndRoundDTO_shouldContainRowsAndPoints() {
        IVirtualView view = Mockito.mock(IVirtualView.class);
        GameState gameState = new GameState(view);

        GameStateEndRoundDTO dto = DTOMapper.getEndRoundDTO(gameState);

        assertAll(
                () -> assertNotNull(dto.newUpperRow()),
                () -> assertNotNull(dto.newBottomRow()),
                () -> assertNotNull(dto.playerPointDTOS())
        );
    }

    @Test
    void getDTO_cardOnBoard_shouldReturnEmptyListsWhenBoardIsEmpty() {
        CardOnBoard board = new CardOnBoard();

        CardOnBoardDTO dto = DTOMapper.getDTO(board);

        assertAll(
                () -> assertTrue(dto.upperRowFromUpperRow().cardFromUpperRow().isEmpty()),
                () -> assertTrue(dto.bottomRowFromBottomRow().cardFromBottomRow().isEmpty())
        );
    }

    @Test
    void getDTO_playerHand_shouldHaveAllCharacterTypesMapped() {
        PlayerHand player = new PlayerHand(new Totem("AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA", ColorType.WHITE));

        PlayerHandDTO dto = DTOMapper.getDTO(player);

        Map<?, Integer> map = dto.charactersByType();

        assertFalse(map.isEmpty());
    }
}