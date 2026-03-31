package it.polimi.ingsw.am38.observers;

import it.polimi.ingsw.am38.board.biddingTrail.BiddingTrail;
import it.polimi.ingsw.am38.board.cardOnBoard.CardOnBoard;
import it.polimi.ingsw.am38.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.card.buildings.ondraw.BuildingOnDrawEffect;
import it.polimi.ingsw.am38.card.buildings.onendgame.BuildingOnEndGameEffect;
import it.polimi.ingsw.am38.card.buildings.onevent.BuildingOnEventEffect;
import it.polimi.ingsw.am38.observers.event.EventObserver;
import it.polimi.ingsw.am38.observers.initgame.StartObserver;
import it.polimi.ingsw.am38.observers.nextround.NextRoundObserver;
import it.polimi.ingsw.am38.observers.ondraw.IBuildingOnPlayVisitor;
import it.polimi.ingsw.am38.observers.ondraw.OnDrawObserver;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;

import java.util.List;

public class Observer implements IObserverTurnMachine, IBuildingOnPlayVisitor {
    private List<PlayerHand> players;
    private BiddingTrail biddingTrail;
    private CardOnBoard cardOnBoard;

    // Observers
    private EventObserver eventEnabler;
    private StartObserver startEnabler;
    private EndGameObserver endGameEnabler;
    private OnDrawObserver  onDrawEnabler;
    private ChooseActionObserver chooseActionEnabler;
    private NextRoundObserver  nextRoundEnabler;

    GameConfiguration configuration;


    public Observer(GameConfiguration configuration) {
        this.configuration = configuration;

        // Inizializing all Observers
        this.startEnabler = new StartObserver(configuration);
        this.nextRoundEnabler = new NextRoundObserver();
        this.endGameEnabler = new EndGameObserver();
        this.onDrawEnabler = new OnDrawObserver();
        this.chooseActionEnabler = new ChooseActionObserver();

        this.biddingTrail = new BiddingTrail();
        //this.cardOnBoard = new CardOnBoard();
        for(PlayerHand player: players){
            player = new PlayerHand();
        }
        // Redistribuiting All Listener to various observers

    }

    @Override
    public void notifyChoseAction() {
        //TODO
    }

    @Override
    public Integer getCurrentRound() {
        return nextRoundEnabler.getCurrentRound();
    }

    @Override
    public void notifyEndGame() {
        // TODO
    }

    @Override
    public void notifyEventApplication() {
        // TODO
    }

    @Override
    public void notifyPlayerTurn() {
        // TODO
    }

    @Override
    public void notifyInitGame() {
        startEnabler.init();
    }

    @Override
    public void notifyNextRound() {
        // TODO
    }


    // Parsing delle Building con Visitor Pattern (implementazione di IBuildingOnPlayVisitor)
    @Override
    public void addBuildingAsListener(BuildingOnDrawEffect buildingOnDrawEffect) {
        // TODO -> aggiungerlo dall'observer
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
}
