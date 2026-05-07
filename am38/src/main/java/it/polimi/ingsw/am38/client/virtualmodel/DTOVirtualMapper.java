package it.polimi.ingsw.am38.client.virtualmodel;

import it.polimi.ingsw.am38.DTO.GameStateDTO;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.utilities.CardId;
import it.polimi.ingsw.am38.DTO.BiddingTrailDTO;
import it.polimi.ingsw.am38.DTO.CardOnBoardDTO;
import it.polimi.ingsw.am38.DTO.TotemDTO;

import java.util.ArrayList;
import java.util.List;

public class DTOVirtualMapper {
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


    public static VirtualTotem convertTo(TotemDTO totemDTO){
        return new VirtualTotem(totemDTO.getColorType(), totemDTO.getPlayerName(), PlayerState.WAITING_FOR_PLAY);
    }

    public static VirtualGameState convertTo(GameStateDTO gameStateDTO){
        List<VirtualTotem> virtualTotems = new ArrayList<>();
        for(TotemDTO totemDTO : gameStateDTO.playerTurn()){
            virtualTotems.add(convertTo(totemDTO));
        }
        VirtualBiddingTrail virtualBiddingTrail = convertTo(gameStateDTO.biddingTrailDTO());
        VirtualCardOnBoard virtualCardOnBoard = conventTo(gameStateDTO.cardOnBoardDTO());
        return new VirtualGameState(gameStateDTO.gameName(),virtualTotems, virtualBiddingTrail, virtualCardOnBoard);
    }
}
