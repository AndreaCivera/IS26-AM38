package it.polimi.ingsw.am38.client.virtualmodel;

import it.polimi.ingsw.am38.DTO.*;
import it.polimi.ingsw.am38.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.utilities.CardId;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
        return new VirtualTotem(totemDTO.getColorType(), totemDTO.getPlayerName());
    }

    public static VirtualGameState convertTo(GameStateDTO gameStateDTO){
        DTOVirtualMapper.gameStateDTO = gameStateDTO;
        return new VirtualGameState(gameStateDTO.gameName(),
                convertTo(gameStateDTO.biddingTrailDTO()),
                conventTo(gameStateDTO.cardOnBoardDTO()));
    }

    public static StartGameVirtualGameState convertToStartGame(GameStateDTO gameStateDTO){
        List<VirtualTotem> virtualTotems = new ArrayList<>();
        for (TotemDTO totemDTO : gameStateDTO.playerHandDTO().stream().map(PlayerHandDTO::totem).toList()) {
            VirtualTotem vt = convertTo(totemDTO);
            virtualTotems.add(vt);
            System.out.println("playerTurn -> " + vt.getPlayerName());
        }

        // TODO sistemare codice
        VirtualBiddingTrail virtualBiddingTrail = convertTo(gameStateDTO.biddingTrailDTO());
        VirtualCardOnBoard virtualCardOnBoard = conventTo(gameStateDTO.cardOnBoardDTO());

        List<VirtualPlayerHand> virtualPlayerHands = new ArrayList<>();
        for (PlayerHandDTO playerHandDTO : gameStateDTO.playerHandDTO()) {
            VirtualPlayerHand vph = convertTo(playerHandDTO);
            virtualPlayerHands.add(vph);
            System.out.println("playerHandDTO -> " + vph.getTotem());
        }

        Map<VirtualTotem, VirtualPlayerHand> handMap = new HashMap<>();
        for (VirtualPlayerHand vph : virtualPlayerHands) {
            handMap.put(vph.getTotem(), vph);
        }

        Map<VirtualTotem, VirtualScoringTable> map = new HashMap<>();

        for (VirtualTotem virtualTotem : virtualTotems) {
            VirtualPlayerHand playerHand = handMap.get(virtualTotem);
            if (playerHand == null) {
                System.out.println("❌ BUG: mismatch tra playerTurn e playerHandDTO");
                System.out.println("Totem non trovato: " + virtualTotem);

                System.out.println("---- playerTurn ----");
                virtualTotems.forEach(System.out::println);

                System.out.println("---- playerHandDTO ----");
                virtualPlayerHands.forEach(p -> System.out.println(p.getTotem()));

                throw new IllegalStateException(
                        "Mismatch tra playerTurn e playerHandDTO per totem: " + virtualTotem
                );
            }

            map.put(virtualTotem, playerHand.getScoringTable());
        }

        System.out.println("---- virtualPlayerHands ----");
        return new StartGameVirtualGameState(map, virtualBiddingTrail, virtualCardOnBoard);
    }

    public static VirtualModifierTable convertTo(ModifierDTO modifierDTO) {
        return new VirtualModifierTable(
                modifierDTO.extraCard(),
                modifierDTO.builderDiscount(),
                modifierDTO.shamanStars()
        );
    }

    public static VirtualPlayerHand convertTo(PlayerHandDTO playerHandDTO){
        return new VirtualPlayerHand(
                convertTo(playerHandDTO.totem()),
                new VirtualScoringTable(
                        convertTo(playerHandDTO.modifiers()),
                        new FoodPoint(playerHandDTO.foodPoints()),
                        new PrestigePoint(playerHandDTO.prestigePoints()),
                        playerHandDTO.charactersByType(),
                        playerHandDTO.inventionsByType(),
                        playerHandDTO.buildingDiscountPoints()
                        )
        );
    }

    public static VirtualScoringTable convertTo(ScoringTableDTO scoringTableDTO) {

        return new VirtualScoringTable(
                convertTo(scoringTableDTO.modifiers()),
                scoringTableDTO.foodPoints(),
                scoringTableDTO.prestigePoints(),
                scoringTableDTO.numOfCharacters(),
                scoringTableDTO.numOfInventions(),
                scoringTableDTO.buildingDiscountPoints()
        );
    }
}
