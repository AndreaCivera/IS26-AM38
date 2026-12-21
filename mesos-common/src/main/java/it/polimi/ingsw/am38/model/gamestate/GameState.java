package it.polimi.ingsw.am38.model.gamestate;

import it.polimi.ingsw.am38.DTO.*;
import it.polimi.ingsw.am38.model.board.biddingTrail.BiddingTrail;
import it.polimi.ingsw.am38.model.board.cardOnBoard.CardOnBoard;
import it.polimi.ingsw.am38.model.board.playerHand.FoodPoint;
import it.polimi.ingsw.am38.model.board.playerHand.ModifierKey;
import it.polimi.ingsw.am38.model.board.playerHand.PlayerHand;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.card.Card;
import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.buildings.ondraw.BuildingOnDrawEffect;
import it.polimi.ingsw.am38.model.card.buildings.onendgame.BuildingOnEndGameEffect;
import it.polimi.ingsw.am38.model.card.buildings.onevent.BuildingOnEventEffect;
import it.polimi.ingsw.am38.model.card.characters.Characters;
import it.polimi.ingsw.am38.model.API.IVirtualView;
import it.polimi.ingsw.am38.model.observers.endgame.EndGameObserver;
import it.polimi.ingsw.am38.model.observers.endgame.scoringresults.ScoringResults;
import it.polimi.ingsw.am38.model.observers.event.EventObserver;
import it.polimi.ingsw.am38.model.observers.nextround.NextRoundObserver;
import it.polimi.ingsw.am38.model.observers.playerturn.ExtraPlayerTurnManager;
import it.polimi.ingsw.am38.model.observers.playerturn.IBuildingOnPlayVisitor;
import it.polimi.ingsw.am38.model.observers.playerturn.PlayerTurnObserver;
import it.polimi.ingsw.am38.model.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.exceptions.*;
import it.polimi.ingsw.am38.model.turnmachine.GamePhase;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.ErrorType;


import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Central game state manager.
 * <p>
 * Maintains the complete game state including players, cards on board, bidding trail,
 * and coordinates all game phases from initialization through end-game scoring.
 * Implements the visitor pattern for building effects and integrates all observers.
 * </p>
 */
public class GameState implements ITurnMachineToGameState, IBuildingOnPlayVisitor, ExtraPlayerTurnManager {

    /**
     * The list of player hands currently participating in the game.
     */
    private final List<PlayerHand> players;

    /**
     * The bidding trail used during the positioning phase.
     */
    private final BiddingTrail biddingTrail;

    /**
     * The cards currently available on the board.
     */
    private CardOnBoard cardOnBoard;

    /**
     * The name of the game.
     */
    private String gameName;

    /**
     * Observer responsible for applying event effects.
     */
    private final EventObserver eventEnabler;

    /**
     * Observer responsible for applying end-game scoring.
     */
    private final EndGameObserver endGameEnabler;

    /**
     * Observer responsible for handling player turns.
     */
    private final PlayerTurnObserver playerTurnEnabler;

    /**
     * Observer responsible for preparing the next round.
     */
    private final NextRoundObserver nextRoundEnabler;

    /**
     * The current order of player turns.
     */
    private List<PlayerTurn> playerOrder;

    /**
     * The totems of players who reconnected and must be reinserted into the turn order.
     */
    private final List<Totem> playerReconnected;

    /**
     * The player who is entitled to an extra card turn, if any.
     */
    private Totem extraCardPlayer;

    /**
     * The virtual view used to send game updates to clients.
     */
    private final IVirtualView view;

    /**
     * Creates a new game state.
     *
     * @param view the virtual view for sending updates to clients
     */
    public GameState(IVirtualView view) {
        this.players = new LinkedList<>();
        this.biddingTrail = new BiddingTrail();
        this.cardOnBoard = new CardOnBoard();

        this.view = view;

        this.eventEnabler = new EventObserver(view);
        this.endGameEnabler = new EndGameObserver(view);
        this.nextRoundEnabler = new NextRoundObserver();
        this.playerTurnEnabler = new PlayerTurnObserver(this);

        this.playerOrder = new ArrayList<>();
        this.playerReconnected = new LinkedList<>();

        this.extraCardPlayer = null;

        connectObservers();
    }

    /**
     * Connects game state components to the observers that need to listen to them.
     */
    private void connectObservers() {
        eventEnabler.addCardOnBoardAsListener(cardOnBoard);

        nextRoundEnabler.addCardOnBoardAsListener(cardOnBoard);
        nextRoundEnabler.addBiddingTrailAsListener(biddingTrail);

        playerTurnEnabler.addCardOnBoardAsListener(cardOnBoard);
        playerTurnEnabler.addBiddingTrailAsListener(biddingTrail);
        playerTurnEnabler.setExtraPlayerTurnManager(this);
    }

    /**
     * Initializes the game with the given configuration.
     * <p>
     * Creates players, assigns initial food, and registers all observers.
     * </p>
     *
     * @param config the game configuration containing players and game settings
     */
    @Override
    public void notifyStartGame(GameConfiguration config) {
        biddingTrail.init(config);
        cardOnBoard.init(config);

        players.clear();
        playerOrder.clear();

        for (Totem t : config.getTotems()) {
            playerOrder.add(new PlayerTurn(t, TurnType.REGULAR));

            PlayerHand hand = new PlayerHand(t);
            registerPlayer(hand);
            players.add(hand);
        }

        assignInitialFood();
        gameName = config.getGameName();
        view.updateStartGame(DTOMapper.getDTO(this));
    }

    /**
     * Assigns the initial amount of food points to each player according to turn order.
     */
    private void assignInitialFood() {
        for (int i = 0; i < players.size(); i++) {
            PlayerHand player = players.get(i);

            int foodToGive;

            if (i == 0) {
                foodToGive = 2;
            } else if (i == 1 || i == 2) {
                foodToGive = 3;
            } else {
                foodToGive = 4;
            }

            player.getScoringTable().addFoodPoints(new FoodPoint(foodToGive));
        }
    }

    /**
     * Registers a player hand as listener for event, end-game, and player-turn observers.
     *
     * @param p the player hand to register
     */
    private void registerPlayer(PlayerHand p) {
        eventEnabler.addPlayerAsListener(p);
        endGameEnabler.addPlayerListener(p);
        playerTurnEnabler.addPlayerAsListener(p);
    }

    /**
     * Handles a player placing their totem on the bidding trail.
     *
     * @param totem the totem to place
     * @param position the position on the bidding trail
     * @throws GameException if the totem is not next in turn or placement is invalid
     */
    @Override
    public void notifySetPosition(Totem totem, Integer position) {

        if (playerOrder.isEmpty()) {
            throw new GameException(
                    "No players left for positioning",
                    ErrorType.NO_ACTION_ALLOWED,
                    totem
            );
        }

        if (!playerOrder.get(0).compareTotem(totem)) {
            throw new GameException(
                    "Not your turn",
                    ErrorType.NO_CURRENT_PLAYER,
                    totem
            );
        }

        biddingTrail.placeTotem(totem, position);
        playerOrder.remove(0);

        view.updateSetPosition(new TotemDTO(totem), position);
    }

    /**
     * Checks whether there are still players waiting to act in the current order.
     *
     * @return {@code true} if at least one player still has to act; {@code false} otherwise
     */
    @Override
    public Boolean validRemainingPlayer() {
        return !playerOrder.isEmpty();
    }

    /**
     * Handles a player drawing cards from the board.
     * <p>
     * Processes the selection of characters and buildings, applies effects,
     * and returns extra card turn if applicable.
     * </p>
     *
     * @param characters the selected character cards, or {@code null}
     * @param buildings the selected building cards, or {@code null}
     * @param totem the player's totem
     * @throws GameException if the turn is invalid or cards cannot be drawn
     */
    @Override
    public void notifyChooseCard(List<Characters> characters,
                                 List<Building> buildings,
                                 Totem totem) {
        validateTurn(totem);

        List<Characters> safeChars = (characters == null) ? new ArrayList<>() : characters;
        List<Building> safeBuild = (buildings == null) ? new ArrayList<>() : buildings;

        if (isExtraTurn(totem)) {
            playerTurnEnabler.applyExtraCardTurn(safeChars, safeBuild, totem);
        } else {
            playerTurnEnabler.applyPlayerTurn(safeChars, safeBuild, totem);
        }
        sendDTOUpdate(totem, safeChars, safeBuild);
        playerOrder.remove(0);
    }

    /**
     * Validates that the given totem belongs to the current player.
     *
     * @param totem the totem to validate
     * @throws GameException if there are no players available or if it is not the given totem's turn
     */
    private void validateTurn(Totem totem) {

        if (playerOrder.isEmpty()) {
            throw new GameException(
                    "No players available",
                    ErrorType.NO_ACTION_ALLOWED,
                    totem
            );
        }

        if (!totem.equals(playerOrder.get(0).getTotem())) {
            throw new GameException(
                    "Not your turn",
                    ErrorType.NO_CURRENT_PLAYER,
                    totem
            );
        }
    }

    /**
     * Checks whether the current turn is an extra turn for the given player.
     *
     * @param totem the player's totem
     * @return {@code true} if the current turn is an extra turn for the given totem;
     *         {@code false} otherwise
     */
    private boolean isExtraTurn(Totem totem) {
        return playerOrder.getFirst().getTurnType() == TurnType.EXTRA && totem.equals(playerOrder.getFirst().getTotem());
    }

    /**
     * Sends the card selection update to the virtual view.
     *
     * @param t the totem of the player who selected the cards
     * @param c the selected character cards
     * @param b the selected building cards
     */
    private void sendDTOUpdate(Totem t,
                               List<Characters> c,
                               List<Building> b) {

        List<CardDTO> dto = new ArrayList<>();

        for (Card card : c) dto.add(DTOMapper.getDTO(card));
        for (Card card : b) dto.add(DTOMapper.getDTO(card));

        PlayerHand playerHand = players.stream().filter(x -> x.getTotem().equals(t)).findFirst().orElse(null);

        assert playerHand != null;

        Integer newFoodPoints = playerHand.getScoringTable().getFoodPoints().getValue();
        Integer newPrestigePoints = playerHand.getScoringTable().getPrestigePoints().getValue();

        view.updateChooseCard(new TotemDTO(t), dto,newFoodPoints, newPrestigePoints);
    }

    /**
     * Triggers the application of all pending events.
     */
    @Override
    public void notifyEventApplication() {
        eventEnabler.applyEvent();
    }

    /**
     * Returns the current game round number.
     *
     * @return the round number
     */
    @Override
    public Integer getCurrentRound() {
        return nextRoundEnabler.getCurrentRound();
    }

    /**
     * Concludes the current round and prepares for the next one.
     * <p>
     * Updates the bidding trail, card on board, and notifies all listeners.
     * </p>
     */
    @Override
    public void notifyEndRound() {

        playerOrder = biddingTrail.getTotemsOrder().stream()
                .map(t -> new PlayerTurn(t, TurnType.REGULAR))
                .collect(Collectors.toCollection(LinkedList::new));;

        if(!playerReconnected.isEmpty()) {
            playerOrder.addAll(playerReconnected.stream().map(t -> new PlayerTurn(t, TurnType.RECONNECTED)).collect(Collectors.toCollection(LinkedList::new)));
            playerReconnected.clear();
        }

        if(nextRoundEnabler.getCurrentRound() == 9){
            eventEnabler.applyFinalEvent();
        }

        nextRoundEnabler.applySetForNextRound();

        view.updateNewPlayerOrder(DTOMapper.getDTO(playerOrder));

        GameStateEndRoundDTO gameStateEndRoundDTO = DTOMapper.getEndRoundDTO(this);
        view.updateRoundEnded(gameStateEndRoundDTO,
                nextRoundEnabler.getCurrentRound());
    }

    /**
     * Handles a player disconnection during active game phases.
     *
     * @param totem the totem of the disconnected player
     * @param gamePhase the game phase during which the disconnection occurred
     */
    @Override
    public void notifyDisconnectedPlayer(Totem totem, GamePhase gamePhase) {
        playerOrder.removeIf(pt -> pt.getTotem().equals(totem));
        if(totem.equals(extraCardPlayer)){
            extraCardPlayer = null;
        }

        biddingTrail.playerDisconnected(totem);
        view.updateNewPlayerOrder(DTOMapper.getDTO(playerOrder));
        view.updatePlayerDisconnected(new TotemDTO(totem), gamePhase);
    }

    /**
     * Handles a player reconnection.
     *
     * @param totem the totem of the reconnected player
     */
    @Override
    public void notifyReconnection(Totem totem) {
        playerReconnected.add(totem);

        PlayerHand playerHand = players.stream().filter(x -> x.getTotem().equals(totem)).findFirst().orElse(null);

        assert playerHand != null;
        if(playerHand.getModifierTable().get(ModifierKey.EXTRACARD).equals(true)){
            extraCardPlayer = totem;
        }
        view.activateReconnectedPlayer(totem, DTOMapper.getDTO(this));
    }

    /**
     * Concludes the game and triggers final scoring.
     */
    @Override
    public void notifyEndGame() {
        ScoringResults results = endGameEnabler.applyEndGameScoring();
        view.updateEndGame(DTOMapper.getDTO(results, this));
    }

    /**
     * Registers an on-draw building effect.
     *
     * @param e the building to register
     */
    @Override
    public void addBuildingAsListener(BuildingOnDrawEffect e) {
        playerTurnEnabler.addBuildingAsListener(e);
    }

    /**
     * Registers an on-end-game building effect.
     *
     * @param e the building to register
     */
    @Override
    public void addBuildingAsListener(BuildingOnEndGameEffect e) {
        endGameEnabler.addBuildingAsListener(e);
    }

    /**
     * Registers an on-event building effect.
     *
     * @param e the building to register
     */
    @Override
    public void addBuildingAsListener(BuildingOnEventEffect e) {
        e.addAsEffectListener(eventEnabler);
    }

    /**
     * Returns all players in the game.
     *
     * @return the list of player hands
     */
    public List<PlayerHand> getPlayers() { return players; }

    /**
     * Returns the cards currently on the board.
     *
     * @return the card on board state
     */
    public CardOnBoard getCardOnBoard() { return cardOnBoard; }

    /**
     * Returns the bidding trail.
     *
     * @return the bidding trail
     */
    public BiddingTrail getBiddingTrail() { return biddingTrail; }

    /**
     * Returns the game name.
     *
     * @return the game name
     */
    public String getGameName() { return gameName; }

    /**
     * Sets the card on board state used by this game state.
     *
     * @param board the new card on board state
     */
    public void setCardOnBoard(CardOnBoard board) {
        this.cardOnBoard = board;
    }

    /**
     * Sets the player who is entitled to an extra card turn.
     * <p>
     * If an extra card player is already set, this method does nothing.
     * </p>
     *
     * @param extraCardPlayer the player to assign the extra card turn to
     */
    @Override
    public void setExtraCardPlayer(Totem extraCardPlayer) {
        if(this.extraCardPlayer != null) return;
        this.extraCardPlayer = extraCardPlayer;
    }

    /**
     * Creates and sends the next player order when the current order is empty.
     * <p>
     * The order is based on the totems currently placed on the bidding trail.
     * If an extra card player exists, an extra turn is appended to the order.
     * </p>
     *
     * @throws GameException if no players are available on the bidding trail
     */
    @Override
    public void notifyNewOrder(){
        if (!playerOrder.isEmpty()) return;

        playerOrder = biddingTrail.getTotemsOrder()
                .stream()
                .map(t -> new PlayerTurn(t, TurnType.REGULAR))
                .collect(Collectors.toCollection(LinkedList::new));

        if (playerOrder.isEmpty()) {
            throw new GameException(
                    "No players in bidding trail",
                    ErrorType.NO_ACTION_ALLOWED,
                    null
            );
        }

        if(extraCardPlayer != null) {
            playerOrder.add(new PlayerTurn(extraCardPlayer, TurnType.EXTRA));
        }

        view.updateNewPlayerOrder(DTOMapper.getDTO(playerOrder));
    }
}