package it.polimi.ingsw.am38.client.network.virtualmodel;

import it.polimi.ingsw.am38.DTO.*;
import it.polimi.ingsw.am38.model.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.model.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.model.card.CardId;

import java.util.ArrayList;
import java.util.List;

/**
 * Utility class used to convert DTO objects into virtual model objects.
 * <p>
 * This mapper transforms server-side data transfer objects into client-side
 * virtual representations used by the client view layer.
 */
public class DTOVirtualMapper {
    /**
     * Last game state DTO converted by this mapper.
     */
    private static GameStateDTO gameStateDTO;

    /**
     * Converts a card board DTO into a virtual card board.
     * <p>
     * Cards from both the bottom row and the upper row are grouped by type:
     * buildings, events and characters.
     *
     * @param cardOnBoardDTO the card board DTO to convert
     * @return the corresponding virtual card board
     */
    public static VirtualCardOnBoard conventTo(CardOnBoardDTO cardOnBoardDTO){
        List<CardId> buildings = new ArrayList<>();
        List<CardId> characters = new ArrayList<>();
        List<CardId> events = new ArrayList<>();


        cardOnBoardDTO.bottomRowFromBottomRow()
                .cardFromBottomRow()
                .forEach(card -> {
                    if (CardId.isBuilding(card.Id())) {
                        buildings.add(card.Id());
                    } else if (CardId.isEvent(card.Id())) {
                        events.add(card.Id());
                    } else if (CardId.isCharacter(card.Id())) {
                        characters.add(card.Id());
                    }
                });

        VirtualBottomRow virtualBottomRow = new VirtualBottomRow(buildings, events, characters);

        List<CardId> buildings2 = new ArrayList<>();
        List<CardId> characters2 = new ArrayList<>();
        List<CardId> event2 = new ArrayList<>();


        cardOnBoardDTO.upperRowFromUpperRow()
                .cardFromUpperRow()
                .forEach(card -> {
                    if (CardId.isBuilding(card.Id())) {
                        buildings2.add(card.Id());
                    } else if (CardId.isEvent(card.Id())) {
                        event2.add(card.Id());
                    } else if (CardId.isCharacter(card.Id())) {
                        characters2.add(card.Id());
                    }
                });

        VirtualUpperRow virtualUpperRow = new VirtualUpperRow(buildings2, event2, characters2);

        return new VirtualCardOnBoard(virtualUpperRow, virtualBottomRow, cardOnBoardDTO.era(), cardOnBoardDTO.numOfCard());
    }


    /**
     * Converts a bidding trail DTO into a virtual bidding trail.
     *
     * @param biddingTrailDTO the bidding trail DTO to convert
     * @return the corresponding virtual bidding trail
     */
    public static VirtualBiddingTrail convertTo(BiddingTrailDTO biddingTrailDTO) {
        List<VirtualBiddingCell> cells = new ArrayList<>();

        biddingTrailDTO.biddingCells().forEach(cellDTO -> {
            VirtualTotem totem = convertTo(cellDTO.totem());

            VirtualBiddingCell cell = new VirtualBiddingCell(
                    cellDTO.position(),
                    cellDTO.numOfCardsFromUpperRow(),
                    cellDTO.numOfCardFromBottomRow(),
                    cellDTO.foodGains(),
                    totem
            );

            cells.add(cell);
        });

        return new VirtualBiddingTrail(cells);
    }

    /**
     * Converts a totem DTO into a virtual totem.
     *
     * @param totemDTO the totem DTO to convert
     * @return the corresponding virtual totem, or {@code null} if {@code totemDTO} is {@code null}
     */
    public static VirtualTotem convertTo(TotemDTO totemDTO) {
        if (totemDTO == null) {
            return null;
        }
        return new VirtualTotem(totemDTO.getColorType(), totemDTO.getPlayerName());
    }

    /**
     * Converts a complete game state DTO into a virtual game state.
     *
     * @param gameStateDTO the game state DTO to convert
     * @return the corresponding virtual game state
     */
    public static VirtualGameState convertTo(GameStateDTO gameStateDTO){
        DTOVirtualMapper.gameStateDTO = gameStateDTO;
        List<VirtualPlayerHand>  playerHands = new ArrayList<>();
        for(PlayerHandDTO playerHandDTO: gameStateDTO.playerHandDTO()){
            playerHands.add(convertTo(playerHandDTO));
        }
        return new VirtualGameState(gameStateDTO.gameName(),
                playerHands,
                convertTo(gameStateDTO.biddingTrailDTO()),
                conventTo(gameStateDTO.cardOnBoardDTO()));
    }

    /**
     * Converts a player hand DTO into a virtual player hand.
     *
     * @param playerHandDTO the player hand DTO to convert
     * @return the corresponding virtual player hand
     */
    public static VirtualPlayerHand convertTo(PlayerHandDTO playerHandDTO){
        return new VirtualPlayerHand(
                convertTo(playerHandDTO.totem()),
                new VirtualScoringTable(
                        new FoodPoint(playerHandDTO.foodPoints()),
                        new PrestigePoint(playerHandDTO.prestigePoints()),
                        playerHandDTO.charactersByType(),
                        playerHandDTO.inventionsByType()
                )
        );
    }

    /**
     * Converts an end-round game state DTO into a virtual end-round game state.
     *
     * @param gameStateEndRoundDTO the end-round game state DTO to convert
     * @return the corresponding virtual end-round game state
     */
    public static VirtualGameStateEndRound convertTo(GameStateEndRoundDTO gameStateEndRoundDTO) {
        return new VirtualGameStateEndRound(gameStateEndRoundDTO.newUpperRow(),gameStateEndRoundDTO.newBottomRow(),gameStateEndRoundDTO.playerPointDTOS());
    }

    public static List<VirtualPlayerTurn>  convertTo(List<PlayerTurnDTO> playerTurnDTOS) {
        List<VirtualPlayerTurn> virtualPlayerTurns = new ArrayList<>();
        for(PlayerTurnDTO playerTurnDTO: playerTurnDTOS){
            virtualPlayerTurns.add(new VirtualPlayerTurn(convertTo(playerTurnDTO.totem()), playerTurnDTO.turnType()));
        }

        return virtualPlayerTurns;
    }
}