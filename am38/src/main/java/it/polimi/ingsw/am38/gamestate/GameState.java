package it.polimi.ingsw.am38.gamestate;

import it.polimi.ingsw.am38.board.biddingTrail.BiddingTrail;
import it.polimi.ingsw.am38.board.cardOnBoard.CardOnBoard;
import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.buildings.ondraw.BuildingOnDrawEffect;
import it.polimi.ingsw.am38.card.buildings.onendgame.BuildingOnEndGameEffect;
import it.polimi.ingsw.am38.card.buildings.onevent.BuildingOnEventEffect;
import it.polimi.ingsw.am38.card.characters.Characters;
import it.polimi.ingsw.am38.exceptions.NoCurrentPlayerActionException;
import it.polimi.ingsw.am38.exceptions.NoValidColorException;
import it.polimi.ingsw.am38.observers.endgame.EndGameObserver;
import it.polimi.ingsw.am38.observers.event.EventObserver;
import it.polimi.ingsw.am38.observers.nextround.NextRoundObserver;
import it.polimi.ingsw.am38.observers.playerturn.IBuildingOnPlayVisitor;
import it.polimi.ingsw.am38.observers.playerturn.PlayerTurnObserver;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

public class GameState implements ITurnMachineToGameState, IBuildingOnPlayVisitor {
    private List<PlayerHand> players;
    private BiddingTrail biddingTrail;
    private CardOnBoard cardOnBoard;

    // Observers
    private EventObserver eventEnabler;
    private EndGameObserver endGameEnabler;
    private PlayerTurnObserver playerTurnEnabler;
    private NextRoundObserver  nextRoundEnabler;

    List<ColorType> colors;
    List<Totem> playerOrder;

    public GameState() {
        this.players = new LinkedList<>();
        this.biddingTrail = new BiddingTrail();
        this.cardOnBoard = new CardOnBoard();

        this.eventEnabler = new EventObserver();
        eventEnabler.addCardOnBoardAsListener(cardOnBoard);

        this.endGameEnabler = new EndGameObserver();

        this.nextRoundEnabler = new NextRoundObserver();
        nextRoundEnabler.addCardOnBoardAsListener(cardOnBoard);
        nextRoundEnabler.addBiddingTrailAsListener(biddingTrail);

        this.playerTurnEnabler = new PlayerTurnObserver(this);
        playerTurnEnabler.addCardOnBoardAsListener(cardOnBoard);
        playerTurnEnabler.addBiddingTrailAsListener(biddingTrail);

        this.colors = ColorType.getColors();
        this.playerOrder = new ArrayList<>();
    }

    // Parsing delle Building con Visitor Pattern (implementazione di IBuildingOnPlayVisitor)
    @Override
    public void addBuildingAsListener(BuildingOnDrawEffect buildingOnDrawEffect) {
        playerTurnEnabler.addBuildingAsListener(buildingOnDrawEffect);
    }

    @Override
    public void addBuildingAsListener(BuildingOnEndGameEffect buildingOnEndGameEffect) {
        endGameEnabler.addBuildingAsListener(buildingOnEndGameEffect);
    }

    @Override
    public void addBuildingAsListener(BuildingOnEventEffect buildingOnEventEffect) {
        // Parsing delle Building per effetto applicazione del visitor pattern
        buildingOnEventEffect.addAsEffectListener(eventEnabler);
    }

    @Override
    public void notifyAddPlayer(ColorType color, String playerName) {
        if (colors.contains(color)) {
            Totem totem = new Totem(playerName, color);
            PlayerHand newPlayer = new PlayerHand(totem);
            players.add(newPlayer);
            colors.remove(color);
            playerOrder.add(totem);

            // Aggiunta agli Observer
            endGameEnabler.addPlayerListener(newPlayer);
            eventEnabler.addPlayerAsListener(newPlayer);
        }
        else throw new NoValidColorException();
    }

    // LOGICA DI GIOCO
    @Override
    public void notifyStartGame(GameConfiguration gameConfiguration) {
        biddingTrail.init(gameConfiguration);
        cardOnBoard.init(gameConfiguration);
        Collections.shuffle(playerOrder);
    }

    @Override
    public void notifySetPosition(Totem totem, Integer position) {
        if(totem.equals(playerOrder.getFirst())) {
            biddingTrail.placeTotem(totem, position);
            playerOrder.remove(totem);
        }
        else throw new NoCurrentPlayerActionException();
    }


    @Override
    public void notifyChooseCard(List<Characters> selectedCharacters, List<Building> selectedBuildings, Totem totem) {
        if(validRemainingPlayer()){
            playerOrder = biddingTrail.getTotemsOrder();
        }

        if (totem.equals(playerOrder.getFirst())) {
            playerTurnEnabler.applyPlayerTurn(selectedCharacters, selectedBuildings, totem);
            playerOrder.remove(totem);
        }
    }

    @Override
    public void notifyEventApplication() {
        eventEnabler.applyEvent();
    }



    @Override
    public void notifyEndRound() {
        nextRoundEnabler.applySetForNextRound();
    }

    // TODO: da aggiungere tutta la logica per mandare gli update di gioco
    // Metodi che ritornano lo stato di gioco
    @Override
    public String getFinalResult() {
        endGameEnabler.applyEndGameScoring();
        return "";
    }

    @Override
    public String getUpdatedBiddinTrail() {
        return "";
    }

    @Override
    public String getUpdatedPlayerhand(Totem totem) {
        return "";
    }

    @Override
    public String getUpdatedCardOnBoard() {
        return "";
    }

    @Override
    public Boolean validRemainingPlayer() {
        return !playerOrder.isEmpty();
    }

    @Override
    public Integer getCurrentRound() {
        return nextRoundEnabler.getCurrentRound();
    }
}
