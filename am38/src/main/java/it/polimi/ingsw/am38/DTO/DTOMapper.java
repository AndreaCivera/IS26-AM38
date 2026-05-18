package it.polimi.ingsw.am38.DTO;

import it.polimi.ingsw.am38.board.biddingTrail.BiddingTrail;
import it.polimi.ingsw.am38.board.cardOnBoard.BottomRow;
import it.polimi.ingsw.am38.board.cardOnBoard.CardOnBoard;
import it.polimi.ingsw.am38.board.cardOnBoard.UpperRow;
import it.polimi.ingsw.am38.board.playerHand.*;
import it.polimi.ingsw.am38.card.Card;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.characters.CharacterType;
import it.polimi.ingsw.am38.card.characters.Characters;
import it.polimi.ingsw.am38.card.events.Event;
import it.polimi.ingsw.am38.network.game.gamestate.GameState;
import it.polimi.ingsw.am38.observers.endgame.scoringresults.ScoringResults;
import it.polimi.ingsw.am38.utilities.Invention;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class DTOMapper {
    public static CardDTO getDTO(Card card) {
        return new CardDTO(card.getCardId());
    }

    public static BiddingTrailDTO getDTO(BiddingTrail biddingTrail) {
        List<BiddingCellDTO> cells = biddingTrail.getBiddingCells().stream()
                .map(cell -> new BiddingCellDTO(
                        cell.getAction().getPosition(),
                        cell.getAction().getNumOfCardsFromUpperRow(),
                        cell.getAction().getNumOfCardsFromBottomRow(),
                        cell.getAction().getFoodGains().getValue(),
                        cell.isFree() ? null : new TotemDTO(cell.getTotem())
                ))
                .toList();
        return new BiddingTrailDTO(cells);
    }

    public static CardOnBoardDTO getDTO(CardOnBoard cardOnBoard) {
        BottomRow bottomRow = cardOnBoard.getBottomRow();
        List<CardDTO> bottomRowIDs = getRowDTO(bottomRow.getCharacters(), bottomRow.getEvents(), bottomRow.getBuildings());

        UpperRow upperRow = cardOnBoard.getUpperRow();
        List<CardDTO> upperRowIDs = getRowDTO(upperRow.getCharacters(), upperRow.getEvents(), upperRow.getBuildings());

        return new CardOnBoardDTO(
                new BottomRowDTO(bottomRowIDs),
                new UpperRowDTO(upperRowIDs),
                cardOnBoard.getPlayDeck().getCurrentEra(),
                cardOnBoard.getPlayDeck().size()
        );
    }

    public static PlayerHandDTO getDTO(PlayerHand playerHand) {
        ModifierTable modifierTable = playerHand.getModifierTable();
        ScoringTable scoringTable = playerHand.getScoringTable();

        Map<CharacterType, Integer> charactersByType =
                Arrays.stream(CharacterType.values())
                        .collect(Collectors.toMap(
                                Function.identity(),
                                scoringTable::getNumOfCharacters
                        ));

        Map<Invention, Integer> inventionsByType =
                Arrays.stream(Invention.values())
                        .collect(Collectors.toMap(
                                Function.identity(),
                                scoringTable::getNumOfInventions
                        ));

        ModifierDTO modifiers = new ModifierDTO(
                modifierTable.get(ModifierKey.EXTRACARD),
                modifierTable.get(ModifierKey.BUILDERDISCOUNT),
                modifierTable.get(ModifierKey.SHAMANSTARS)
        );
        return
                new PlayerHandDTO(
                        new TotemDTO(playerHand.getTotem()),
                        scoringTable.getFoodPoints().getValue(),
                        scoringTable.getPrestigePoints().getValue(),
                        scoringTable.getTotalCharacters(),
                        charactersByType,
                        inventionsByType,
                        modifierTable.get(ModifierKey.SHAMANSTARS),
                        modifierTable.get(ModifierKey.BUILDERDISCOUNT),
                        modifiers
                );
    }

    public static ScoringResultsDTO getDTO(ScoringResults scoringResults) {
        return
                new ScoringResultsDTO(
                        scoringResults.getWinners(),
                        scoringResults.getOrder()
                );
    }

    public static GameStateDTO getDTO(GameState gameState) {
        List<PlayerHandDTO> playerHandDTOS = new ArrayList<>();
        for (PlayerHand player : gameState.getPlayers()) {
            playerHandDTOS.add(getDTO(player));
        }

        CardOnBoardDTO cardOnBoardDTO = getDTO(gameState.getCardOnBoard());
        BiddingTrailDTO biddingTrailDTO = getDTO(gameState.getBiddingTrail());

        String gameName = gameState.getGameName();

        return new GameStateDTO(
                gameName,
                playerHandDTOS,
                cardOnBoardDTO,
                biddingTrailDTO
        );
    }

    private static List<PlayerPointDTO> getPointDTO(GameState gameState){
        List<PlayerPointDTO> playerPointDTOS = new ArrayList<>();
        for (PlayerHand player : gameState.getPlayers()) {
            playerPointDTOS.add(
                    new PlayerPointDTO(
                        new TotemDTO(player.getTotem()),
                        player.getScoringTable().getPrestigePoints().getValue(),
                        player.getScoringTable().getFoodPoints().getValue()
                    )
            );
        }
        return playerPointDTOS;
    }

    public static GameStateEndRoundDTO getEndRoundDTO(GameState gameState){
        List<PlayerPointDTO> playerPointDTOS = getPointDTO(gameState);
        BottomRow bottomRow = gameState.getCardOnBoard().getBottomRow();
        List<CardDTO> bottomRowIDs = getRowDTO(bottomRow.getCharacters(), bottomRow.getEvents(), bottomRow.getBuildings());
        UpperRow upperRow = gameState.getCardOnBoard().getUpperRow();
        List<CardDTO> upperRowIDs = getRowDTO(upperRow.getCharacters(), upperRow.getEvents(), upperRow.getBuildings());

        return new GameStateEndRoundDTO(
                upperRowIDs,
                bottomRowIDs,
                playerPointDTOS
        );
    }

    private static List<CardDTO> getRowDTO(List<Characters> characters, List<Event> events, List<Building> buildings) {
        List<Card> cards = new ArrayList<>();
        cards.addAll(characters);
        cards.addAll(events);
        cards.addAll(buildings);

        return cards.stream()
                .map(card -> new CardDTO(card.getCardId()))
                .toList();
    }
}
