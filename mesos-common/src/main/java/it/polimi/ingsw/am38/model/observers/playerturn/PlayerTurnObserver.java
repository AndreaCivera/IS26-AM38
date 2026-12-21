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

/**
 * Handles the resolution of player turns.
 * <p>
 * This observer coordinates the player action selected on the bidding trail,
 * validates the chosen cards, applies building costs, resolves draw effects,
 * applies character and invention bonuses, and finally places the player back
 * on the order path.
 * </p>
 */
public class PlayerTurnObserver {

    /**
     * Building effects collected during the draw phase and applied after
     * buildings have been drawn.
     */
    private final List<BuildingOnDrawEffect> buildingsOnDrawEffect;

    /**
     * Player hands that can perform turns through this observer.
     */
    private final List<PlayerHand> playerHands;

    /**
     * Visitor used by buildings to register effects triggered when they are played.
     */
    private final IBuildingOnPlayVisitor visitor;

    /**
     * Manager used to track players that receive an extra card turn.
     */
    private ExtraPlayerTurnManager manager;

    /**
     * Bidding trail used to retrieve player actions and update the order path.
     */
    private IBiddingTrailListeningToPlayerTurn biddingTrail;

    /**
     * Card board used to validate and remove selected cards.
     */
    private ICardOnBoardListeningToPlayerTurn cardOnBoard;

    /**
     * Creates a new player turn observer.
     *
     * @param visitor the visitor used to register building effects during play
     */
    public PlayerTurnObserver(IBuildingOnPlayVisitor visitor) {
        this.visitor = visitor;
        this.buildingsOnDrawEffect = new ArrayList<>();
        this.playerHands = new ArrayList<>();
    }

    /**
     * Registers the bidding trail used during turn resolution.
     *
     * @param biddingTrail the bidding trail to use
     */
    public void addBiddingTrailAsListener(BiddingTrail biddingTrail) {
        this.biddingTrail = biddingTrail;
    }

    /**
     * Registers a player hand that can take turns.
     *
     * @param playerHand the player hand to register
     */
    public void addPlayerAsListener(PlayerHand playerHand) {
        this.playerHands.add(playerHand);
    }

    /**
     * Registers the card board used during card selection and drawing.
     *
     * @param cardOnBoard the card board to use
     */
    public void addCardOnBoardAsListener(CardOnBoard cardOnBoard) {
        this.cardOnBoard = cardOnBoard;
    }

    /**
     * Registers a building effect to be applied after the draw phase.
     *
     * @param buildingOnDrawEffect the building-on-draw effect to register
     */
    public void addBuildingAsListener(BuildingOnDrawEffect buildingOnDrawEffect) {
        buildingsOnDrawEffect.add(buildingOnDrawEffect);
    }

    /**
     * Applies a normal player turn.
     * <p>
     * The method retrieves the player's action from the bidding trail. If the
     * action grants food, the player cannot draw cards. Otherwise, the selected
     * buildings are validated, the selected cards are drawn, their effects are
     * applied, and the player is returned to the order path.
     * </p>
     *
     * @param selectedCharacters the selected character cards
     * @param selectedBuildings the selected building cards
     * @param totem the totem of the player taking the turn
     * @throws GameException if the action, player, selected cards or building costs are invalid
     */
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

    /**
     * Applies an extra card turn.
     * <p>
     * During an extra card turn, the player may draw cards according to the
     * extra-card action used by this method. If no cards are selected, the method
     * returns without applying any effect.
     * </p>
     *
     * @param selectedCharacters the selected character cards
     * @param selectedBuildings the selected building cards
     * @param totem the totem of the player taking the extra turn
     * @throws GameException if the player, selected cards or building costs are invalid
     */
    public void applyExtraCardTurn(List<Characters> selectedCharacters,
                                   List<Building> selectedBuildings,
                                   Totem totem) {

        selectedCharacters = normalizeCharacters(selectedCharacters);
        selectedBuildings = normalizeBuildings(selectedBuildings);

        if (selectedBuildings.isEmpty() && selectedCharacters.isEmpty()) {
            return;
        }

        PlayerHand player = getPlayerHandOrThrow(totem);

        validateSelectedBuildings(selectedBuildings, player, totem);

        Action extraCardAction = new Action(-1, 0, 1);
        drawSelectedCards(extraCardAction, selectedCharacters, selectedBuildings, player, totem);
    }

    /**
     * Returns an empty character list when the given list is {@code null}.
     *
     * @param selectedCharacters the selected character list
     * @return the original list, or an empty list if it is {@code null}
     */
    private List<Characters> normalizeCharacters(List<Characters> selectedCharacters) {
        return selectedCharacters == null ? new ArrayList<>() : selectedCharacters;
    }

    /**
     * Returns an empty building list when the given list is {@code null}.
     *
     * @param selectedBuildings the selected building list
     * @return the original list, or an empty list if it is {@code null}
     */
    private List<Building> normalizeBuildings(List<Building> selectedBuildings) {
        return selectedBuildings == null ? new ArrayList<>() : selectedBuildings;
    }

    /**
     * Retrieves the action associated with the given totem.
     *
     * @param totem the player totem
     * @return the action associated with the totem
     * @throws GameException if the totem is not placed on the bidding trail
     */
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

    /**
     * Retrieves the player hand associated with the given totem.
     *
     * @param totem the player totem
     * @return the player hand associated with the totem
     * @throws GameException if no registered player hand has the given totem
     */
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

    /**
     * Applies an action that only grants food.
     * <p>
     * If cards were selected for this kind of action, a game exception is thrown.
     * </p>
     *
     * @param action the food action to apply
     * @param selectedCharacters the selected character cards
     * @param selectedBuildings the selected building cards
     * @param player the player receiving the food
     * @param totem the totem of the player taking the action
     * @throws GameException if cards were selected for a food-only action
     */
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

    /**
     * Validates whether the player can afford the selected buildings.
     *
     * @param selectedBuildings the selected building cards
     * @param player the player choosing the buildings
     * @param totem the totem of the player choosing the buildings
     * @throws GameException if the player does not have enough food
     */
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

    /**
     * Checks whether the player can pay for all selected buildings.
     * <p>
     * Builder discounts are applied to each building cost, and the resulting
     * cost cannot become negative.
     * </p>
     *
     * @param selectedBuildings the selected building cards
     * @param player the player choosing the buildings
     * @return {@code true} if the player can afford all selected buildings,
     *         {@code false} otherwise
     */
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
                    building.getRequiredFood().getValue() + builderDiscount
            );

            if (requiredFood > availableFood) {
                return false;
            }

            availableFood -= requiredFood;
        }

        return true;
    }

    /**
     * Draws the selected cards from the board and applies their effects.
     *
     * @param action the action that defines draw limits
     * @param selectedCharacters the selected character cards
     * @param selectedBuildings the selected building cards
     * @param player the player drawing the cards
     * @param totem the totem of the player drawing the cards
     * @throws GameException if the selected cards are not valid for the action
     */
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

        if (player.getModifierTable().get(ModifierKey.EXTRACARD).equals(true)) {
            manager.setExtraCardPlayer(player.getTotem());
        }

        drawCharacters(selectedCharacters, player);
    }

    /**
     * Applies draw behavior for the selected buildings.
     *
     * @param selectedBuildings the selected building cards
     * @param player the player drawing the buildings
     */
    private void drawBuildings(List<Building> selectedBuildings, PlayerHand player) {
        for (Building building : selectedBuildings) {
            building.onDraw(player, visitor);
        }
    }

    /**
     * Applies all building-on-draw effects collected during the draw phase.
     * <p>
     * The effect list is cleared after all collected effects have been applied.
     * </p>
     */
    private void applyBuildingsOnDrawEffects() {
        for (BuildingOnDrawEffect buildingEffect : buildingsOnDrawEffect) {
            buildingEffect.applyEffect();
        }

        buildingsOnDrawEffect.clear();
    }

    /**
     * Applies draw behavior for the selected character cards.
     * <p>
     * The method also checks whether the drawn characters create new invention
     * pairs or new complete character sets, applying the corresponding bonuses
     * when needed.
     * </p>
     *
     * @param selectedCharacters the selected character cards
     * @param player the player drawing the characters
     */
    private void drawCharacters(List<Characters> selectedCharacters, PlayerHand player) {
        int previousCoupleOfInventions = countCoupleOfInventionsIfEnabled(player);
        int previousCharacterSets = countCharacterSetsIfEnabled(player);

        for (Characters character : selectedCharacters) {
            character.onDrawFromCardOnBoard(player);
        }

        applyInventorPairBonusIfNeeded(player, previousCoupleOfInventions);
        applyCharacterSetBonusIfNeeded(player, previousCharacterSets);
    }

    /**
     * Counts completed invention pairs if the inventor modifier is active.
     *
     * @param player the player whose inventions are checked
     * @return the number of completed invention pairs, or {@code 0} if the
     *         inventor modifier is not active
     */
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

    /**
     * Counts completed character sets if the set-character modifier is active.
     *
     * @param player the player whose characters are checked
     * @return the number of completed character sets, or {@code 0} if the
     *         set-character modifier is not active
     */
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

    /**
     * Applies the inventor pair bonus when a new invention pair is completed.
     *
     * @param player the player receiving the bonus
     * @param previousCoupleOfInventions the number of invention pairs before drawing
     */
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

    /**
     * Applies the character set bonus when a new complete character set is created.
     *
     * @param player the player receiving the bonus
     * @param previousCharacterSets the number of character sets before drawing
     */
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

    /**
     * Places the player back into the order path and applies the related effects.
     * <p>
     * The assigned order path cell may grant food. If the player has the
     * extra-food modifier, an additional food point is granted. If the player is
     * placed in the last order path position, they lose one food point if
     * possible; otherwise, they lose two prestige points.
     * </p>
     *
     * @param player the player to place back into the order path
     */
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

    /**
     * Sets the manager used to track extra card turns.
     *
     * @param manager the extra player turn manager
     */
    public void setExtraPlayerTurnManager(ExtraPlayerTurnManager manager) {
        this.manager = manager;
    }
}