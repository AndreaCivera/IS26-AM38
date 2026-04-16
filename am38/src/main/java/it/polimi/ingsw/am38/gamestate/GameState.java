package it.polimi.ingsw.am38.gamestate;

import it.polimi.ingsw.am38.board.biddingTrail.BiddingTrail;
import it.polimi.ingsw.am38.board.cardOnBoard.CardOnBoard;
import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.ModifierKey;
import it.polimi.ingsw.am38.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.buildings.ondraw.BuildingOnDrawEffect;
import it.polimi.ingsw.am38.card.buildings.onendgame.BuildingOnEndGameEffect;
import it.polimi.ingsw.am38.card.buildings.onevent.BuildingOnEventEffect;
import it.polimi.ingsw.am38.card.characters.Characters;
import it.polimi.ingsw.am38.observers.endgame.EndGameObserver;
import it.polimi.ingsw.am38.observers.event.EventObserver;
import it.polimi.ingsw.am38.observers.nextround.NextRoundObserver;
import it.polimi.ingsw.am38.observers.playerturn.IBuildingOnPlayVisitor;
import it.polimi.ingsw.am38.observers.playerturn.PlayerTurnObserver;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.exceptions.*;
import it.polimi.ingsw.am38.utilities.JsonUtils;
import it.polimi.ingsw.am38.virtualview.DTO.BiddingTrailDTO;
import it.polimi.ingsw.am38.virtualview.DTO.CardOnBoardDTO;
import it.polimi.ingsw.am38.virtualview.DTO.FinalResultDTO;
import it.polimi.ingsw.am38.virtualview.DTO.PlayerHandDTO;
import it.polimi.ingsw.am38.virtualview.mapper.DTOMapper;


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
    private Totem extraCardPlayer;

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
        this.extraCardPlayer = null;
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
            playerTurnEnabler.addPlayerAsListener(newPlayer);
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
    public Boolean validRemainingPlayer() {
        return !playerOrder.isEmpty();
    }

    @Override
    public void notifyChooseCard(List<Characters> selectedCharacters, List<Building> selectedBuildings, Totem totem) {
        if(playerOrder == null || playerOrder.isEmpty()){
            playerOrder = biddingTrail.getTotemsOrder();
            for(PlayerHand player: players){
                if(player.getModifierTable().get(ModifierKey.EXTRACARD)){
                    playerOrder.add(player.getTotem());
                    if(extraCardPlayer == null){
                        extraCardPlayer = player.getTotem();
                    }
                    break;
                }
            }
        }

        if (totem.equals(playerOrder.getFirst())) {

            //Distinguish between a normal turn and the extra turn granted by EXTRACARD
            boolean isExtraCardTurn = extraCardPlayer != null && extraCardPlayer.equals(totem);

            if(isExtraCardTurn){
                validateExtraCardChoice(selectedCharacters, selectedBuildings);
                //Special extra turn: the player may draw exactly one card from the upper row only
                playerTurnEnabler.applyExtraCardTurn(selectedCharacters, selectedBuildings, totem);
                extraCardPlayer = null;
            }
            else{
                playerTurnEnabler.applyPlayerTurn(selectedCharacters, selectedBuildings, totem);
            }
            playerOrder.remove(totem);
        }
    }

    @Override
    public void notifyEventApplication() {
        eventEnabler.applyEvent();
    }

    @Override
    public Integer getCurrentRound() {
        return nextRoundEnabler.getCurrentRound();
    }

    @Override
    public void notifyEndRound() {
        nextRoundEnabler.applySetForNextRound();
    }
    
    // Metodi che ritornano lo stato di gioco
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


    //During an EXTRACARD turn, the player must select exactly one card
    private void validateExtraCardChoice(List<Characters> selectedCharacters, List<Building> selectedBuildings) {
        int totalSelected = selectedCharacters.size() + selectedBuildings.size();

        if(totalSelected != 1){
            throw new NoValidDrawnCardException();
        }
    }
}
