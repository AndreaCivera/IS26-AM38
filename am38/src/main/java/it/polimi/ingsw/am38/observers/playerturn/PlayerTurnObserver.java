package it.polimi.ingsw.am38.observers.playerturn;

import it.polimi.ingsw.am38.board.biddingTrail.BiddingTrail;
import it.polimi.ingsw.am38.board.cardOnBoard.CardOnBoard;
import it.polimi.ingsw.am38.board.playerHand.ModifierKey;
import it.polimi.ingsw.am38.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.board.playerHand.ScoringTable;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.buildings.ondraw.BuildingOnDrawEffect;
import it.polimi.ingsw.am38.card.characters.CharacterType;
import it.polimi.ingsw.am38.card.characters.Characters;
import it.polimi.ingsw.am38.utilities.Invention;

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
        cardOnBoard.drawSetOfCard(biddingTrail.getAction(totem), selectedCharacters, selectedBuildings);

        PlayerHand player = playerHands.stream()
                .filter(p -> p.getTotem().equals(totem))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Totem not found"));

        // Parsing delle building
        for(Building b: selectedBuildings){
            b.onDraw(player,visitor);
        }

        for(BuildingOnDrawEffect b: buildingsOnDrawEffect){
            b.applyEffect();
        }

        buildingsOnDrawEffect.clear();

        for(Characters character : selectedCharacters){
            Integer setOfInventors;
            Integer setOfCharacters;

            character.onDrawFromCardOnBoard(player);
            resolveOnDrawBuildingEffect(player);
        }

        // Building che mi fa pescare una carta extra a fine turno
        if (player.getModifierTable().get(ModifierKey.EXTRACARD)) visitor.extraCardBuildingEffect(player.getTotem());
    }

    private void resolveOnDrawBuildingEffect(PlayerHand player){
        // TODO da fare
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
            for(CharacterType c : scoringTable.getNumOfCharactersMap().keySet()){

            }

        }

    }
}
