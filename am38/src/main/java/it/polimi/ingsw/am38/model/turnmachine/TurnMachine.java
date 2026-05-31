package it.polimi.ingsw.am38.model.turnmachine;

import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.card.buildings.Building;
import it.polimi.ingsw.am38.model.card.characters.Characters;
import it.polimi.ingsw.am38.model.API.IControllerToTurnMachine;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.exceptions.NoValidGameStartCallException;
import it.polimi.ingsw.am38.model.gamestate.GameState;
import it.polimi.ingsw.am38.model.API.IVirtualView;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class TurnMachine implements IControllerToTurnMachine, ITurnMachineNextStateSetter {

    private IControllerToTurnMachineState state;
    private final IVirtualView virtualView;
    private GameState gameState;

    /*
     * Player tecnicamente riconnessi, ma non ancora riattivati nel gioco.
     * Verranno riattivati solo quando si entra in una nuova CHOOSE_ACTION.
     */
    private final List<Totem> playerReconnected;

    public TurnMachine(IVirtualView virtualView) {
        this.virtualView = virtualView;
        this.state = TurnMachineState.IDLE;
        this.playerReconnected = new LinkedList<>();
    }

    public void setState(TurnMachineState newState) {
        this.state = newState;

        while (state.isAutomatic()) {
            state.transitionToNextState(this);
        }

        /*
         * Punto fondamentale:
         * i player pending vengono riconnessi SOLO quando si entra
         * in una nuova fase CHOOSE_ACTION.
         *
         * Se un player si riconnette mentre siamo già in CHOOSE_ACTION,
         * viene aggiunto ai pending ma NON viene flushato subito.
         * Verrà flushato alla CHOOSE_ACTION successiva.
         */
        if (state == TurnMachineState.CHOOSE_ACTION) {
            flushPendingReconnections();
        }
    }

    public GameState getGameState() {
        return gameState;
    }

    @Override
    public List<Totem> getPendingTotems() {
        return playerReconnected;
    }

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

    @Override
    public void setPosition(Totem totem, Integer position) {
        try {
            state.setPosition(this, totem, position);
        } catch (GameException e) {
            virtualView.updateGameException(e);
        }
    }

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
            /*
             * Meglio non lanciare RuntimeException qui.
             * Una disconnessione durante uno stato automatico rischia
             * di distruggere tutta la lobby.
             */
            System.out.println("[DISCONNECT WARN] Disconnection ignored in state: " + state);
            return;
        }

        gameState.notifyDisconnectedPlayer(totem, currentGamePhase);

        if (!gameState.validRemainingPlayer()) {
            state.transitionToNextState(this);
        }
    }

    @Override
    public void playerReconnetected(Totem totem) {
        if (totem == null || gameState == null) {
            return;
        }

        /*
         * Non riconnettere subito.
         *
         * Anche se siamo in CHOOSE_ACTION, il player deve essere riconnesso
         * alla CHOOSE_ACTION successiva, quindi va solo messo in pending.
         */
        if (!playerReconnected.contains(totem)) {
            playerReconnected.add(totem);
        }
    }

    private void flushPendingReconnections() {
        if (gameState == null || playerReconnected.isEmpty()) {
            return;
        }

        List<Totem> pendingCopy = new ArrayList<>(playerReconnected);
        playerReconnected.clear();

        for (Totem totem : pendingCopy) {
            gameState.notifyReconnection(totem);
        }
    }
}