package it.polimi.ingsw.am38.model.turnmachine;

import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.characters.Characters;
import it.polimi.ingsw.am38.model.API.IControllerToTurnMachine;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.exceptions.NoValidGameStartCallException;
import it.polimi.ingsw.am38.model.gamestate.GameState;
import it.polimi.ingsw.am38.model.API.IVirtualView;


import java.util.LinkedList;
import java.util.List;

/**
 * Coordinates the game turn flow through a finite-state machine.
 * <p>
 * This class receives commands from the controller, delegates them to the
 * current turn machine state, stores the active {@link GameState}, and manages
 * pending player reconnections.
 * </p>
 */
public class TurnMachine implements IControllerToTurnMachine, ITurnMachineNextStateSetter {

    /**
     * Current state of the turn machine.
     */
    private IControllerToTurnMachineState state;

    /**
     * Virtual view used to send updates and errors to the client layer.
     */
    private final IVirtualView virtualView;

    /**
     * Current game state managed by the turn machine.
     */
    private GameState gameState;

    /**
     * List of player totems waiting to be handled after reconnection.
     */
    private final List<Totem> playerReconnected;

    /**
     * Creates a new turn machine in the idle state.
     *
     * @param virtualView the virtual view used to send game updates
     */
    public TurnMachine(IVirtualView virtualView) {
        this.virtualView = virtualView;
        this.state = TurnMachineState.IDLE;
        this.playerReconnected = new LinkedList<>();
    }

    /**
     * Sets the current turn machine state.
     * <p>
     * If the new state is automatic, transitions are executed immediately until
     * a non-automatic state is reached.
     * </p>
     *
     * @param newState the new state to set
     */
    public void setState(TurnMachineState newState) {
        this.state = newState;

        while (state.isAutomatic()) {
            state.transitionToNextState(this);
        }
    }

    /**
     * Returns the current game state.
     *
     * @return the current game state
     */
    public GameState getGameState() {
        return gameState;
    }

    /**
     * Returns the list of pending reconnected player totems.
     *
     * @return the pending reconnected totems
     */
    @Override
    public List<Totem> getPendingTotems() {
        return playerReconnected;
    }

    /**
     * Starts a new game using the given configuration.
     * <p>
     * The method creates a new {@link GameState}, moves the turn machine to the
     * initialization state, and delegates the start logic to the current state.
     * </p>
     *
     * @param gameConfiguration the configuration used to start the game
     */
    @Override
    public void startGame(GameConfiguration gameConfiguration) {
        try {
            this.gameState = new GameState(virtualView);
            this.state = TurnMachineState.INIT_GAME;

            state.startGame(this, gameConfiguration);

        } catch (NoValidGameStartCallException e) {
            e.printStackTrace();
        }
    }

    /**
     * Handles a player's position selection.
     *
     * @param totem the totem of the player choosing the position
     * @param position the selected position
     */
    @Override
    public void setPosition(Totem totem, Integer position) {
        try {
            state.setPosition(this, totem, position);
        } catch (GameException e) {
            virtualView.updateGameException(e);
        }
    }

    /**
     * Handles a player's card selection.
     *
     * @param selectedCharacters the selected character cards
     * @param selectedBuildings the selected building cards
     * @param totem the totem of the player choosing the cards
     */
    @Override
    public void chooseCard(
            List<Characters> selectedCharacters,
            List<Building> selectedBuildings,
            Totem totem
    ) {
        try {
            state.chooseCard(this, selectedCharacters, selectedBuildings, totem);
        } catch (GameException e) {
            virtualView.updateGameException(e);
        }
    }

    /**
     * Handles a player disconnection during active game phases.
     * <p>
     * The current turn machine state is mapped to the corresponding
     * {@link GamePhase}. Disconnections outside supported active phases are
     * ignored.
     * </p>
     *
     * @param totem the totem of the disconnected player
     */
    @Override
    public void playerDisconnected(Totem totem) {
        if (gameState == null || totem == null) {
            return;
        }

        GamePhase currentGamePhase;

        if (state == TurnMachineState.PLAYER_TURN) {
            currentGamePhase = GamePhase.CHOOSE_CARD;
        } else if (state == TurnMachineState.CHOOSE_ACTION) {
            currentGamePhase = GamePhase.POSITION;
        } else {
            System.out.println("[DISCONNECT WARN] Disconnection ignored in state: " + state);
            return;
        }

        gameState.notifyDisconnectedPlayer(totem, currentGamePhase);

        if (!gameState.validRemainingPlayer()) {
            state.transitionToNextState(this);
        }
    }

    /**
     * Handles a player reconnection.
     * <p>
     * The reconnected totem is stored in the pending reconnection list if it is
     * valid and not already present.
     * </p>
     *
     * @param totem the totem of the reconnected player
     */
    @Override
    public void playerReconnected(Totem totem) {
        if (totem == null || gameState == null) {
            return;
        }
        if (!playerReconnected.contains(totem)) {
            playerReconnected.add(totem);
        }
    }
}