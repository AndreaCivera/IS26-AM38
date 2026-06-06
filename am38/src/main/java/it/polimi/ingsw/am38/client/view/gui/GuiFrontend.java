package it.polimi.ingsw.am38.client.view.gui;

import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.client.CardDescriptionCatalog;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualBiddingCell;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualPlayerHand;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.client.network.api.ClientFrontend;
import it.polimi.ingsw.am38.client.view.gui.observablemodel.PlayerHandObservable;
import it.polimi.ingsw.am38.database.GameResultEntry;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.exceptions.GuiFrontendInputException;
import it.polimi.ingsw.am38.client.view.gui.observablemodel.TotemObservable;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.card.CardId;
import it.polimi.ingsw.am38.model.turnmachine.GamePhase;
import it.polimi.ingsw.am38.network.game.GameParameters;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;
import javafx.application.Platform;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;

public class GuiFrontend implements ClientFrontend {

    private GuiContext guiContext;
    private GuiRouter guiRouter;

    public GuiFrontend(GuiRouter guiRouter, GuiContext guiContext) {
        this.guiRouter = guiRouter;
        this.guiContext = guiContext;
    }

    private void runFx(Runnable action) {
        if (Platform.isFxApplicationThread()) {
            action.run();
        } else {
            Platform.runLater(action);
        }
    }

    @Override
    public void onConnectionToLobby(List<GameParameters> gameParameters) {
        runFx(() -> {
            guiContext.setAvailableGames(gameParameters);
            if(guiRouter.getCurrentScreen() != Screen.JOIN_LOBBY){
                guiRouter.navigateTo(Screen.JOIN_LOBBY);
            }
        });
    }

    @Override
    public void onSetPosition(VirtualTotem totem, Integer position) {

        VirtualGameState gameState = guiContext.getVirtualGameState();
        GuiState state = GuiState.WAITING_TURN; // default

        List<VirtualTotem> order = gameState.getTotemsOrder();

        if (order != null && !order.isEmpty()) {

            VirtualTotem current = order.get(0);

            if (current.compare(guiContext.getTotem())) {
                state = GuiState.CHOOSING_POSITION;
            }

        } else if (gameState.getBiddingTrail() != null &&
                gameState.getBiddingTrail().getBiddingCells() != null) {

            List<VirtualTotem> newOrder = new LinkedList<>();

            for (VirtualBiddingCell cell : gameState.getBiddingTrail().getBiddingCells()) {
                if (cell.getTotem() != null) {
                    newOrder.add(cell.getTotem());
                }
            }

            if (!newOrder.isEmpty()) {
                VirtualTotem first = newOrder.get(0);

                if (first.compare(guiContext.getTotem())) {
                    state = GuiState.CHOOSING_CARD;
                }
            }
        }

        GuiState finalState = state;

        runFx(() -> {
            guiContext.setState(finalState);

            if (guiContext.getGameStateObservable() != null &&
                    guiContext.getGameStateObservable().getBiddingTrail() != null &&
                    guiContext.getGameStateObservable().getBiddingTrail().getBiddingCells() != null) {

                guiContext.getGameStateObservable()
                        .getBiddingTrail()
                        .getBiddingCells()
                        .stream()
                        .filter(cell -> cell.getPosition() == position)
                        .findFirst()
                        .ifPresent(cell -> cell.setTotem(new TotemObservable(totem)));
            }
        });
    }

    @Override
    public void onRoundEnded(Integer roundNumber) {

        GuiState state;
        if (
                guiContext
                        .getVirtualGameState()
                        .getTotemsOrder()
                        .getFirst()
                        .compare(guiContext.getTotem())
        ) {

            state = GuiState.CHOOSING_POSITION;

        } else {

            state = GuiState.WAITING_TURN;
        }
        runFx(() -> {
            guiContext.setState(state);

            guiContext.setRoundNumber(roundNumber);

            guiContext.getGameStateObservable()
                    .buildOrderPathFromBidding();

            guiContext.getGameStateObservable()
                    .getBiddingTrail()
                    .clearTrail();

            guiContext.getGameStateObservable()
                    .updateFromModel(guiContext.getVirtualGameState());
        });
    }

    @Override
    public void onNewPlayerConnected(VirtualTotem totem) {

        runFx(() -> {
            if (guiRouter.getCurrentScreen() == Screen.BOARD_GAME) {
                return;
            }

            System.out.println(totem.getPlayerName() + " joined lobby");
        });
    }

    @Override
    public void onStartGame(VirtualGameState gameState) {
        guiContext.setVirtualGameState(gameState);

        GuiState state;
        List<VirtualTotem> order = gameState.getTotemsOrder();

        if (order == null || order.isEmpty()) {
            state = GuiState.WAITING_TURN;
            throw new GuiFrontendInputException("The order is null or empty");
        }

        VirtualTotem firstTotem = order.get(0);

        if (firstTotem.compare(guiContext.getTotem())) {

            state = GuiState.CHOOSING_POSITION;

        } else {
            state = GuiState.WAITING_TURN;
        }

        runFx(() -> {
            guiContext.setState(state);
            guiContext.getGameStateObservable().setModel(gameState);
            guiRouter.navigateTo(Screen.BOARD_GAME);
        });
    }

    @Override
    public void onShowPlayerInLobby(Map<VirtualTotem, PlayerState> playerInLobby) {
        runFx(() -> {
            guiContext.setLobbyPlayersState(playerInLobby);
            if (guiRouter.getCurrentScreen() == null ||
                    guiRouter.getCurrentScreen() != Screen.LOBBY_DETAILS) {

                guiRouter.navigateTo(Screen.LOBBY_DETAILS);
            }
        });
    }

    @Override
    public void onPlayerReconnected(VirtualTotem totem) {
        runFx(() -> {
            guiContext.getGameStateObservable()
                    .updateFromModel(guiContext.getVirtualGameState());

            showInfoAlert("Riconnessione",
                    totem.getPlayerName() + " si è riconnesso! Sarà l'ultimo ad eseguire la prossima mossa");
        });
    }

    // ==========================================
    // 3. EVENTI
    // ==========================================

    @Override
    public void onEventApplied(List<EventEffect> events, CardId cardId) {
        runFx(() -> {
            refreshAllPlayerScores();

            showInfoAlert(
                    "Applicazione eventi",
                    CardDescriptionCatalog.getDescription(cardId) + " è stato attivato!"
            );
        });
    }

    private void refreshAllPlayerScores() {

        VirtualGameState virtualGameState = guiContext.getVirtualGameState();

        if (virtualGameState == null
                || virtualGameState.getPlayerHands() == null
                || guiContext.getGameStateObservable() == null
                || guiContext.getGameStateObservable().getPlayerHands() == null) {
            return;
        }

        for (PlayerHandObservable observableHand : guiContext.getGameStateObservable().getPlayerHands()) {

            if (observableHand == null || observableHand.getTotem() == null) {
                continue;
            }

            VirtualPlayerHand modelHand = virtualGameState.getPlayerHands()
                    .stream()
                    .filter(h ->
                            h != null
                                    && h.getTotem() != null
                                    && h.getTotem().getPlayerName().equals(
                                    observableHand.getTotem().getPlayerName()
                            )
                    )
                    .findFirst()
                    .orElse(null);

            if (modelHand == null || modelHand.getScoringTable() == null) {
                continue;
            }

            // Se la scoring table observable esiste già, aggiorno solo quella
            if (observableHand.getScoringTable() != null) {
                observableHand.getScoringTable().updateFromModel(modelHand.getScoringTable());
            } else {
                // fallback: se manca, aggiorno tutta la hand
                observableHand.updateFromModel(modelHand);
            }
        }
    }

    @Override
    public void onChooseCard(VirtualTotem totem,
                             List<CardId> cards,
                             Integer newFoodPoint,
                             Integer newPrestigePoint) {

        List<VirtualTotem> order =
                guiContext.getVirtualGameState().getTotemsOrder();

        GuiState state;

        if (order != null && !order.isEmpty()) {

            VirtualTotem current = order.get(0);

            if (current.compare(guiContext.getTotem())) {

                state = GuiState.CHOOSING_CARD;

            } else {

                state = GuiState.WAITING_TURN;
            }

        } else {

            state = GuiState.WAITING_TURN;
        }

        GuiState finalState = state;

        VirtualGameState virtualGameState = guiContext.getVirtualGameState();

        if (virtualGameState == null) {
            return;
        }

        VirtualPlayerHand hand = virtualGameState
                .getPlayerHands()
                .stream()
                .filter(h -> h.getTotem().equals(totem))
                .findFirst()
                .orElse(null);

        runFx(() -> {

            if(virtualGameState.getTotemsOrder().size() == virtualGameState.getPlayerHands().size()) {
                guiContext.getGameStateObservable().clearOrderPath();
            }

            guiContext.setState(finalState);

            if (hand != null) {
                guiContext.getGameStateObservable()
                        .updateSinglePlayerHand(hand);
            }

            if (guiContext.getGameStateObservable() != null &&
                    guiContext.getGameStateObservable().getCardOnBoard() != null &&
                    virtualGameState.getCardOnBoard() != null) {

                guiContext.getGameStateObservable()
                        .getCardOnBoard()
                        .updateFromModel(virtualGameState.getCardOnBoard());
            }
        });
    }

    // ==========================================
    // 4. FINE PARTITA
    // ==========================================

    @Override
    public void onEndGame(Integer roundNumber, ScoringResultsDTO scoringResults) {
        runFx(() -> {
            guiContext.setRoundNumber(roundNumber);
            guiContext.setRunning(false);

            showInfoAlert("Fine Partita",
                    "La partita è terminata! Controlla i risultati.");
        });
    }

    @Override
    public void onDatabaseScoring(List<GameResultEntry> scoringResults) {
        runFx(() -> {

                System.out.println("[DEBUG - Network] Ricevuti " + scoringResults.size() + " elementi dal server!");

                // QUESTO È IL PASSAGGIO MANCANTE: devi aggiornare il contesto grafico
                guiContext.setScoringResultsContext(scoringResults);

        });
    }

    @Override
    public void onPlayerDisconnected(VirtualTotem totem, GamePhase gamePhase) {


        runFx(() -> {
            if (gamePhase == GamePhase.IN_LOBBY) {
                showInfoAlert("Disconesione", "Il player "+ totem.getPlayerName()+ " si è disconnesso dalla lobby.");
                return;
            }

            VirtualGameState gameState = guiContext.getVirtualGameState();
            List<VirtualTotem> order = gameState.getTotemsOrder();

            if (order == null || order.isEmpty()) {
                showInfoAlert("Disconesione", "Il player "+ totem.getPlayerName()+" si è disconnesso dalla partita. Aspetta il turno di un altro giocatore.");
                guiContext.setState(GuiState.WAITING_TURN);
                return;
            }

            VirtualTotem current = order.get(0);

            if (current.compare(guiContext.getTotem())) {

                if (gamePhase == GamePhase.POSITION) {
                    showInfoAlert("Disconesione","Il player " + totem.getPlayerName() + " si è disconnesso dalla partita. Adesso tocca scegliere a te la posizione.");
                    guiContext.setState(GuiState.CHOOSING_POSITION);
                } else {
                    showInfoAlert("Disconesione","Il player " + totem.getPlayerName() + " si è disconnesso dalla partita. Adesso tocca a te scegliere le carte.");
                    guiContext.setState(GuiState.CHOOSING_CARD);
                }

            } else {

                showInfoAlert("Disconesione","Il player " + totem.getPlayerName() + " si è disconnesso dalla partita. Aspetta il turno di un altro giocatore");
                guiContext.setState(GuiState.WAITING_TURN);
            }

            guiContext.getGameStateObservable()
                    .getBiddingTrail()
                    .updateFromModel(gameState.getBiddingTrail());
        });
    }

    @Override
    public void onNewPlayerState(PlayerState playerState, VirtualTotem totem) {

        runFx(() -> {
            guiContext.updatePlayerState(totem, playerState);

            if (guiContext.isMyTotem(totem)) {
                guiContext.setReady(playerState == PlayerState.READY_TO_PLAY);
            }
        });
    }

    @Override
    public void onAcceptedConnection(Totem totem) {
        runFx(() -> guiContext.setTotem(totem));
    }

    // ==========================================
    // ERRORI
    // ==========================================

    @Override
    public void onGameException(GameException gameException) {
        runFx(() ->
        {
            showErrorAlert("Errore di gioco", gameException.getErrorType().name().toUpperCase() + " :  " + gameException.getMessage() );
            switch (gameException.getErrorType()) {

                case NO_ACTION_ALLOWED ->{}

                case NO_VALID_DRAWN_CARD, NOT_ENOUGH_FOOD_FOR_BUILDING -> {
                    guiContext.setState(GuiState.CHOOSING_CARD);
                }

                case NO_CURRENT_PLAYER -> {
                    guiContext.setState(GuiState.WAITING_TURN);
                }

                case NO_VALID_POSITION -> {
                    guiContext.setState(GuiState.CHOOSING_POSITION);
                }

                default -> System.err.println("Errore non gestito: " + gameException.getErrorType());
            }
        });

    }

    @Override
    public void onSocketConnectionError() {
        showErrorAlert("Errore di Rete",
                "Connessione al server persa improvvisamente.");
    }

    @Override
    public void onConnectionError(ConnectionErrorType errorType) {
        runFx(() -> {
            showErrorAlert("Errore di Connessione",
                    "Errore: " + errorType);

            switch (errorType) {

                case PLAYER_ALREADY_CONNECTED,
                     PLAYER_PARAMETERS_ALREADY_CHOSEN,
                     PLAYER_NOT_IN_GAME -> {
                    guiContext.setState(GuiState.LOBBY);
                    guiRouter.navigateTo(Screen.LOBBY_DETAILS);
                }

                case LOBBY_FULL,
                     PLAYER_REQUEST_FAILED_SERVER_SIDE,
                     GAME_LOBBY_NOT_FOUND -> {
                    guiContext.setState(GuiState.MAIN_MENU);
                    guiRouter.navigateTo(Screen.MAIN_MENU);
                }
            }

        });

    }

    // ==========================================
    // ALERT
    // ==========================================


    private void showErrorAlert(String title, String content) {
        /*
        runFx(() ->
                guiRouter.showOverlayDialog(title, content, "errorDialog")
        );
        */
    }


    private void showInfoAlert(String title, String content) {
        /*
        runFx(() ->
                guiRouter.showOverlayDialog(title, content, "infoDialog")
        );
         */
    }

    @Override
    public void onResetAfterDisconnection(){
        runFx(() -> {
            guiContext.setState(GuiState.MAIN_MENU);
            guiRouter.navigateTo(Screen.MAIN_MENU);
        });
    }

    @Override
    public void onPlayerReconnectionAccepted(Totem totem, VirtualGameState gameState) {

        if (totem == null || gameState == null) {
            return;
        }

        GuiState nextState = GuiState.WAITING_TURN;

        List<VirtualTotem> order = gameState.getTotemsOrder();

        if (order != null && !order.isEmpty()) {
            VirtualTotem currentTotem = order.get(0);

            if (currentTotem.compare(totem)) {
                nextState = GuiState.CHOOSING_POSITION;
            }
        }

        GuiState finalNextState = nextState;

        runFx(() -> {
            guiContext.setTotem(totem);
            guiContext.setVirtualGameState(gameState);
            guiContext.setState(finalNextState);

            if (guiContext.getGameStateObservable() != null) {
                guiContext.getGameStateObservable().setModel(gameState);
            }

            guiRouter.navigateTo(Screen.BOARD_GAME);

            showInfoAlert(
                    "Riconnessione riuscita",
                    finalNextState == GuiState.CHOOSING_POSITION
                            ? "Sei rientrato nella partita. È il tuo turno: scegli la posizione."
                            : "Sei rientrato nella partita. Attendi il tuo turno."
            );
        });
    }

    @Override
    public void onReconnectionWaiting() {

        /*
        runFx(() -> {
                guiContext.setState(GuiState.WAITING_FOR_SERVER);
                guiRouter.showOverlayDialog("Reconnection message", "Waiting for reconnection to server", "infoDialog");
        });

         */
    }
}