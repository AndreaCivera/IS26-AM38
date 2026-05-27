package it.polimi.ingsw.am38.model.observers.playerturn;

import it.polimi.ingsw.am38.model.board.biddingTrail.Action;
import it.polimi.ingsw.am38.model.board.biddingTrail.BiddingTrail;
import it.polimi.ingsw.am38.model.board.biddingTrail.OrderPath;
import it.polimi.ingsw.am38.model.board.biddingTrail.OrderPathCell;
import it.polimi.ingsw.am38.model.board.cardOnBoard.CardOnBoard;
import it.polimi.ingsw.am38.model.board.playerHand.*;
import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.buildings.ondraw.BuildingOnDrawEffect;
import it.polimi.ingsw.am38.model.card.characters.Characters;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.exceptions.NoValidActionException;
import it.polimi.ingsw.am38.model.card.characters.Invention;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.ErrorType;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;

public class PlayerTurnObserver {
    private List<BuildingOnDrawEffect> buildingsOnDrawEffect;
    private IBiddingTrailListeningToPlayerTurn biddingTrail;
    private List<PlayerHand> playerHands;
    private ICardOnBoardListeningToPlayerTurn cardOnBoard;
    private IBuildingOnPlayVisitor visitor;

    public PlayerTurnObserver(IBuildingOnPlayVisitor visitor) {
        this.visitor = visitor;
        this.buildingsOnDrawEffect = new ArrayList<>();
        this.playerHands = new ArrayList<>();
    }

    public void addBiddingTrailAsListener(BiddingTrail biddingTrail){
        this.biddingTrail =  biddingTrail;
    }

    public void addPlayerAsListener(PlayerHand p){
        this.playerHands.add(p);
    }

    public void addCardOnBoardAsListener(CardOnBoard c){this.cardOnBoard = c;}

    public void addBuildingAsListener(BuildingOnDrawEffect b){
        buildingsOnDrawEffect.add(b);
    }

    private boolean validateFoodBuildingRequirement(List<Building> selectedBuildings, PlayerHand player) {
        if (selectedBuildings == null || selectedBuildings.isEmpty()) {
            return true;
        }

        for (Building building : selectedBuildings) {
            if (building == null) {
                return false;
            }

            if (building.getRequiredFood().getValue() >
                    player.getScoringTable().getFoodPoints().getValue() - player.getModifierTable().get(ModifierKey.BUILDERDISCOUNT)) {
                return false;
            }
        }

        return true;
    }

    public void applyPlayerTurn(List<Characters> selectedCharacters,
                                List<Building> selectedBuildings,
                                Totem totem) {
        if (selectedCharacters == null) {
            selectedCharacters = new ArrayList<>();
        }
        if (selectedBuildings == null) {
            selectedBuildings = new ArrayList<>();
        }

        final Action action;
        try {
            action = biddingTrail.getAction(totem);
        } catch (IllegalArgumentException e) {
            throw new GameException(
                    "Totem must be placed on the bidding trail before choosing cards",
                    ErrorType.NO_ACTION_ALLOWED,
                    totem
            );
        }

        PlayerHand player = playerHands.stream()
                .filter(p -> totem.equals(p.getTotem()))
                .findFirst()
                .orElseThrow(() -> new GameException(
                        "Totem not found",
                        ErrorType.NO_CURRENT_PLAYER,
                        totem
                ));

        if(!validateFoodBuildingRequirement(selectedBuildings, player)){
            throw new GameException("Not enough pecunia", ErrorType.NOT_ENOUGH_FOOD_FOR_BUILDING, totem);
        }

        if (action.getFoodGains().getValue() == 0) {
            try {
                cardOnBoard.drawSetOfCard(action, selectedCharacters, selectedBuildings);
            } catch (NoValidActionException e) {
                throw new GameException(
                        e.getMessage(),
                        ErrorType.NO_VALID_DRAWN_CARD,
                        totem
                );
            }

            for (Building b : selectedBuildings) {
                if (b != null) {
                    b.onDraw(player, visitor);
                }
            }

            for (BuildingOnDrawEffect b : buildingsOnDrawEffect) {
                b.applyEffect();
            }

            buildingsOnDrawEffect.clear();

            drawCharacter(selectedCharacters, player);
        } else {
            if (selectedCharacters.isEmpty() && selectedBuildings.isEmpty()) {
                player.getScoringTable().addFoodPoints(action.getFoodGains());
            } else {
                throw new GameException(
                        "This action does not allow drawing cards",
                        ErrorType.NO_VALID_DRAWN_CARD,
                        totem
                );
            }
        }

        applyOrderPathReturn(player);
    }

    private void drawCharacter(List<Characters> selectedCharacters, PlayerHand player){
        Integer setOfCoupleOfInvention = 0;
        Integer setOfCharacters = 0;

        ScoringTable scoringTable = player.getScoringTable();

        if(player.getModifierTable().get(ModifierKey.ISINVENTOR)){
            for(Invention i : scoringTable.getNumOfInventionsMap().keySet()){
                setOfCoupleOfInvention += player.getScoringTable().getNumOfInventions(i) / 2;
            }
        }

        if(player.getScoringTable().get(ModifierKey.SETCHARACTERFLAG)){
            OptionalInt minSet = scoringTable.getNumOfCharactersMap()
                    .keySet()
                    .stream()
                    .mapToInt(c -> player.getScoringTable().getNumOfCharacters(c))
                    .min();

            if(minSet.isPresent()){
                setOfCharacters = minSet.getAsInt();
            }
            else {
                setOfCharacters = 0;
            }
        }

        for(Characters character : selectedCharacters){
            character.onDrawFromCardOnBoard(player);
        }

        if(player.getModifierTable().get(ModifierKey.ISINVENTOR)){
            Integer newSetOfInvention = 0;
            for(Invention i : scoringTable.getNumOfInventionsMap().keySet()){
                newSetOfInvention += player.getScoringTable().getNumOfInventions(i) / 2;
            }
            if(newSetOfInvention > setOfCoupleOfInvention){
                scoringTable.addFoodPoints(new FoodPoint(3));
            }
        }

        if(player.getScoringTable().get(ModifierKey.SETCHARACTERFLAG)){
            Integer newSetOfCharacters = 0;
            OptionalInt newMinSet = scoringTable.getNumOfCharactersMap()
                    .keySet()
                    .stream()
                    .mapToInt(c -> player.getScoringTable().getNumOfCharacters(c))
                    .min();

            if(newMinSet.isPresent()){
                newSetOfCharacters = newMinSet.getAsInt();
            }
            else {
                newSetOfCharacters = 0;
            }

            if(newSetOfCharacters > setOfCharacters){
                scoringTable.addFoodPoints(new FoodPoint(5));
            }
        }



    }

    private void applyOrderPathReturn(PlayerHand player){
        int assignedIndex = biddingTrail.placeTotemBackToOrderPath(player.getTotem());
        OrderPath orderPath = biddingTrail.getOrderPath();
        OrderPathCell assignedCell = orderPath.getOrderPathCell(assignedIndex);

        int cellBonus = assignedCell.getFoodGains().getValue();

        if(cellBonus>0){
            player.getScoringTable().addFoodPoints(new FoodPoint(cellBonus));

            if(player.getModifierTable().get(ModifierKey.EXTRAFOODONBIDDINGTRAIL)){
                player.getScoringTable().addFoodPoints(new FoodPoint(1));
            }
        }

        if(orderPath.isLastIndex(assignedIndex)){
            int currentFood = player.getScoringTable().getFoodPoints().getValue();

            if(currentFood>0){
                player.getScoringTable().addFoodPoints(new FoodPoint(-1));
            }
            else{
                player.getScoringTable().addPrestigePoints(new PrestigePoint(-2));
            }
        }
    }

    public void applyExtraCardTurn(List<Characters> selectedCharacters, List<Building> selectedBuildings, Totem totem){
        PlayerHand player = playerHands.stream()
                .filter(p-> p.getTotem().equals(totem))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid Totem"));

        if(!validateFoodBuildingRequirement(selectedBuildings, player)){
            throw new GameException("Not enough pecunia", ErrorType.NOT_ENOUGH_FOOD_FOR_BUILDING, totem);
        }

        Action extraCardAction = new Action(-1, 0, 1);

        cardOnBoard.drawSetOfCard(extraCardAction, selectedCharacters, selectedBuildings);

        for(Building b:  selectedBuildings){
            b.onDraw(player, visitor);
        }

        for(BuildingOnDrawEffect b: buildingsOnDrawEffect){
            b.applyEffect();
        }
        drawCharacter(selectedCharacters, player);
        buildingsOnDrawEffect.clear();
    }
}
