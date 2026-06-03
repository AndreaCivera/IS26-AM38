package it.polimi.ingsw.am38.client.network.virtualmodel;

import it.polimi.ingsw.am38.DTO.*;
import it.polimi.ingsw.am38.model.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.model.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.model.card.CardId;

import java.util.ArrayList;
import java.util.List;

public class DTOVirtualMapper {
    private static GameStateDTO gameStateDTO;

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

    public static VirtualTotem convertTo(TotemDTO totemDTO) {
        if (totemDTO == null) {
            return null;
        }
        return new VirtualTotem(totemDTO.getColorType(), totemDTO.getPlayerName());
    }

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

    public static VirtualGameStateEndRound convertTo(GameStateEndRoundDTO gameStateEndRoundDTO) {
        return new VirtualGameStateEndRound(gameStateEndRoundDTO.newUpperRow(),gameStateEndRoundDTO.newBottomRow(),gameStateEndRoundDTO.playerPointDTOS());
    }
}
