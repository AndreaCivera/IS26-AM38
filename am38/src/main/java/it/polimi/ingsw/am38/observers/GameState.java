package it.polimi.ingsw.am38.observers;

import it.polimi.ingsw.am38.board.biddingTrail.BiddingTrail;
import it.polimi.ingsw.am38.board.cardOnBoard.CardOnBoard;
import it.polimi.ingsw.am38.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.card.buildings.ondraw.BuildingOnDrawEffect;
import it.polimi.ingsw.am38.card.buildings.onendgame.BuildingOnEndGameEffect;
import it.polimi.ingsw.am38.card.buildings.onevent.BuildingOnEventEffect;
import it.polimi.ingsw.am38.observers.event.EventObserver;
import it.polimi.ingsw.am38.observers.initgame.StartObserver;
import it.polimi.ingsw.am38.observers.nextround.NextRoundObserver;
import it.polimi.ingsw.am38.observers.ondraw.IBuildingOnPlayVisitor;
import it.polimi.ingsw.am38.observers.ondraw.PlayerTurnObserver;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.utilities.JsonUtils;
import it.polimi.ingsw.am38.virtualview.DTO.BiddingTrailDTO;
import it.polimi.ingsw.am38.virtualview.DTO.CardOnBoardDTO;
import it.polimi.ingsw.am38.virtualview.DTO.FinalResultDTO;
import it.polimi.ingsw.am38.virtualview.DTO.PlayerHandDTO;
import it.polimi.ingsw.am38.virtualview.mapper.DTOMapper;

import java.util.ArrayList;
import java.util.List;

import static it.polimi.ingsw.am38.utilities.JsonUtils.toJson;

public class GameState implements ITurnMachineToGameState, IBuildingOnPlayVisitor {
    private List<PlayerHand> players;
    private BiddingTrail biddingTrail;
    private CardOnBoard cardOnBoard;

    // Observers
    private EventObserver eventEnabler;
    private StartObserver startEnabler;
    private EndGameObserver endGameEnabler;
    private PlayerTurnObserver playerTurnEnabler;
    private ChooseActionObserver chooseActionEnabler;
    private NextRoundObserver  nextRoundEnabler;

    GameConfiguration configuration;


    public GameState(GameConfiguration configuration) {
        this.configuration = configuration;

        // Inizializing all Observers
        this.startEnabler = new StartObserver(configuration);
        this.nextRoundEnabler = new NextRoundObserver();
        this.endGameEnabler = new EndGameObserver();
        this.playerTurnEnabler = new PlayerTurnObserver();
        this.chooseActionEnabler = new ChooseActionObserver();
        this.eventEnabler = new EventObserver();

        this.biddingTrail = new BiddingTrail();
        this.cardOnBoard = new CardOnBoard(configuration);
        this.players = new ArrayList<PlayerHand>();
        for(int i=0; i<configuration.getNumOfPlayer(); i++) {
            players.add(new PlayerHand());
        }

        // Redistribuiting All Listener to various observers
        startEnabler.addListener(biddingTrail);
        startEnabler.addListener(cardOnBoard);
        for(PlayerHand player: players){
            startEnabler.addListener(player);
            eventEnabler.addPlayerAsListener(player);
            endGameEnabler.addPlayerListener(player);
        }

        eventEnabler.addCardOnBoardAsListener(cardOnBoard);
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
        eventEnabler.applyEvent();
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
    @Override
    public String getUpdatedCardOnBoard() {
        CardOnBoardDTO dto = DTOMapper.mapCardOnBoard(cardOnBoard);
        return JsonUtils.toJson(dto);
    }
    @Override
    public String getUpdatedBiddingTrail(){
        BiddingTrailDTO dto = DTOMapper.mapBiddingTrail(biddingTrail);
        return JsonUtils.toJson(dto);
    }
    @Override
    public String getUpdatedPlayerhand(Totem totem) {
        PlayerHand player = players.stream()
                .filter(p -> p.getTotem().equals(totem))
                .findFirst()
                .orElseThrow();

        PlayerHandDTO dto = DTOMapper.mapPlayerHand(player);
        return JsonUtils.toJson(dto);
    }
    @Override
    public String getFinalResult() {
        FinalResultDTO dto = DTOMapper.mapFinalResult(players);
        return JsonUtils.toJson(dto);
    }
}
