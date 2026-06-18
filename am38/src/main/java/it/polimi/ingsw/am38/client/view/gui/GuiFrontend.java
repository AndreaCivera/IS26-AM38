package it.polimi.ingsw.am38.client.view.gui;

import it.polimi.ingsw.am38.DTO.PlayerPointDTO;
import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.DTO.TotemDTO;
import it.polimi.ingsw.am38.client.CardDescriptionCatalog;
import it.polimi.ingsw.am38.client.network.api.ClientFrontend;
import it.polimi.ingsw.am38.client.network.virtualmodel.*;
import it.polimi.ingsw.am38.client.view.gui.observablemodel.PlayerHandObservable;
import it.polimi.ingsw.am38.client.view.gui.observablemodel.TotemObservable;
import it.polimi.ingsw.am38.database.GameResultEntry;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.exceptions.GuiFrontendInputException;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.model.card.CardId;
import it.polimi.ingsw.am38.model.gamestate.TurnType;
import it.polimi.ingsw.am38.model.turnmachine.GamePhase;
import it.polimi.ingsw.am38.network.GameParameters;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;
import javafx.application.Platform;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class GuiFrontend implements ClientFrontend {

    private final GuiContext guiModelContext;
    private final GuiNotificationContext guiNotificationContext;
    private final GuiRouter guiRouter;

    public GuiFrontend(
            GuiRouter guiRouter,
            GuiContext guiContext,
            GuiNotificationContext guiNotificationContext
    ) {
        if (guiRouter == null) {
            throw new IllegalArgumentException("guiRouter cannot be null");
        }
        if (guiContext == null) {
            throw new IllegalArgumentException("guiContext cannot be null");
        }
        if (guiNotificationContext == null) {
            throw new IllegalArgumentException("guiNotificationContext cannot be null");
        }

        this.guiRouter = guiRouter;
        this.guiModelContext = guiContext;
        this.guiNotificationContext = guiNotificationContext;
    }

    /* =========================================================
     * FX HELPERS
     * ========================================================= */

    private void runFx(Runnable action) {
        if (Platform.isFxApplicationThread()) {
            action.run();
        } else {
            Platform.runLater(action);
        }
    }

    private void showInfoAlert(String title, String content) {
        runFx(() -> guiNotificationContext.triggerNotification(title, content));
    }

    private void showErrorAlert(String title, String content) {
        runFx(() -> guiNotificationContext.triggerNotification(title, content));
    }

    /* =========================================================
     * TURN / STATE RESOLUTION
     * ========================================================= */

    private boolean isMyTotem(VirtualTotem totem) {
        if (totem == null || guiModelContext.getTotem() == null) {
            return false;
        }
        return totem.compare(guiModelContext.getTotem());
    }

    /**
     * Restituisce il prossimo giocatore che deve scegliere la posizione.
     * Usa la stessa logica della CLI: il turno di posizione si basa su getTotemInOrder().
     */
    private VirtualTotem getCurrentPositionPlayer(VirtualGameState gameState) {
        if (gameState == null || gameState.getTotemInOrder() == null || gameState.getTotemInOrder().isEmpty()) {
            return null;
        }
        return gameState.getTotemInOrder().getFirst();
    }

    /**
     * Restituisce il prossimo giocatore che deve scegliere carte.
     */
    private VirtualPlayerTurn getCurrentCardTurn(VirtualGameState gameState) {
        if (gameState == null || gameState.getPlayerTurnOrder() == null || gameState.getPlayerTurnOrder().isEmpty()) {
            return null;
        }
        return gameState.getPlayerTurnOrder().getFirst();
    }

    private GuiState resolveCardChoiceState(TurnType turnType) {
        return turnType == TurnType.EXTRA
                ? GuiState.EXTRA_CARD_TURN
                : GuiState.CHOOSING_CARD;
    }

    /**
     * Stato da usare durante la fase di posizionamento.
     */
    private GuiState resolveStateForPositionPhase(VirtualGameState gameState) {
        VirtualTotem currentPositionPlayer = getCurrentPositionPlayer(gameState);

        if (currentPositionPlayer == null) {
            return GuiState.WAITING_FOR_SERVER;
        }

        return isMyTotem(currentPositionPlayer)
                ? GuiState.CHOOSING_POSITION
                : GuiState.WAITING_TURN;
    }

    /**
     * Stato da usare durante la fase di scelta carte.
     */
    private GuiState resolveStateForCardPhase(VirtualGameState gameState) {
        VirtualPlayerTurn currentTurn = getCurrentCardTurn(gameState);

        if (currentTurn == null) {
            return GuiState.WAITING_FOR_SERVER;
        }

        return isMyTotem(currentTurn.getPlayerTotem())
                ? resolveCardChoiceState(currentTurn.getTurnType())
                : GuiState.WAITING_TURN;
    }

    /**
     * Metodo centrale per decidere lo stato GUI.
     * Se c'è ancora qualcuno che deve scegliere posizione => POSITION PHASE.
     * Altrimenti, se esiste playerTurnOrder => CARD PHASE.
     * Altrimenti si attende il server.
     */
    private GuiState resolveStateFromGameState(VirtualGameState gameState) {
        VirtualTotem currentPositionPlayer = getCurrentPositionPlayer(gameState);
        if (currentPositionPlayer != null) {
            return resolveStateForPositionPhase(gameState);
        }

        VirtualPlayerTurn currentCardTurn = getCurrentCardTurn(gameState);
        if (currentCardTurn != null) {
            return resolveStateForCardPhase(gameState);
        }

        return GuiState.WAITING_FOR_SERVER;
    }

    private boolean isCurrentlyExtraCardTurn() {
        VirtualPlayerTurn currentTurn = getCurrentCardTurn(guiModelContext.getVirtualGameState());
        return currentTurn != null && currentTurn.getTurnType() == TurnType.EXTRA;
    }

    /* =========================================================
     * MODEL / OBSERVABLE HELPERS
     * ========================================================= */

    private void updateWholeObservableGame() {
        if (guiModelContext.getGameStateObservable() != null
                && guiModelContext.getVirtualGameState() != null) {
            guiModelContext.getGameStateObservable().updateFromModel(guiModelContext.getVirtualGameState());
        }
    }

    private void updateBiddingTrailFromModel() {
        if (guiModelContext.getGameStateObservable() != null
                && guiModelContext.getGameStateObservable().getBiddingTrail() != null
                && guiModelContext.getVirtualGameState() != null
                && guiModelContext.getVirtualGameState().getBiddingTrail() != null) {
            guiModelContext.getGameStateObservable()
                    .getBiddingTrail()
                    .updateFromModel(guiModelContext.getVirtualGameState().getBiddingTrail());
        }
    }

    private void updateSinglePlacedTotemOnBidding(VirtualTotem totem, Integer position) {
        if (totem == null || position == null) {
            return;
        }

        if (guiModelContext.getGameStateObservable() == null
                || guiModelContext.getGameStateObservable().getBiddingTrail() == null
                || guiModelContext.getGameStateObservable().getBiddingTrail().getBiddingCells() == null) {
            return;
        }

        guiModelContext.getGameStateObservable()
                .getBiddingTrail()
                .getBiddingCells()
                .stream()
                .filter(cell -> Objects.equals(cell.getPosition(), position))
                .findFirst()
                .ifPresent(cell -> cell.setTotem(new TotemObservable(totem)));
    }

    private VirtualPlayerHand findPlayerHand(VirtualGameState gameState, VirtualTotem totem) {
        if (gameState == null || gameState.getPlayerHands() == null || totem == null) {
            return null;
        }

        return gameState.getPlayerHands()
                .stream()
                .filter(Objects::nonNull)
                .filter(hand -> hand.getTotem() != null)
                .filter(hand -> hand.getTotem().equals(totem))
                .findFirst()
                .orElse(null);
    }

    private void updateSinglePlayerHand(VirtualPlayerHand hand) {
        if (hand == null || guiModelContext.getGameStateObservable() == null) {
            return;
        }

        guiModelContext.getGameStateObservable().updateSinglePlayerHand(hand);
    }

    private void updateCardsOnBoard() {
        if (guiModelContext.getVirtualGameState() == null
                || guiModelContext.getVirtualGameState().getCardOnBoard() == null
                || guiModelContext.getGameStateObservable() == null
                || guiModelContext.getGameStateObservable().getCardOnBoard() == null) {
            return;
        }

        guiModelContext.getGameStateObservable()
                .getCardOnBoard()
                .updateFromModel(guiModelContext.getVirtualGameState().getCardOnBoard());
    }

    private void refreshAllPlayerScores() {
        VirtualGameState virtualGameState = guiModelContext.getVirtualGameState();

        if (virtualGameState == null
                || virtualGameState.getPlayerHands() == null
                || guiModelContext.getGameStateObservable() == null
                || guiModelContext.getGameStateObservable().getPlayerHands() == null) {
            return;
        }

        for (PlayerHandObservable observableHand : guiModelContext.getGameStateObservable().getPlayerHands()) {
            if (observableHand == null || observableHand.getTotem() == null) {
                continue;
            }

            VirtualPlayerHand modelHand = virtualGameState.getPlayerHands()
                    .stream()
                    .filter(Objects::nonNull)
                    .filter(hand -> hand.getTotem() != null)
                    .filter(hand -> hand.getTotem().getPlayerName().equals(observableHand.getTotem().getPlayerName()))
                    .findFirst()
                    .orElse(null);

            if (modelHand == null || modelHand.getScoringTable() == null) {
                continue;
            }

            if (observableHand.getScoringTable() != null) {
                observableHand.getScoringTable().updateFromModel(modelHand.getScoringTable());
            } else {
                observableHand.updateFromModel(modelHand);
            }
        }
    }

    /* =========================================================
     * LOBBY
     * ========================================================= */

    @Override
    public void onConnectionToLobby(List<GameParameters> gameParameters) {
        runFx(() -> guiModelContext.setAvailableGames(gameParameters));
    }

    @Override
    public void onShowPlayerInLobby(Map<VirtualTotem, PlayerState> playerInLobby) {
        runFx(() -> {
            guiModelContext.setLobbyPlayersState(playerInLobby);

            if (guiRouter.getCurrentScreen() != Screen.LOBBY_DETAILS) {
                guiRouter.navigateTo(Screen.LOBBY_DETAILS);
            }
        });
    }

    @Override
    public void onNewPlayerConnected(VirtualTotem totem) {
        runFx(() -> {
            if (guiRouter.getCurrentScreen() == Screen.BOARD_GAME) {
                return;
            }

            guiModelContext.updatePlayerState(totem, PlayerState.WAITING_FOR_PLAY);
        });
    }

    @Override
    public void onNewPlayerState(PlayerState playerState, VirtualTotem totem) {
        runFx(() -> {
            guiModelContext.updatePlayerState(totem, playerState);

            if (guiModelContext.isMyTotem(totem)) {
                guiModelContext.setReady(playerState == PlayerState.READY_TO_PLAY);
            }
        });
    }

    @Override
    public void onAcceptedConnection(Totem totem) {
        runFx(() -> guiModelContext.setTotem(totem));
    }

    /* =========================================================
     * GAME START / PHASE CHANGES
     * ========================================================= */

    @Override
    public void onStartGame(VirtualGameState gameState) {
        if (gameState == null) {
            return;
        }

        runFx(() -> {
            guiModelContext.setVirtualGameState(gameState);

            GuiState state;
            List<VirtualTotem> order = gameState.getTotemInOrder();

            if (order == null || order.isEmpty()) {
                throw new GuiFrontendInputException("The order is null or empty");
            }

            VirtualTotem firstTotem = order.get(0);

            if (firstTotem.compare(guiModelContext.getTotem())) {
                state = GuiState.CHOOSING_POSITION;
            } else {
                state = GuiState.WAITING_TURN;
            }

            guiModelContext.setState(state);

            if (guiModelContext.getGameStateObservable() != null) {
                guiModelContext.getGameStateObservable().setModel(gameState);
            }

            guiRouter.navigateTo(Screen.BOARD_GAME);
        });
    }

    @Override
    public void onSetPosition(VirtualTotem totem, Integer position) {
        runFx(() -> {
            VirtualGameState gameState = guiModelContext.getVirtualGameState();

            updateSinglePlacedTotemOnBidding(totem, position);

            GuiState nextState = gameState == null
                    ? GuiState.WAITING_FOR_SERVER
                    : resolveStateForPositionPhase(gameState);

            guiModelContext.setState(nextState);
        });
    }

    /**
     * Questo callback è fondamentale:
     * da qui parte davvero la fase di scelta carte,
     * quindi qui va decisa la CHOOSING_CARD / EXTRA_CARD_TURN / WAITING_TURN.
     */
    @Override
    public void onNewPlayerOrder(List<VirtualPlayerTurn> playerOrder) {
        runFx(() -> {
            VirtualGameState gameState = guiModelContext.getVirtualGameState();

            GuiState nextState = GuiState.WAITING_FOR_SERVER;

            if (playerOrder != null && !playerOrder.isEmpty()) {
                VirtualPlayerTurn first = playerOrder.getFirst();

                nextState = isMyTotem(first.getPlayerTotem())
                        ? resolveCardChoiceState(first.getTurnType())
                        : GuiState.WAITING_TURN;

                if (first.getTurnType() == TurnType.EXTRA) {
                    guiModelContext.setExtraTurnPlayer(first.getPlayerTotem());
                } else {
                    guiModelContext.setExtraTurnPlayer(null);
                }
            } else {
                guiModelContext.setExtraTurnPlayer(null);
            }

            guiModelContext.setState(nextState);

            if (guiModelContext.getGameStateObservable() != null) {
                guiModelContext.getGameStateObservable().setTotemsOrder(
                        playerOrder == null
                                ? List.of()
                                : playerOrder.stream()
                                .map(VirtualPlayerTurn::getPlayerTotem)
                                .toList()
                );
            }

            if (gameState != null) {
                updateWholeObservableGame();
            }
        });
    }

    @Override
    public void onRoundEnded(Integer roundNumber) {
        runFx(() -> {
            VirtualGameState gameState = guiModelContext.getVirtualGameState();
            GuiState nextState = resolveStateForPositionPhase(gameState);

            guiModelContext.setRoundNumber(roundNumber);
            guiModelContext.setState(nextState);

            if (guiModelContext.getGameStateObservable() != null) {
                updateWholeObservableGame();
            }

            if (gameState == null || gameState.getPlayerTurnOrder() == null
                    || guiModelContext.getGameStateObservable() == null) {
                return;
            }

            List<VirtualPlayerTurn> list = new ArrayList<>(gameState.getPlayerTurnOrder());

            list.removeIf(x -> x == null || x.getTurnType() != TurnType.REGULAR);

            List<VirtualTotem> totems = new ArrayList<>();
            for (VirtualPlayerTurn p : list) {
                totems.add(p.getPlayerTotem());
            }
            guiModelContext.getGameStateObservable().buildOrderPathFromOrder(totems);
        });
    }

    /* =========================================================
     * CARD CHOICE / EVENTS
     * ========================================================= */

    @Override
    public void onChooseCard(VirtualTotem totem, List<CardId> cards, Integer newFoodPoint, Integer newPrestigePoint) {
        runFx(() -> {
            VirtualGameState gameState = guiModelContext.getVirtualGameState();

            if (gameState == null) {
                return;
            }

            boolean extraCardTurn = isExtraCardTurn(totem);

            VirtualPlayerHand updatedHand = findPlayerHand(gameState, totem);
            GuiState nextState = resolveStateForCardPhase(gameState);

            Integer orderPathFood = extraCardTurn
                    ? null
                    : getReturningOrderPathFood(totem);

            showInfoAlert(
                    buildChosenCardsTitle(totem),
                    buildChosenCardsMessage(totem, cards, newFoodPoint, newPrestigePoint)
            );

            guiModelContext.setState(nextState);

            updateSinglePlayerHand(updatedHand);
            updateCardsOnBoard();

            showOrderPathFoodNotification(totem, orderPathFood);

            rememberNextExtraTurnPlayer();
        });
    }

    private void rememberNextExtraTurnPlayer() {
        VirtualGameState gameState = guiModelContext.getVirtualGameState();

        if (gameState == null
                || gameState.getPlayerTurnOrder() == null
                || gameState.getPlayerTurnOrder().isEmpty()) {
            guiModelContext.setExtraTurnPlayer(null);
            return;
        }

        VirtualPlayerTurn nextTurn = gameState.getPlayerTurnOrder().getFirst();

        if (nextTurn != null && nextTurn.getTurnType() == TurnType.EXTRA) {
            guiModelContext.setExtraTurnPlayer(nextTurn.getPlayerTotem());
        } else {
            guiModelContext.setExtraTurnPlayer(null);
        }
    }

    private boolean isExtraCardTurn(VirtualTotem totem) {
        VirtualTotem extraTurnPlayer = guiModelContext.getExtraTurnPlayer();

        if (extraTurnPlayer == null || totem == null) {
            return false;
        }

        if (extraTurnPlayer.getColorType() != null
                && totem.getColorType() != null
                && extraTurnPlayer.getColorType().equals(totem.getColorType())) {
            return true;
        }

        return extraTurnPlayer.getPlayerName() != null
                && totem.getPlayerName() != null
                && extraTurnPlayer.getPlayerName().equalsIgnoreCase(totem.getPlayerName());
    }

    @Override
    public void onEventApplied(List<EventEffect> events, CardId cardId) {
        runFx(() -> {
            refreshAllPlayerScores();
            showInfoAlert("Applicazione eventi", buildEventAppliedMessage(events, cardId));
        });
    }

    /* =========================================================
     * END GAME
     * ========================================================= */

    @Override
    public void onEndGame(Integer roundNumber, ScoringResultsDTO scoringResults) {
        runFx(() -> {
            guiModelContext.setRoundNumber(roundNumber);
            guiModelContext.setRunning(false);
            guiModelContext.setState(GuiState.WAITING_FOR_SERVER);

            showInfoAlert("Fine Partita", buildEndGameMessage(scoringResults));
        });
    }

    @Override
    public void onDatabaseScoring(List<GameResultEntry> scoringResults) {
        runFx(() -> guiModelContext.setScoringResultsContext(scoringResults));
    }

    /* =========================================================
     * DISCONNECTION / RECONNECTION
     * ========================================================= */

    @Override
    public void onPlayerDisconnected(VirtualTotem totem, GamePhase gamePhase) {
        runFx(() -> {
            if (gamePhase == GamePhase.IN_LOBBY) {
                showInfoAlert("Disconnessione",
                        "Il player " + safePlayerName(totem) + " si è disconnesso dalla lobby.");
                return;
            }

            VirtualGameState gameState = guiModelContext.getVirtualGameState();
            GuiState nextState = resolveStateFromGameState(gameState);

            String message;
            if (nextState == GuiState.CHOOSING_POSITION) {
                message = "Il player " + safePlayerName(totem)
                        + " si è disconnesso dalla partita. Adesso tocca a te scegliere la posizione.";
            } else if (nextState == GuiState.CHOOSING_CARD) {
                message = "Il player " + safePlayerName(totem)
                        + " si è disconnesso dalla partita. Adesso tocca a te scegliere le carte.";
            } else if (nextState == GuiState.EXTRA_CARD_TURN) {
                message = "Il player " + safePlayerName(totem)
                        + " si è disconnesso dalla partita. Adesso tocca a te: turno extra, puoi scegliere solo carte dalla riga superiore.";
            } else {
                message = "Il player " + safePlayerName(totem)
                        + " si è disconnesso dalla partita. Attendi il turno di un altro giocatore.";
            }

            guiModelContext.setState(nextState);
            updateBiddingTrailFromModel();
            updateWholeObservableGame();

            showInfoAlert("Disconnessione", message);
        });
    }

    @Override
    public void onPlayerReconnected(VirtualTotem totem) {
        runFx(() -> {
            updateWholeObservableGame();

            showInfoAlert(
                    "Riconnessione",
                    safePlayerName(totem) + " si è riconnesso! Sarà l'ultimo ad eseguire la prossima mossa."
            );
        });
    }

    @Override
    public void onResetAfterDisconnection() {
        runFx(() -> {
            if(guiModelContext.getGuiState() == GuiState.GAME_OVER) {
                guiRouter.navigateTo(Screen.SCOREBOARD);
                return;
            }
            guiModelContext.setState(GuiState.MAIN_MENU);
            guiRouter.navigateTo(Screen.MAIN_MENU);
        });
    }

    @Override
    public void onPlayerReconnectionAccepted(Totem totem, VirtualGameState gameState) {
        if (totem == null || gameState == null) {
            return;
        }

        runFx(() -> {
            guiModelContext.setTotem(totem);
            guiModelContext.setVirtualGameState(gameState);

            GuiState nextState = resolveStateFromGameState(gameState);
            guiModelContext.setState(nextState);

            guiRouter.navigateTo(Screen.BOARD_GAME);

            String message = switch (nextState) {
                case CHOOSING_POSITION -> "Sei rientrato nella partita. È il tuo turno: scegli la posizione.";
                case CHOOSING_CARD -> "Sei rientrato nella partita. È il tuo turno: scegli le carte.";
                case EXTRA_CARD_TURN -> "Sei rientrato nella partita. È il tuo turno extra: puoi scegliere solo dalla riga superiore.";
                default -> "Sei rientrato nella partita. Attendi il tuo turno.";
            };

            showInfoAlert("Riconnessione riuscita", message);
        });
    }

    @Override
    public void onReconnectionWaiting() {
        runFx(() -> {
            guiModelContext.setState(GuiState.WAITING_FOR_SERVER);
            guiNotificationContext.triggerNotification(
                    "Reconnection message",
                    "Waiting for reconnection to server"
            );
        });
    }

    /* =========================================================
     * ERRORS
     * ========================================================= */

    @Override
    public void onGameException(GameException gameException) {
        if (gameException == null) {
            return;
        }

        runFx(() -> {
            showErrorAlert(
                    "Errore di gioco",
                    gameException.getErrorType().name().toUpperCase() + " : " + gameException.getMessage()
            );

            switch (gameException.getErrorType()) {
                case NO_ACTION_ALLOWED -> {
                    // non cambio stato
                }

                case NO_CURRENT_PLAYER -> guiModelContext.setState(GuiState.WAITING_TURN);

                case NO_VALID_POSITION -> guiModelContext.setState(GuiState.CHOOSING_POSITION);

                case NO_VALID_DRAWN_CARD, NOT_ENOUGH_FOOD_FOR_BUILDING -> {
                    if (isCurrentlyExtraCardTurn()) {
                        guiModelContext.setState(GuiState.EXTRA_CARD_TURN);
                    } else {
                        guiModelContext.setState(GuiState.CHOOSING_CARD);
                    }
                }

                default -> {
                    guiModelContext.setState(resolveStateFromGameState(guiModelContext.getVirtualGameState()));
                }
            }
        });
    }

    @Override
    public void onConnectionError(ConnectionErrorType errorType) {
        runFx(() -> {
            showErrorAlert("Errore di Connessione", "Errore: " + errorType);

            switch (errorType) {
                case PLAYER_ALREADY_CONNECTED,
                     PLAYER_PARAMETERS_ALREADY_CHOSEN,
                     PLAYER_NOT_IN_GAME -> {
                    guiModelContext.setState(GuiState.LOBBY);
                    guiRouter.navigateTo(Screen.LOBBY_DETAILS);
                }

                case LOBBY_FULL,
                     PLAYER_REQUEST_FAILED_SERVER_SIDE,
                     GAME_LOBBY_NOT_FOUND,
                     RECONNECTION_FAILED -> {
                    guiModelContext.setState(GuiState.MAIN_MENU);
                    guiRouter.navigateTo(Screen.MAIN_MENU);
                }
            }
        });
    }

    @Override
    public void onSocketConnectionError() {
        System.out.println("Connection lost → HARD RESTART (new JVM)");

        try {
            restartClientJvm();
        } catch (IOException e) {
            e.printStackTrace();
        }

        System.exit(0);
    }

    @Override
    public void onRmiConnectionError() {
        System.out.println("Connessione RMI persa → HARD RESTART (new JVM)");

        try {
            restartClientJvm();
        } catch (IOException e) {
            e.printStackTrace();
        }

        System.exit(0);
    }

    private void restartClientJvm() throws IOException {
        String javaHome = System.getProperty("java.home");
        String javaBin = javaHome + File.separator + "bin" + File.separator + "java";

        String modulePath = System.getProperty("jdk.module.path");
        String classPath = System.getProperty("java.class.path");

        ProcessBuilder builder;

        if (modulePath != null && !modulePath.isBlank()) {
            builder = new ProcessBuilder(
                    javaBin,
                    "-p",
                    modulePath,
                    "-m",
                    "it.polimi.ingsw.am38/it.polimi.ingsw.am38.ClientApplication"
            );
        } else {
            builder = new ProcessBuilder(
                    javaBin,
                    "-cp",
                    classPath,
                    "it.polimi.ingsw.am38.ClientApplication"
            );
        }

        builder.inheritIO();
        builder.start();
    }

    /* =========================================================
     * UI MESSAGE BUILDERS
     * ========================================================= */

    private String buildEventAppliedMessage(List<EventEffect> events, CardId cardId) {
        StringBuilder message = new StringBuilder();

        message.append(CardDescriptionCatalog.getDescription(cardId)).append(" è stato attivato!");

        if (events == null || events.isEmpty()) {
            message.append("\n\nNessun effetto applicato.");
            return message.toString();
        }

        message.append("\n\nRiepilogo punteggi:");

        for (EventEffect event : events) {
            message.append("\n- ")
                    .append(event.getTotem().getPlayerName())
                    .append(" -> Cibo: ")
                    .append(event.getNewFoodPoint())
                    .append(" | Prestigio: ")
                    .append(event.getNewPrestigePoint());
        }

        return message.toString();
    }

    private String buildChosenCardsTitle(VirtualTotem totem) {
        if (isMyTotem(totem)) {
            return "Carte scelte";
        }
        return "Carte scelte da " + safePlayerName(totem);
    }

    private String buildChosenCardsMessage(
            VirtualTotem totem,
            List<CardId> cards,
            Integer newFoodPoint,
            Integer newPrestigePoint
    ) {
        StringBuilder message = new StringBuilder();

        VirtualGameState gameState = guiModelContext.getVirtualGameState();

        VirtualPlayerHand playerHand = null;

        if (gameState != null && gameState.getPlayerHands() != null && totem != null) {
            playerHand = gameState.getPlayerHands()
                    .stream()
                    .filter(Objects::nonNull)
                    .filter(hand -> hand.getTotem() != null)
                    .filter(hand -> hand.getTotem().equals(totem))
                    .findFirst()
                    .orElse(null);
        }

        int deltaFood = 0;
        int deltaPrestige = 0;

        if (playerHand != null && playerHand.getVirtualScoringTable() != null) {

            Integer oldFood = null;
            Integer oldPrestige = null;

            if (playerHand.getVirtualScoringTable().getFoodPoints() != null) {
                oldFood = playerHand.getVirtualScoringTable().getFoodPoints().getValue();
            }

            if (playerHand.getVirtualScoringTable().getPrestigePoints() != null) {
                oldPrestige = playerHand.getVirtualScoringTable().getPrestigePoints().getValue();
            }

            if (oldFood != null && newFoodPoint != null) {
                deltaFood = newFoodPoint - oldFood;
            }

            if (oldPrestige != null && newPrestigePoint != null) {
                deltaPrestige = newPrestigePoint - oldPrestige;
            }
        }

        if (isMyTotem(totem)) {
            message.append("Hai scelto:");
        } else {
            message.append(safePlayerName(totem)).append(" ha scelto:");
        }

        if (cards == null || cards.isEmpty()) {
            message.append("\n- Nessuna carta.");
        } else {
            for (CardId cardId : cards) {
                if (cardId == null) {
                    continue;
                }

                message.append("\n- ")
                        .append(CardDescriptionCatalog.getDescription(cardId));
            }
        }

        if (deltaFood != 0 || deltaPrestige != 0) {
            message.append("\n\nPunti ottenuti:");

            if (deltaFood != 0) {
                message.append("\nCibo: ")
                        .append(deltaFood > 0 ? "+" : "")
                        .append(deltaFood);
            }

            if (deltaPrestige != 0) {
                message.append("\nPrestigio: ")
                        .append(deltaPrestige > 0 ? "+" : "")
                        .append(deltaPrestige);
            }
        }

        if (newFoodPoint != null || newPrestigePoint != null) {
            message.append("\n\nTotale aggiornato:");

            if (newFoodPoint != null) {
                message.append("\nCibo totale: ").append(newFoodPoint);
            }

            if (newPrestigePoint != null) {
                message.append("\nPrestigio totale: ").append(newPrestigePoint);
            }
        }

        return message.toString();
    }

    private String buildEndGameMessage(ScoringResultsDTO scoringResults) {
        if (scoringResults == null) {
            return "La partita è terminata, ma i risultati non sono disponibili.";
        }

        StringBuilder message = new StringBuilder();
        message.append("La partita è terminata!");

        message.append("\n\nVincitore/i: ");
        if (scoringResults.winners() == null || scoringResults.winners().isEmpty()) {
            message.append("non disponibile");
        } else {
            message.append(
                    scoringResults.winners()
                            .stream()
                            .map(TotemDTO::getPlayerName)
                            .toList()
            );
        }

        message.append("\n\nPunteggi finali:");
        if (scoringResults.order() == null || scoringResults.order().isEmpty()) {
            message.append("\n- non disponibili");
        } else {
            for (TotemDTO totem : scoringResults.order()) {
                Integer score = findFinalScore(scoringResults, totem);
                message.append("\n- ")
                        .append(totem.getPlayerName())
                        .append(": ")
                        .append(score)
                        .append(" PP");
            }
        }

        message.append("\n\nClassifica:");
        if (scoringResults.order() == null || scoringResults.order().isEmpty()) {
            message.append("\n- non disponibile");
        } else {
            int rank = 1;
            for (TotemDTO totem : scoringResults.order().reversed()) {
                message.append("\n")
                        .append(rank++)
                        .append(". ")
                        .append(totem.getPlayerName())
                        .append(" [")
                        .append(totem.getColorType())
                        .append("]");
            }
        }

        message.append("\n\n\n--- Clicca il pulsante per andare alla schermata dei punteggi ---");

        return message.toString();
    }

    private Integer findFinalScore(ScoringResultsDTO scoringResults, TotemDTO totem) {
        if (scoringResults == null || scoringResults.playerPointDTOS() == null) {
            return 0;
        }

        return scoringResults.playerPointDTOS()
                .stream()
                .filter(playerPoint -> sameTotem(playerPoint.totem(), totem))
                .map(PlayerPointDTO::newPrestigePoint)
                .findFirst()
                .orElse(0);
    }

    private boolean sameTotem(TotemDTO a, TotemDTO b) {
        return a != null
                && b != null
                && a.getColorType() != null
                && a.getColorType().equals(b.getColorType());
    }

    private String safePlayerName(VirtualTotem totem) {
        if (totem == null || totem.getPlayerName() == null) {
            return "Unknown player";
        }
        return totem.getPlayerName();
    }

    /* =========================================================
     * ORDER PATH HELPERS
     * ========================================================= */

    private Integer getReturningOrderPathFood(VirtualTotem totem) {
        VirtualGameState gameState = guiModelContext.getVirtualGameState();

        if (gameState == null
                || gameState.getBiddingTrail() == null
                || gameState.getBiddingTrail().getBiddingCells() == null
                || totem == null) {
            return null;
        }

        List<VirtualBiddingCell> biddingCells = gameState.getBiddingTrail().getBiddingCells();

        int orderPathPlayers = getOrderPathPlayerCount(gameState);
        if (orderPathPlayers <= 0) {
            return null;
        }

        int biddingCellIndex = findBiddingCellIndex(biddingCells, totem);
        if (biddingCellIndex < 0) {
            return null;
        }

        int returningPosition = countOccupiedCellsBefore(biddingCells, biddingCellIndex);

        if (returningPosition < 0 || returningPosition >= orderPathPlayers) {
            return null;
        }

        return getOrderPathFoodByPosition(orderPathPlayers, returningPosition);
    }

    private int findBiddingCellIndex(List<VirtualBiddingCell> biddingCells, VirtualTotem totem) {
        for (int i = 0; i < biddingCells.size(); i++) {
            VirtualBiddingCell cell = biddingCells.get(i);

            if (cell.getTotem() != null && sameVirtualTotem(cell.getTotem(), totem)) {
                return i;
            }
        }

        return -1;
    }

    private int countOccupiedCellsBefore(List<VirtualBiddingCell> biddingCells, int cellIndex) {
        int occupiedBefore = 0;

        for (int i = 0; i < cellIndex; i++) {
            if (biddingCells.get(i).getTotem() != null) {
                occupiedBefore++;
            }
        }

        return occupiedBefore;
    }

    private boolean sameVirtualTotem(VirtualTotem a, VirtualTotem b) {
        if (a == null || b == null) {
            return false;
        }

        if (a.equals(b)) {
            return true;
        }

        if (a.getColorType() != null
                && b.getColorType() != null
                && a.getColorType().equals(b.getColorType())) {
            return true;
        }

        return a.getPlayerName() != null
                && b.getPlayerName() != null
                && a.getPlayerName().equalsIgnoreCase(b.getPlayerName());
    }

    private int getOrderPathPlayerCount(VirtualGameState gameState) {
        if (gameState.getBiddingTrail() != null
                && gameState.getBiddingTrail().getBiddingCells() != null
                && !gameState.getBiddingTrail().getBiddingCells().isEmpty()) {

            int numberOfBiddingCells = gameState.getBiddingTrail().getBiddingCells().size();

            int inferredPlayers = numberOfBiddingCells - 2;

            if (inferredPlayers >= 2 && inferredPlayers <= 5) {
                return inferredPlayers;
            }
        }

        if (gameState.getTotemInOrder() != null && !gameState.getTotemInOrder().isEmpty()) {
            return gameState.getTotemInOrder().size();
        }

        if (gameState.getPlayerHands() != null && !gameState.getPlayerHands().isEmpty()) {
            return gameState.getPlayerHands().size();
        }

        return 0;
    }

    private Integer getOrderPathFoodByPosition(int numberOfPlayers, int position) {
        return switch (numberOfPlayers) {
            case 2 -> switch (position) {
                case 0 -> 1;
                case 1 -> -1;
                default -> 0;
            };
            case 3 -> switch (position) {
                case 0 -> 2;
                case 2 -> -1;
                default -> 0;
            };
            case 4 -> switch (position) {
                case 0 -> 2;
                case 1 -> 1;
                case 3 -> -1;
                default -> 0;
            };
            case 5 -> switch (position) {
                case 0 -> 3;
                case 1 -> 1;
                case 4 -> -1;
                default -> 0;
            };
            default -> 0;
        };
    }

    private void showOrderPathFoodNotification(VirtualTotem totem, Integer food) {
        if (food == null || food == 0) {
            return;
        }

        if (food > 0) {
            showInfoAlert(
                    "Order Path",
                    safePlayerName(totem) + " gained " + food + " food from the Order Path."
            );
        } else {
            showInfoAlert(
                    "Order Path",
                    safePlayerName(totem)
                            + " must pay 1 food. If they have no food, they lose 2 prestige points."
            );
        }
    }
}