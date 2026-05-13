package it.polimi.ingsw.am38.DTO;

import it.polimi.ingsw.am38.board.biddingTrail.BiddingTrail;
import it.polimi.ingsw.am38.board.cardOnBoard.BottomRow;
import it.polimi.ingsw.am38.board.cardOnBoard.CardOnBoard;
import it.polimi.ingsw.am38.board.cardOnBoard.UpperRow;
import it.polimi.ingsw.am38.board.playerHand.*;
import it.polimi.ingsw.am38.card.Card;
import it.polimi.ingsw.am38.card.characters.CharacterType;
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
    public static CardDTO getDTO(Card card){
        return new CardDTO( card.getCardId());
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
        List<Card> cards1 = new ArrayList<>();
        cards1.addAll(bottomRow.getCharacters());
        cards1.addAll(bottomRow.getEvents());
        cards1.addAll(bottomRow.getBuildings());

        List<CardDTO> bottomRowIDs =
                cards1.stream()
                        .map(card ->
                            new CardDTO(card.getCardId()))
                        .toList();

        UpperRow upperRow = cardOnBoard.getUpperRow();
        List<Card> cards2 = new ArrayList<>();
        cards2.addAll(upperRow.getCharacters());
        cards2.addAll(upperRow.getEvents());
        cards2.addAll(upperRow.getBuildings());

        List<CardDTO> upperRowIDs =
                cards2.stream()
                        .map(card ->
                                new CardDTO(card.getCardId()))
                        .toList();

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
                        getDTO(scoringTable.getFoodPoints()),
                        getDTO(scoringTable.getPrestigePoints()),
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
        for(PlayerHand player : gameState.getPlayers()){
            playerHandDTOS.add(getDTO(player));
        }

        CardOnBoardDTO cardOnBoardDTO = getDTO(gameState.getCardOnBoard());
        BiddingTrailDTO biddingTrailDTO = getDTO(gameState.getBiddingTrail());

        List<TotemDTO> totemDTOS = new ArrayList<>();
        for(Totem totem: gameState.getPlayerOrder()){
            totemDTOS.add(new  TotemDTO(totem));
        }

        String gameName = gameState.getGameName();

        return new GameStateDTO(
                gameName,
                playerHandDTOS,
                cardOnBoardDTO,
                biddingTrailDTO,
                totemDTOS
        );
    }

    public static FoodPointDTO getDTO(FoodPoint foodPoint) {
        return new FoodPointDTO(foodPoint.getValue());
    }

    public static PrestigePointDTO getDTO(PrestigePoint prestigePoint) {
        return new PrestigePointDTO(prestigePoint.getValue());
    }

}
