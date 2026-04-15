package it.polimi.ingsw.am38.observers.playerturn;

import it.polimi.ingsw.am38.board.biddingTrail.Action;
import it.polimi.ingsw.am38.board.biddingTrail.BiddingTrail;
import it.polimi.ingsw.am38.board.biddingTrail.OrderPath;
import it.polimi.ingsw.am38.board.biddingTrail.OrderPathCell;
import it.polimi.ingsw.am38.board.cardOnBoard.CardOnBoard;
import it.polimi.ingsw.am38.board.playerHand.*;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.buildings.ondraw.BuildingOnDrawEffect;
import it.polimi.ingsw.am38.card.characters.CharacterType;
import it.polimi.ingsw.am38.card.characters.Characters;
import it.polimi.ingsw.am38.exceptions.NoValidDrawnCardException;
import it.polimi.ingsw.am38.utilities.Invention;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

public class PlayerTurnObserver {
    private List<BuildingOnDrawEffect> buildingsOnDrawEffect;
    private IBiddingTrailListeningToPlayerTurn biddingTrail;
    private List<PlayerHand> playerHands;
    private ICardOnBoardListeningToPlayerTurn cardOnBoard;
    private IBuildingOnPlayVisitor visitor;
    private Totem extraCardTotem;

    public PlayerTurnObserver(IBuildingOnPlayVisitor visitor) {
        this.visitor = visitor;
        this.buildingsOnDrawEffect = new ArrayList<>();
        this.playerHands = new ArrayList<>();
        this.extraCardTotem = null;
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

    public void applyPlayerTurn(List<Characters> selectedCharacters, List<Building> selectedBuildings, Totem totem){
        Action action = biddingTrail.getAction(totem);
        PlayerHand player = playerHands.stream()
                .filter(p -> p.getTotem().equals(totem))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Totem not found"));

        if(action.getFoodGains().getValue() == 0){
            cardOnBoard.drawSetOfCard(biddingTrail.getAction(totem), selectedCharacters, selectedBuildings);



            // Parsing delle building
            for(Building b: selectedBuildings){
                b.onDraw(player,visitor);
            }

            for(BuildingOnDrawEffect b: buildingsOnDrawEffect){
                b.applyEffect();
            }

            buildingsOnDrawEffect.clear();

            drawCharacter(selectedCharacters,player);

        }

        else{
            if(selectedCharacters.isEmpty() && selectedBuildings.isEmpty()){
                player.getScoringTable().addFoodPoints(action.getFoodGains());
            }
            else throw new NoValidDrawnCardException();
        }

        //If the player owns the EXTRACARD building, we do not apply the effect immediately
        if (player.getModifierTable().get(ModifierKey.EXTRACARD)) {
            extraCardTotem = player.getTotem();
        }
        boolean isLast = isLastTotemInBiddingTrail(totem);
        applyOrderPathReturn(player);

        //If all the players have completed their turn and there is a pending EXTRACARD effect, we now apply it by
        //re-adding the player at the end of the turn order
        if(isLast && extraCardTotem != null){
            visitor.extraCardBuildingEffect(extraCardTotem);
            extraCardTotem = null;
        }
    }

    private void drawCharacter(List<Characters> selectedCharacters, PlayerHand player){
        Integer setOfCoupleOfInvention = 0;
        Integer setOfCharacters = 0;

        ScoringTable scoringTable = player.getScoringTable();

        if(player.getModifierTable().get(ModifierKey.ISINVENTOR)){
            for(Invention i : scoringTable.getNumOfInventionsMap().keySet()){
                setOfCoupleOfInvention += player.getScoringTable().getNumofInventions(i) / 2;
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

            for(Characters character : selectedCharacters){
                character.onDrawFromCardOnBoard(player);
            }

            if(player.getModifierTable().get(ModifierKey.ISINVENTOR)){
                Integer newSetOfInvention = 0;
                for(Invention i : scoringTable.getNumOfInventionsMap().keySet()){
                    newSetOfInvention += player.getScoringTable().getNumofInventions(i) / 2;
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
        } else if(orderPath.isLastIndex(assignedIndex)){
            int currentFood = player.getScoringTable().getFoodPoints().getValue();

            if(currentFood>0){
                player.getScoringTable().addFoodPoints(new FoodPoint(-1));
            }
            else{
                player.getScoringTable().addPrestigePoints(new PrestigePoint(-2));
            }
        }
    }
    private boolean isLastTotemInBiddingTrail(Totem totem){
        List<Totem> order = biddingTrail.getTotemsOrder();
        return !order.isEmpty() && order.getLast().equals(totem);
    }
    public void applyExtraCardTurn(List<Characters> selectedCharacters, List<Building> selectedBuildings, Totem totem){
        PlayerHand player = playerHands.stream()
                .filter(p-> p.getTotem().equals(totem))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid Totem"));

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
