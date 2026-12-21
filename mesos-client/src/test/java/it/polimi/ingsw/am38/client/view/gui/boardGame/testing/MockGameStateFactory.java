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
                        CardId.BUILDING_E1_EXTRA_FOOD_ONDRAW_COST_3_PRESTIGE_3,
                        CardId.BUILDING_E1_ARTIST_COUNTER_STARVATION_COST_5_PRESTIGE_3,
                        CardId.BUILDING_E1_ARTIST_COUNTER_STARVATION_COST_5_PRESTIGE_3,
                        CardId.BUILDING_E1_ARTIST_COUNTER_STARVATION_COST_5_PRESTIGE_3,
                        CardId.BUILDING_E3_SHAMAN_ENDGAME_COST_7_PRESTIGE_4
                ),
                List.of(
                        CardId.EVENT_E1_CAVE_PAINTING_ARTIST_0_MALUS_2_BONUS_1,
                        CardId.EVENT_E3_STARVATION_FINAL_FOOD_1_PRESTIGE_3
                ),
                List.of(
                        CardId.ARTIST_E1_MAN,
                        CardId.HUNTER_E1_NO_BONUS_MAN,
                        CardId.BUILDER_E2_FOOD_MINUS_1_PRESTIGE_4,
                        CardId.BUILDING_E3_PICKER_ENDGAME_COST_7_PRESTIGE_6,
                        CardId.BUILDER_E2_FOOD_MINUS_1_PRESTIGE_4,
                        CardId.BUILDER_E2_FOOD_MINUS_1_PRESTIGE_4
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
        return createWithTotems(2);
    }

    private static List<VirtualPlayerHand> createPlayers() {
        return createPlayers(2);
    }

    public static VirtualPlayerHand createPlayer(
            String name,
            ColorType color,
            int food,
            int prestige
    ) {
        VirtualTotem totem = new VirtualTotem(color, name);

        VirtualScoringTable scoringTable = new VirtualScoringTable(
                new FoodPoint(food),
                new PrestigePoint(prestige),
                new HashMap<>(),
                new HashMap<>()
        );

        VirtualPlayerHand player = new VirtualPlayerHand(totem, scoringTable);

        player.addAllCards(List.of(
                CardId.HUNTER_E1_NO_BONUS_MAN,
                CardId.ARTIST_E1_MAN,
                CardId.SHAMAN_E1_STAR_1
        ));

        return player;
    }

    public static List<VirtualPlayerHand> createPlayers(int playerCount) {

        List<VirtualPlayerHand> players = new ArrayList<>();

        playerCount = Math.max(2, Math.min(playerCount, 5));

        ColorType[] colors = {
                ColorType.WHITE,
                ColorType.BLACK,
                ColorType.ORANGE,
                ColorType.CYAN,
                ColorType.YELLOW
        };

        String[] names = {
                "Mario",
                "Luigi",
                "Peach",
                "Toad",
                "Yoshi"
        };

        for (int i = 0; i < playerCount; i++) {
            players.add(createPlayer(
                    names[i],
                    colors[i],
                    5 - i,
                    10 - i
            ));
        }

        return players;
    }

    public static VirtualGameState createWithTotems(int playerCount) {

        VirtualGameState state = create();

        state.getPlayerHands().clear();
        state.getPlayerHands().addAll(createPlayers(playerCount));

        VirtualTotem t1 = new VirtualTotem(ColorType.WHITE, "Mario");
        VirtualTotem t2 = new VirtualTotem(ColorType.BLACK, "Luigi");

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


}