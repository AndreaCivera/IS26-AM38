package it.polimi.ingsw.am38.client.view.gui.boardGame.testing;

import it.polimi.ingsw.am38.client.network.virtualmodel.*;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.model.board.playerHand.PrestigePoint;
import it.polimi.ingsw.am38.model.card.CardId;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class MockGameStateFactory {

    public static VirtualGameState create() {

        VirtualGameState state = new VirtualGameState();

        state.setGameName("Mock Game");

        // ======================
        // ✅ UPPER ROW
        // ======================
        VirtualUpperRow upper = new VirtualUpperRow(
                List.of(
                        CardId.BUILDING_E1_EXTRA_FOOD_ONDRAW_COST_3_PRESTIGE_3
                ),
                List.of(
                        CardId.EVENT_E1_CAVE_PAINTING_ARTIST_0_MALUS_2_BONUS_1
                ),
                List.of(
                        CardId.ARTIST_E1_MAN,
                        CardId.HUNTER_E1_NO_BONUS_MAN
                )
        );

        // ======================
        // ✅ BOTTOM ROW
        // ======================
        VirtualBottomRow bottom = new VirtualBottomRow(
                List.of(
                        CardId.BUILDING_E2_DOUBLE_BUILDER_ENDGAME_COST_6_PRESTIGE_4
                ),
                List.of(
                        CardId.EVENT_E2_HUNTING_FOOD_1_PRESTIGE_2
                ),
                List.of(
                        CardId.PICKER_E1_MAN,
                        CardId.SHAMAN_E1_STAR_1
                )
        );


        state.getPlayerHands().addAll(createPlayers());

        // ======================
        // ✅ BOARD
        // ======================
        int totalCards =
                upper.getBuildings().size()
                        + upper.getEvents().size()
                        + upper.getCharacters().size()
                        + bottom.getBuildings().size()
                        + bottom.getEvents().size()
                        + bottom.getCharacters().size();

        VirtualCardOnBoard board = new VirtualCardOnBoard(
                upper,
                bottom,
                1,
                totalCards
        );

        state.setCardOnBoard(board);

        // ======================
        // ✅ BIDDING TRAIL
        // ======================
        state.setBiddingTrail(createTrail());

        return state;
    }

    // ======================
    // ✅ TRAIL BASE
    // ======================
    private static VirtualBiddingTrail createTrail() {

        List<VirtualBiddingCell> cells = new ArrayList<>();

        for (int i = 0; i < 6; i++) {
            cells.add(new VirtualBiddingCell(
                    i,
                    i % 2,
                    (i + 1) % 2,
                    i,
                    null
            ));
        }

        return new VirtualBiddingTrail(cells);
    }

    // ======================
    // ✅ VERSIONE CON TOTEM
    // ======================
    public static VirtualGameState createWithTotems() {

        VirtualGameState state = create();

        VirtualTotem t1 = new VirtualTotem(ColorType.WHITE,"Mario");
        VirtualTotem t2 = new VirtualTotem(ColorType.BLACK,"Luigi");

        List<VirtualBiddingCell> cells = new ArrayList<>();

        cells.add(new VirtualBiddingCell(0, 1, 0, 1, null));
        cells.add(new VirtualBiddingCell(1, 2, 1, 2, t1));
        cells.add(new VirtualBiddingCell(2, 1, 1, 3, t2));
        cells.add(new VirtualBiddingCell(3, 0, 1, 0, null));
        cells.add(new VirtualBiddingCell(4, 2, 0, 2, null));
        cells.add(new VirtualBiddingCell(5, 1, 1, 1, null));

        state.setBiddingTrail(new VirtualBiddingTrail(cells));

        return state;
    }

    private static List<VirtualPlayerHand> createPlayers() {

        List<VirtualPlayerHand> players = new ArrayList<>();

        // ======================
        // ✅ PLAYER 1
        // ======================
        VirtualTotem t1 = new VirtualTotem(ColorType.WHITE, "Mario");

        VirtualScoringTable s1 = new VirtualScoringTable(
                new FoodPoint(5),
                new PrestigePoint(10),
                new HashMap<>(),
                new HashMap<>()
        );

        VirtualPlayerHand p1 = new VirtualPlayerHand(t1, s1);


        p1.addAllCards(List.of(
                CardId.HUNTER_E1_NO_BONUS_MAN,
                CardId.ARTIST_E1_MAN,
                CardId.SHAMAN_E1_STAR_1,
                CardId.ARTIST_E1_MAN,
                CardId.SHAMAN_E1_STAR_1,
                CardId.ARTIST_E1_MAN,
                CardId.SHAMAN_E1_STAR_1,
                CardId.ARTIST_E1_MAN,
                CardId.SHAMAN_E1_STAR_1,
                CardId.ARTIST_E1_MAN,
                CardId.SHAMAN_E1_STAR_1
        ));


        players.add(p1);

        // ======================
        // ✅ PLAYER 2
        // ======================
        VirtualTotem t2 = new VirtualTotem(ColorType.BLACK, "Luigi");

        VirtualScoringTable s2 = new VirtualScoringTable(
                new FoodPoint(3),
                new PrestigePoint(7),
                new HashMap<>(),
                new HashMap<>()
        );

        VirtualPlayerHand p2 = new VirtualPlayerHand(t2, s2);

        p2.addAllCards(List.of(
                CardId.PICKER_E1_MAN,
                CardId.SHAMAN_E1_STAR_1,
                CardId.HUNTER_E1_NO_BONUS_MAN
        ));

        players.add(p2);

        return players;
    }
}