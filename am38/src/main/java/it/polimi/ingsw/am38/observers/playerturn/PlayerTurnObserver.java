package it.polimi.ingsw.am38.observers.playerturn;

import it.polimi.ingsw.am38.board.biddingTrail.Action;
import it.polimi.ingsw.am38.board.biddingTrail.BiddingCell;
import it.polimi.ingsw.am38.board.biddingTrail.BiddingTrail;
import it.polimi.ingsw.am38.board.cardOnBoard.CardOnBoard;
import it.polimi.ingsw.am38.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.buildings.ondraw.BuildingOnDrawEffect;
import it.polimi.ingsw.am38.card.characters.Characters;
import it.polimi.ingsw.am38.exceptions.NoValidDrawnCardException;

import java.util.ArrayList;
import java.util.List;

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

            for(Characters character : selectedCharacters){
                character.onDrawFromCardOnBoard(player);
                resolveOnDrawBuildingEffect(player);
            }
        }
        else{
            if(selectedCharacters.isEmpty() && selectedBuildings.isEmpty()){
                player.getScoringTable().addFoodPoints(action.getFoodGains());
            }
            else throw new NoValidDrawnCardException();
        }

    }

    private void resolveOnDrawBuildingEffect(PlayerHand player){
        // TODO da fare
    }
}
