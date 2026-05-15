package it.polimi.ingsw.am38.network.game.gamestate;

import it.polimi.ingsw.am38.board.biddingTrail.BiddingTrail;
import it.polimi.ingsw.am38.board.cardOnBoard.CardOnBoard;
import it.polimi.ingsw.am38.board.playerHand.ModifierKey;
import it.polimi.ingsw.am38.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.card.Card;
import it.polimi.ingsw.am38.card.buildings.Building;
import it.polimi.ingsw.am38.card.buildings.ondraw.BuildingOnDrawEffect;
import it.polimi.ingsw.am38.card.buildings.onendgame.BuildingOnEndGameEffect;
import it.polimi.ingsw.am38.card.buildings.onevent.BuildingOnEventEffect;
import it.polimi.ingsw.am38.card.characters.Characters;
import it.polimi.ingsw.am38.network.update.IVirtualView;
import it.polimi.ingsw.am38.observers.endgame.EndGameObserver;
import it.polimi.ingsw.am38.observers.endgame.scoringresults.ScoringResults;
import it.polimi.ingsw.am38.observers.event.EventObserver;
import it.polimi.ingsw.am38.observers.nextround.NextRoundObserver;
import it.polimi.ingsw.am38.observers.playerturn.IBuildingOnPlayVisitor;
import it.polimi.ingsw.am38.observers.playerturn.PlayerTurnObserver;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.exceptions.*;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.ErrorType;
import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.DTO.TotemDTO;
import it.polimi.ingsw.am38.DTO.DTOMapper;


import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class GameState implements ITurnMachineToGameState, IBuildingOnPlayVisitor {
    private List<PlayerHand> players;
    private BiddingTrail biddingTrail;
    private CardOnBoard cardOnBoard;
    private String gameName;

    // Observers
    private final EventObserver eventEnabler;
    private final EndGameObserver endGameEnabler;
    private final PlayerTurnObserver playerTurnEnabler;
    private final NextRoundObserver nextRoundEnabler;

    private List<Totem> playerOrder;

    // ✅ FIX: gestione corretta extra turn
    private Totem extraCardPlayer;
    private boolean extraTurnActive;

    private IVirtualView iVirtualView;

    public GameState(IVirtualView iVirtualView) {
        this.players = new LinkedList<>();
        this.biddingTrail = new BiddingTrail();
        this.cardOnBoard = new CardOnBoard();

        this.eventEnabler = new EventObserver(iVirtualView);
        eventEnabler.addCardOnBoardAsListener(cardOnBoard);

        this.endGameEnabler = new EndGameObserver();

        this.nextRoundEnabler = new NextRoundObserver();
        nextRoundEnabler.addCardOnBoardAsListener(cardOnBoard);
        nextRoundEnabler.addBiddingTrailAsListener(biddingTrail);

        this.playerTurnEnabler = new PlayerTurnObserver(this);
        playerTurnEnabler.addCardOnBoardAsListener(cardOnBoard);
        playerTurnEnabler.addBiddingTrailAsListener(biddingTrail);

        this.iVirtualView = iVirtualView;

        this.playerOrder = new ArrayList<>();
        this.extraCardPlayer = null;
        this.extraTurnActive = false; // ✅ init
    }

    // =========================
    // BUILDING VISITOR
    // =========================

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
        buildingOnEventEffect.addAsEffectListener(eventEnabler);
    }

    // =========================
    // GAME START
    // =========================

    @Override
    public void notifyStartGame(GameConfiguration gameConfiguration) {
        biddingTrail.init(gameConfiguration);
        cardOnBoard.init(gameConfiguration);

        registerBiddingTrailToObservers(biddingTrail);
        registerCardOnBoardToObservers(cardOnBoard);

        for (Totem totem : gameConfiguration.getTotems()) {
            playerOrder.add(totem);

            PlayerHand playerHand = new PlayerHand(totem);
            registerPlayerhandToObservers(playerHand);
            players.add(playerHand);
        }

        this.gameName = gameConfiguration.getGameName();
        iVirtualView.updateStartGame(DTOMapper.getDTO(this));
    }

    // =========================
    // POSITION PHASE
    // =========================

    @Override
    public void notifySetPosition(Totem totem, Integer position) {
        if (totem.equals(playerOrder.getFirst())) {
            biddingTrail.placeTotem(totem, position);
            playerOrder.remove(0);
            iVirtualView.updateSetPosition(new TotemDTO(totem), position);
            System.out.println(totem.getPlayerName());
        } else {
            throw new GameException("Puzzone non è il tuo turno", ErrorType.NO_CURRENT_PLAYER, totem);
        }
    }

    @Override
    public Boolean validRemainingPlayer() {
        return !playerOrder.isEmpty();
    }

    // =========================
    // CORE LOGIC
    // =========================

    @Override
    public void notifyChooseCard(List<Characters> selectedCharacters,
                                 List<Building> selectedBuildings,
                                 Totem totem) {

        if (playerOrder.isEmpty()) {
            playerOrder = new ArrayList<>(biddingTrail.getTotemsOrder());

            for (PlayerHand player : players) {
                if (player.getModifierTable().get(ModifierKey.EXTRACARD)) {
                    extraCardPlayer = player.getTotem();
                    extraTurnActive = true;
                    break;
                }
            }
        }

        if (!totem.equals(playerOrder.getFirst())) {
            throw new GameException("Not your turn", ErrorType.NO_CURRENT_PLAYER, totem);
        }

        // ✅ controllo corretto extra turno
        boolean isExtraTurn =
                extraTurnActive &&
                        extraCardPlayer != null &&
                        extraCardPlayer.equals(totem);

        if (isExtraTurn) {
            if (!validateExtraCardChoice(selectedCharacters, selectedBuildings)) {
                throw new GameException("not valid extra carddraw", ErrorType.NO_ACTION_ALLOWED, totem);
            }

            playerTurnEnabler.applyExtraCardTurn(selectedCharacters, selectedBuildings, totem);

            // ✅ consuma il turno extra
            extraTurnActive = false;
            extraCardPlayer = null;
        } else {
            playerTurnEnabler.applyPlayerTurn(selectedCharacters, selectedBuildings, totem);
        }

        // update DTO
        List<Card> drawnCard = new ArrayList<>();
        drawnCard.addAll(selectedBuildings);
        drawnCard.addAll(selectedCharacters);

        List<CardDTO> cardDTOS = new ArrayList<>();
        for (Card card : drawnCard) {
            cardDTOS.add(DTOMapper.getDTO(card));
        }

        iVirtualView.updateChooseCard(new TotemDTO(totem), cardDTOS);

        playerOrder.remove(0);
    }

    // =========================
    // OTHER METHODS
    // =========================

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
        iVirtualView.updateRoundEnded(DTOMapper.getDTO(this), nextRoundEnabler.getCurrentRound());
    }

    @Override
    public void notifyDisconnectedPlayer(Totem totem) {
        playerOrder.remove(totem);
        biddingTrail.playerDisconnected(totem);
        iVirtualView.updatePlayerDisconnected(new TotemDTO(totem));
    }

    @Override
    public void notifyReconnection(Totem totem) {
        playerOrder.add(totem);
    }

    @Override
    public void notifyEndGame() {
        ScoringResults scoringResults = endGameEnabler.applyEndGameScoring();
        iVirtualView.updateEndGame(DTOMapper.getDTO(scoringResults));
    }

    private boolean validateExtraCardChoice(List<Characters> selectedCharacters,
                                            List<Building> selectedBuildings) {
        return selectedCharacters.size() + selectedBuildings.size() == 1;
    }

    public List<PlayerHand> getPlayers() {
        return players;
    }

    public CardOnBoard getCardOnBoard() {
        return cardOnBoard;
    }

    public BiddingTrail getBiddingTrail() {
        return biddingTrail;
    }

    public String getGameName() {
        return gameName;
    }

    private void registerPlayerhandToObservers(PlayerHand playerHand) {
        eventEnabler.addPlayerAsListener(playerHand);
        endGameEnabler.addPlayerListener(playerHand);
        playerTurnEnabler.addPlayerAsListener(playerHand);
    }

    private void registerCardOnBoardToObservers(CardOnBoard cardOnBoard) {
        eventEnabler.addCardOnBoardAsListener(cardOnBoard);
        nextRoundEnabler.addCardOnBoardAsListener(cardOnBoard);
        playerTurnEnabler.addCardOnBoardAsListener(cardOnBoard);
    }

    private void registerBiddingTrailToObservers(BiddingTrail biddingTrail) {
        nextRoundEnabler.addBiddingTrailAsListener(biddingTrail);
        playerTurnEnabler.addBiddingTrailAsListener(biddingTrail);
    }

    public void setCardOnBoard(CardOnBoard cardOnBoard) {
        this.cardOnBoard = cardOnBoard;
    }
}