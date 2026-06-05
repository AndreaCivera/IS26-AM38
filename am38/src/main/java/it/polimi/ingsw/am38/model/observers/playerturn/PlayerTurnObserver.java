package it.polimi.ingsw.am38.model.observers.playerturn;

import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.exceptions.NoValidActionException;
import it.polimi.ingsw.am38.model.board.biddingTrail.Action;
import it.polimi.ingsw.am38.model.board.biddingTrail.BiddingTrail;
import it.polimi.ingsw.am38.model.board.biddingTrail.OrderPath;
import it.polimi.ingsw.am38.model.board.biddingTrail.OrderPathCell;
import it.polimi.ingsw.am38.model.board.cardOnBoard.CardOnBoard;
import it.polimi.ingsw.am38.model.board.playerHand.*;
import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.buildings.ondraw.BuildingOnDrawEffect;
import it.polimi.ingsw.am38.model.card.characters.Characters;
import it.polimi.ingsw.am38.model.card.characters.Invention;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.ErrorType;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;

public class PlayerTurnObserver {

    private final List<BuildingOnDrawEffect> buildingsOnDrawEffect;
    private final List<PlayerHand> playerHands;
    private final IBuildingOnPlayVisitor visitor;

    private IBiddingTrailListeningToPlayerTurn biddingTrail;
    private ICardOnBoardListeningToPlayerTurn cardOnBoard;

    public PlayerTurnObserver(IBuildingOnPlayVisitor visitor) {
        this.visitor = visitor;
        this.buildingsOnDrawEffect = new ArrayList<>();
        this.playerHands = new ArrayList<>();
    }

    public void addBiddingTrailAsListener(BiddingTrail biddingTrail) {
        this.biddingTrail = biddingTrail;
    }

    public void addPlayerAsListener(PlayerHand playerHand) {
        this.playerHands.add(playerHand);
    }

    public void addCardOnBoardAsListener(CardOnBoard cardOnBoard) {
        this.cardOnBoard = cardOnBoard;
    }

<<<<<<< Updated upstream
    public void addBuildingAsListener(BuildingOnDrawEffect buildingOnDrawEffect) {
        buildingsOnDrawEffect.add(buildingOnDrawEffect);
=======
    private boolean validateFoodBuildingRequirement(List<Building> selectedBuildings, PlayerHand player) {
        if (selectedBuildings == null || selectedBuildings.isEmpty()) {
            return true;
        }

        for (Building building : selectedBuildings) {
            if (building == null) {
                return false;
            }

            System.out.println(building.getRequiredFood().getValue());
            System.out.println(player.getScoringTable().getFoodPoints().getValue());
            if (building.getRequiredFood().getValue() > player.getScoringTable().getFoodPoints().getValue()
                    + player.getModifierTable().get(ModifierKey.BUILDERDISCOUNT)) {
                return false;
            }
        }
        return true;
>>>>>>> Stashed changes
    }

    public void applyPlayerTurn(List<Characters> selectedCharacters,
                                List<Building> selectedBuildings,
                                Totem totem) {

        selectedCharacters = normalizeCharacters(selectedCharacters);
        selectedBuildings = normalizeBuildings(selectedBuildings);

        Action action = getActionOrThrow(totem);
        PlayerHand player = getPlayerHandOrThrow(totem);

        if (action.getFoodGains().getValue() > 0) {
            applyFoodAction(action, selectedCharacters, selectedBuildings, player, totem);
            applyOrderPathReturn(player);
            return;
        }

        validateSelectedBuildings(selectedBuildings, player, totem);
        drawSelectedCards(action, selectedCharacters, selectedBuildings, player, totem);
        applyOrderPathReturn(player);
    }

    public void applyExtraCardTurn(List<Characters> selectedCharacters,
                                   List<Building> selectedBuildings,
                                   Totem totem) {

        selectedCharacters = normalizeCharacters(selectedCharacters);
        selectedBuildings = normalizeBuildings(selectedBuildings);

        PlayerHand player = getPlayerHandOrThrow(totem);

        validateSelectedBuildings(selectedBuildings, player, totem);

        Action extraCardAction = new Action(-1, 0, 1);
        drawSelectedCards(extraCardAction, selectedCharacters, selectedBuildings, player, totem);
    }

    private List<Characters> normalizeCharacters(List<Characters> selectedCharacters) {
        return selectedCharacters == null ? new ArrayList<>() : selectedCharacters;
    }

    private List<Building> normalizeBuildings(List<Building> selectedBuildings) {
        return selectedBuildings == null ? new ArrayList<>() : selectedBuildings;
    }

    private Action getActionOrThrow(Totem totem) {
        try {
            return biddingTrail.getAction(totem);
        } catch (IllegalArgumentException e) {
            throw new GameException(
                    "Totem must be placed on the bidding trail before choosing cards",
                    ErrorType.NO_ACTION_ALLOWED,
                    totem
            );
        }
    }

    private PlayerHand getPlayerHandOrThrow(Totem totem) {
        return playerHands.stream()
                .filter(playerHand -> totem.equals(playerHand.getTotem()))
                .findFirst()
                .orElseThrow(() -> new GameException(
                        "Totem not found",
                        ErrorType.NO_CURRENT_PLAYER,
                        totem
                ));
    }

    private void applyFoodAction(Action action,
                                 List<Characters> selectedCharacters,
                                 List<Building> selectedBuildings,
                                 PlayerHand player,
                                 Totem totem) {

        if (!selectedCharacters.isEmpty() || !selectedBuildings.isEmpty()) {
            throw new GameException(
                    "This action does not allow drawing cards",
                    ErrorType.NO_VALID_DRAWN_CARD,
                    totem
            );
        }

        player.getScoringTable().addFoodPoints(action.getFoodGains());
    }

    private void validateSelectedBuildings(List<Building> selectedBuildings,
                                           PlayerHand player,
                                           Totem totem) {

        if (!hasEnoughFoodForSelectedBuildings(selectedBuildings, player)) {
            throw new GameException(
                    "Not enough food for selected building",
                    ErrorType.NOT_ENOUGH_FOOD_FOR_BUILDING,
                    totem
            );
        }
    }

    private boolean hasEnoughFoodForSelectedBuildings(List<Building> selectedBuildings,
                                                      PlayerHand player) {

        if (selectedBuildings.isEmpty()) {
            return true;
        }

        int availableFood = player.getScoringTable().getFoodPoints().getValue();
        int builderDiscount = player.getModifierTable().get(ModifierKey.BUILDERDISCOUNT);

        for (Building building : selectedBuildings) {
            if (building == null) {
                return false;
            }

            int requiredFood = Math.max(
                    0,
                    building.getRequiredFood().getValue() - builderDiscount
            );

            if (requiredFood > availableFood) {
                return false;
            }
        }

        return true;
    }

    private void drawSelectedCards(Action action,
                                   List<Characters> selectedCharacters,
                                   List<Building> selectedBuildings,
                                   PlayerHand player,
                                   Totem totem) {

        try {
            cardOnBoard.drawSetOfCard(action, selectedCharacters, selectedBuildings);
        } catch (NoValidActionException e) {
            throw new GameException(
                    e.getMessage(),
                    ErrorType.NO_VALID_DRAWN_CARD,
                    totem
            );
        }

        drawBuildings(selectedBuildings, player);
        applyBuildingsOnDrawEffects();
        drawCharacters(selectedCharacters, player);
    }

    private void drawBuildings(List<Building> selectedBuildings, PlayerHand player) {
        for (Building building : selectedBuildings) {
            building.onDraw(player, visitor);
        }
    }

    private void applyBuildingsOnDrawEffects() {
        for (BuildingOnDrawEffect buildingEffect : buildingsOnDrawEffect) {
            buildingEffect.applyEffect();
        }

        buildingsOnDrawEffect.clear();
    }

    private void drawCharacters(List<Characters> selectedCharacters, PlayerHand player) {
        int previousCoupleOfInventions = countCoupleOfInventionsIfEnabled(player);
        int previousCharacterSets = countCharacterSetsIfEnabled(player);

        for (Characters character : selectedCharacters) {
            character.onDrawFromCardOnBoard(player);
        }

        applyInventorPairBonusIfNeeded(player, previousCoupleOfInventions);
        applyCharacterSetBonusIfNeeded(player, previousCharacterSets);
    }

    private int countCoupleOfInventionsIfEnabled(PlayerHand player) {
        if (!player.getModifierTable().get(ModifierKey.ISINVENTOR)) {
            return 0;
        }

        int totalCouples = 0;
        ScoringTable scoringTable = player.getScoringTable();

        for (Invention invention : scoringTable.getNumOfInventionsMap().keySet()) {
            totalCouples += scoringTable.getNumOfInventions(invention) / 2;
        }

        return totalCouples;
    }

    private int countCharacterSetsIfEnabled(PlayerHand player) {
        ScoringTable scoringTable = player.getScoringTable();

        if (!scoringTable.get(ModifierKey.SETCHARACTERFLAG)) {
            return 0;
        }

        OptionalInt minSet = scoringTable.getNumOfCharactersMap()
                .keySet()
                .stream()
                .mapToInt(scoringTable::getNumOfCharacters)
                .min();

        return minSet.orElse(0);
    }

    private void applyInventorPairBonusIfNeeded(PlayerHand player,
                                                int previousCoupleOfInventions) {

        if (!player.getModifierTable().get(ModifierKey.ISINVENTOR)) {
            return;
        }

        int newCoupleOfInventions = countCoupleOfInventionsIfEnabled(player);

        if (newCoupleOfInventions > previousCoupleOfInventions) {
            player.getScoringTable().addFoodPoints(new FoodPoint(3));
        }
    }

    private void applyCharacterSetBonusIfNeeded(PlayerHand player,
                                                int previousCharacterSets) {

        ScoringTable scoringTable = player.getScoringTable();

        if (!scoringTable.get(ModifierKey.SETCHARACTERFLAG)) {
            return;
        }

        int newCharacterSets = countCharacterSetsIfEnabled(player);

        if (newCharacterSets > previousCharacterSets) {
            scoringTable.addFoodPoints(new FoodPoint(5));
        }
    }

    private void applyOrderPathReturn(PlayerHand player) {
        int assignedIndex = biddingTrail.placeTotemBackToOrderPath(player.getTotem());

        OrderPath orderPath = biddingTrail.getOrderPath();
        OrderPathCell assignedCell = orderPath.getOrderPathCell(assignedIndex);

        int cellBonus = assignedCell.getFoodGains().getValue();

        if (cellBonus > 0) {
            player.getScoringTable().addFoodPoints(new FoodPoint(cellBonus));

            if (player.getModifierTable().get(ModifierKey.EXTRAFOODONBIDDINGTRAIL)) {
                player.getScoringTable().addFoodPoints(new FoodPoint(1));
            }
        }

        if (orderPath.isLastIndex(assignedIndex)) {
            int currentFood = player.getScoringTable().getFoodPoints().getValue();

            if (currentFood > 0) {
                player.getScoringTable().addFoodPoints(new FoodPoint(-1));
            } else {
                player.getScoringTable().addPrestigePoints(new PrestigePoint(-2));
            }
        }
    }
}