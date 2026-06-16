package it.polimi.ingsw.am38.client.view.gui;

import it.polimi.ingsw.am38.DTO.PlayerPointDTO;
import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.DTO.TotemDTO;
import it.polimi.ingsw.am38.client.CardDescriptionCatalog;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualBiddingCell;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualPlayerHand;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualPlayerTurn;
import it.polimi.ingsw.am38.client.network.api.ClientFrontend;
import it.polimi.ingsw.am38.client.view.gui.observablemodel.PlayerHandObservable;
import it.polimi.ingsw.am38.database.GameResultEntry;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.exceptions.GuiFrontendInputException;
import it.polimi.ingsw.am38.client.view.gui.observablemodel.TotemObservable;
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
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

public class GuiFrontend implements ClientFrontend {

    // le propriety di rete non vanno in GuiContext, in GuiContext
    // ho solo le variabili del model -> Single Principle Responsability

    // il GuiFrontend aggiorna solo le variabili del model.
    // Non si occupa di cambiare scena
    private GuiContext guiModelContext;
    private GuiNotificationContext guiNotificationContext;
    private GuiRouter guiRouter;

    public GuiFrontend(GuiRouter guiRouter, GuiContext guiContext, GuiNotificationContext guiNotificationContext) {
        this.guiRouter = guiRouter;
        this.guiModelContext = guiContext;
        this.guiNotificationContext = guiNotificationContext;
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
            guiModelContext.setAvailableGames(gameParameters);
        });
    }


    @Override
    public void onSetPosition(VirtualTotem totem, Integer position) {

        VirtualGameState gameState = guiModelContext.getVirtualGameState();
        GuiState state = GuiState.WAITING_TURN; // default

        List<VirtualPlayerTurn> order = gameState.getPlayerTurnOrder();

        if (order != null && !order.isEmpty()) {

            VirtualPlayerTurn current = order.get(0);

            if (current.getPlayerTotem().compare(guiModelContext.getTotem())) {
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

                if (first.compare(guiModelContext.getTotem())) {
                    state = GuiState.CHOOSING_CARD;
                }
            }
        }

        GuiState finalState = state;

        runFx(() -> {
            guiModelContext.setState(finalState);

            if (guiModelContext.getGameStateObservable() != null &&
                    guiModelContext.getGameStateObservable().getBiddingTrail() != null &&
                    guiModelContext.getGameStateObservable().getBiddingTrail().getBiddingCells() != null) {

                guiModelContext.getGameStateObservable()
                        .getBiddingTrail()
                        .getBiddingCells()
                        .stream()
                        .filter(cell -> cell.getPosition() == position)
                        .findFirst()
                        .ifPresent(cell -> cell.setTotem(new TotemObservable(totem)));
            }

            if(guiModelContext.getVirtualGameState().getPlayerTurnOrder().isEmpty()) {
                guiModelContext.getGameStateObservable().buildOrderPathFromBidding();
            }
        });
    }

    @Override
    public void onRoundEnded(Integer roundNumber) {

        GuiState state;
        if (
                guiModelContext
                        .getVirtualGameState()
                        .getPlayerTurnOrder()
                        .getFirst()
                        .compareTotem(guiModelContext.getTotem())
        ) {

            state = GuiState.CHOOSING_POSITION;

        } else {

            state = GuiState.WAITING_TURN;
        }
        runFx(() -> {
            guiModelContext.setState(state);

            guiModelContext.setRoundNumber(roundNumber);

            guiModelContext.getGameStateObservable()
                    .clearOrderPath();

            guiModelContext.getGameStateObservable()
                    .getBiddingTrail()
                    .clearTrail();

            guiModelContext.getGameStateObservable()
                    .updateFromModel(guiModelContext.getVirtualGameState());
        });
    }

    // quando un altro joina
    @Override
    public void onNewPlayerConnected(VirtualTotem totem) {

        runFx(() -> {
            if (guiRouter.getCurrentScreen() == Screen.BOARD_GAME) {
                return;
            }

            guiModelContext.updatePlayerState(totem, PlayerState.WAITING_FOR_PLAY);

            System.out.println(totem.getPlayerName() + " joined lobby");
        });
    }

    @Override
    public void onStartGame(VirtualGameState gameState) {
        guiModelContext.setVirtualGameState(gameState);

        GuiState state;
        List<VirtualPlayerTurn> order = gameState.getPlayerTurnOrder();

        if (order == null || order.isEmpty()) {
            state = GuiState.WAITING_TURN;
            throw new GuiFrontendInputException("The order is null or empty");
        }

        VirtualPlayerTurn firstTurn = order.get(0);

        if (firstTurn.getPlayerTotem().compare(guiModelContext.getTotem())) {
            state = GuiState.CHOOSING_POSITION;
        } else {
            state = GuiState.WAITING_TURN;
        }

        runFx(() -> {
            guiModelContext.setState(state);

            guiRouter.navigateTo(Screen.BOARD_GAME);

            guiModelContext.getGameStateObservable().setModel(gameState);
        });
    }


    //quando entro in joinLobby
    @Override
    public void onShowPlayerInLobby(Map<VirtualTotem, PlayerState> playerInLobby) {

        runFx(() -> {
            System.out.println("Clicco Refresh: entro in onShowPlayerInLobby");

            guiModelContext.setLobbyPlayersState(playerInLobby);
            if (guiRouter.getCurrentScreen() == null ||
                    guiRouter.getCurrentScreen() != Screen.LOBBY_DETAILS) {
                guiRouter.navigateTo(Screen.LOBBY_DETAILS);
            }
        });
    }

    @Override
    public void onPlayerReconnected(VirtualTotem totem) {
        runFx(() -> {
            guiModelContext.getGameStateObservable()
                    .updateFromModel(guiModelContext.getVirtualGameState());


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
                    buildEventAppliedMessage(events, cardId)
            );
        });
    }

    private String buildEventAppliedMessage(List<EventEffect> events, CardId cardId) {
        StringBuilder message = new StringBuilder();

        message.append(CardDescriptionCatalog.getDescription(cardId))
                .append(" è stato attivato!");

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

    private Integer getReturningOrderPathFood() {
        VirtualGameState gameState = guiModelContext.getVirtualGameState();

        if (gameState == null
                || gameState.getPlayerHands() == null
                || gameState.getPlayerTurnOrder() == null) {
            return null;
        }

        int numberOfPlayers = gameState.getPlayerHands().size();
        int remainingTotems = gameState.getPlayerTurnOrder().size();

        int returningPosition = numberOfPlayers - remainingTotems - 1;

        return getOrderPathFoodByPosition(numberOfPlayers, returningPosition);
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


    @Override
    public void onChooseCard(VirtualTotem totem,
                             List<CardId> cards,
                             Integer newFoodPoint,
                             Integer newPrestigePoint) {

        VirtualGameState virtualGameState = guiModelContext.getVirtualGameState();

        if (virtualGameState == null) {
            return;
        }

        GuiState nextState = resolveNextStateAfterCardChoice(virtualGameState);

        Integer orderPathFood = getOrderPathFoodForNotification();

        VirtualPlayerHand updatedHand = findPlayerHand(virtualGameState, totem);

        runFx(() -> {

            showInfoAlert(
                    buildChosenCardsTitle(totem),
                    buildChosenCardsMessage(totem, cards, newFoodPoint, newPrestigePoint)
            );

            if (guiModelContext.getGuiState() == GuiState.WAITING_FOR_SERVER) {
                guiModelContext.getGameStateObservable()
                        .buildOrderPathFromBidding();
            }

            guiModelContext.setState(nextState);

            if (updatedHand != null) {
                guiModelContext.getGameStateObservable()
                        .updateSinglePlayerHand(updatedHand);
            }

            updateCardsOnBoard(virtualGameState);

            showOrderPathFoodNotification(totem, orderPathFood);
        });
    }

    private GuiState resolveNextStateAfterCardChoice(VirtualGameState gameState) {
        if (gameState == null || gameState.getPlayerTurnOrder() == null) {
            return GuiState.WAITING_FOR_SERVER;
        }

        List<VirtualPlayerTurn> order = gameState.getPlayerTurnOrder();

        if (order.isEmpty()) {
            return GuiState.WAITING_FOR_SERVER;
        }

        VirtualPlayerTurn currentTurn = order.get(0);

        if (currentTurn.getPlayerTotem().compare(guiModelContext.getTotem())) {
            return resolveCardChoiceState(currentTurn.getTurnType());
        }

        return GuiState.WAITING_TURN;
    }

    private VirtualPlayerHand findPlayerHand(VirtualGameState gameState, VirtualTotem totem) {
        if (gameState == null || gameState.getPlayerHands() == null || totem == null) {
            return null;
        }

        return gameState.getPlayerHands()
                .stream()
                .filter(hand -> hand != null && hand.getTotem() != null)
                .filter(hand -> hand.getTotem().equals(totem))
                .findFirst()
                .orElse(null);
    }

    private void updateCardsOnBoard(VirtualGameState virtualGameState) {
        if (virtualGameState == null
                || virtualGameState.getCardOnBoard() == null
                || guiModelContext.getGameStateObservable() == null
                || guiModelContext.getGameStateObservable().getCardOnBoard() == null) {
            return;
        }

        guiModelContext.getGameStateObservable()
                .getCardOnBoard()
                .updateFromModel(virtualGameState.getCardOnBoard());
    }

    private Integer getOrderPathFoodForNotification() {
        if (hasAnyPlayerExtraTurnBuilding()) {
            return null;
        }

        return getReturningOrderPathFood();
    }

    private boolean hasAnyPlayerExtraTurnBuilding() {
        VirtualGameState gameState = guiModelContext.getVirtualGameState();

        if (gameState == null || gameState.getPlayerHands() == null) {
            return false;
        }

        return gameState.getPlayerHands()
                .stream()
                .filter(hand -> hand != null && hand.getPlayerCard() != null)
                .anyMatch(this::hasExtraTurnBuilding);
    }

    private boolean hasExtraTurnBuilding(VirtualPlayerHand hand) {
        if (hand == null || hand.getPlayerCard() == null) {
            return false;
        }

        return hand.getPlayerCard()
                .stream()
                .anyMatch(CardId.BUILDING_E3_EXTRA_CARD_ONDRAW_COST_9_PRESTIGE_3::equals
                );
    }


    private String buildChosenCardsTitle(VirtualTotem totem) {
        if (totem != null && totem.compare(guiModelContext.getTotem())) {
            return "Cards chosen";
        }

        return "Cards chosen by " + safePlayerName(totem);
    }

    private boolean hasUpdatedPoints(Integer newFoodPoint, Integer newPrestigePoint) {
        return !newFoodPoint.equals(0) || !newPrestigePoint.equals(0);
    }

    private String buildChosenCardsMessage(VirtualTotem totem,
                                           List<CardId> cards,
                                           Integer newFoodPoint,
                                           Integer newPrestigePoint) {

        StringBuilder message = new StringBuilder();

        VirtualPlayerHand playerHand = guiModelContext
                .getVirtualGameState()
                .getPlayerHands()
                .stream()
                .filter(hand -> hand.getTotem().equals(totem))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "No player hand found for totem: " + totem
                ));

        Integer deltaFood =
                playerHand.getVirtualScoringTable().getFoodPoints().getValue()
                        - newFoodPoint;

        Integer deltaPrestige =
                playerHand.getVirtualScoringTable().getPrestigePoints().getValue()
                        - newPrestigePoint;

        if (totem != null && totem.compare(guiModelContext.getTotem())) {
            message.append("You chose:");
        } else {
            message.append(safePlayerName(totem)).append(" chose:");
        }

        if (cards == null || cards.isEmpty()) {
            message.append("\n- No cards.");
        } else {
            for (CardId cardId : cards) {
                message.append("\n- ")
                        .append(CardDescriptionCatalog.getDescription(cardId));
            }
        }

        if (hasUpdatedPoints(deltaFood, deltaPrestige)) {
            message.append("\n\nUpdated points gained:");

            if (newFoodPoint != 0) {
                message.append("\nFood: ").append(newFoodPoint);
            }

            if (newPrestigePoint != 0) {
                message.append("\nPrestige: ").append(newPrestigePoint);
            }
        }

        return message.toString();
    }

    private String safePlayerName(VirtualTotem totem) {
        if (totem == null || totem.getPlayerName() == null) {
            return "Unknown player";
        }

        return totem.getPlayerName();
    }

    /**
     * Shows the food bonus or penalty gained from the Order Path.
     *
     * @param totem the totem of the player who returned to the Order Path
     * @param food the food bonus or penalty
     */
    private void showOrderPathFoodNotification(VirtualTotem totem, Integer food) {
        if (food == null || food == 0) {
            return;
        }

        if (food > 0) {
            showInfoAlert(
                    "Order Path",
                    totem.getPlayerName() + " gained " + food + " food from the Order Path."
            );
        } else {
            showInfoAlert(
                    "Order Path",
                    totem.getPlayerName() + " must pay 1 food. If they have no food, they lose 2 prestige points."
            );
        }
    }

    // ==========================================
    // 4. FINE PARTITA
    // ==========================================

    @Override
    public void onEndGame(Integer roundNumber, ScoringResultsDTO scoringResults) {
        runFx(() -> {
            guiModelContext.setRoundNumber(roundNumber);
            guiModelContext.setRunning(false);

            showInfoAlert(
                    "Fine Partita",
                    buildEndGameMessage(scoringResults)
            );
        });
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


    @Override
    public void onDatabaseScoring(List<GameResultEntry> scoringResults) {
        runFx(() -> {
            guiModelContext.setScoringResultsContext(scoringResults);
        });
    }

    @Override
    public void onPlayerDisconnected(VirtualTotem totem, GamePhase gamePhase) {


        runFx(() -> {
            if (gamePhase == GamePhase.IN_LOBBY) {
                showInfoAlert("Disconnessione", "Il player "+ totem.getPlayerName()+ " si è disconnesso dalla lobby.");
                return;
            }

            VirtualGameState gameState = guiModelContext.getVirtualGameState();
            List<VirtualPlayerTurn> order = gameState.getPlayerTurnOrder();

            if (order == null || order.isEmpty()) {
                showInfoAlert("Disconnessione", "Il player "+ totem.getPlayerName()+" si è disconnesso dalla partita. Aspetta il turno di un altro giocatore.");
                guiModelContext.setState(GuiState.WAITING_TURN);
                return;
            }

            VirtualPlayerTurn current = order.get(0);

            if (current.getPlayerTotem().compare(guiModelContext.getTotem())) {
                if (gamePhase == GamePhase.POSITION) {
                    showInfoAlert(
                            "Disconnessione",
                            "Il player " + totem.getPlayerName()
                                    + " si è disconnesso dalla partita. Adesso tocca scegliere a te la posizione."
                    );

                    guiModelContext.setState(GuiState.CHOOSING_POSITION);

                } else {
                    GuiState nextState = resolveCardChoiceState(current.getTurnType());

                    showInfoAlert(
                            "Disconnessione",
                            nextState == GuiState.EXTRA_CARD_TURN
                                    ? "Il player " + totem.getPlayerName()
                                      + " si è disconnesso dalla partita. Adesso tocca a te: turno extra, puoi scegliere solo carte dalla riga superiore."
                                    : "Il player " + totem.getPlayerName()
                                      + " si è disconnesso dalla partita. Adesso tocca a te scegliere le carte."
                    );

                    guiModelContext.setState(nextState);
                }

            } else {

                showInfoAlert("Disconnessione","Il player " + totem.getPlayerName() + " si è disconnesso dalla partita. Aspetta il turno di un altro giocatore");
                guiModelContext.setState(GuiState.WAITING_TURN);
            }

            guiModelContext.getGameStateObservable()
                    .getBiddingTrail()
                    .updateFromModel(gameState.getBiddingTrail());
        });
    }

    // quando da gui clicco su ready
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
                    if (isCurrentlyExtraCardTurn()) {
                        guiModelContext.setState(GuiState.EXTRA_CARD_TURN);
                    } else {
                        guiModelContext.setState(GuiState.CHOOSING_CARD);
                    }
                }

                case NO_CURRENT_PLAYER -> {
                    guiModelContext.setState(GuiState.WAITING_TURN);
                }

                case NO_VALID_POSITION -> {
                    guiModelContext.setState(GuiState.CHOOSING_POSITION);
                }

                default -> System.err.println("Errore non gestito: " + gameException.getErrorType());
            }
        });

    }

    private boolean isCurrentlyExtraCardTurn() {
        VirtualGameState gameState = guiModelContext.getVirtualGameState();

        if (gameState == null || gameState.getPlayerTurnOrder() == null || gameState.getPlayerTurnOrder().isEmpty()) {
            return false;
        }

        VirtualPlayerTurn currentTurn = gameState.getPlayerTurnOrder().get(0);

        return currentTurn.getTurnType() == TurnType.EXTRA;
    }

    @Override
    public void onSocketConnectionError() {

        System.out.println("Connection lost → HARD RESTART (new JVM)");

        try {
            String javaHome = System.getProperty("java.home");
            String javaBin = javaHome + File.separator + "bin" + File.separator + "java";

            String modulePath = System.getProperty("jdk.module.path");
            if (modulePath == null) {
                modulePath = System.getProperty("java.class.path");
            }

            new ProcessBuilder(
                    javaBin,
                    "-p",
                    modulePath,
                    "-m",
                    "it.polimi.ingsw.am38/it.polimi.ingsw.am38.ClientApplication"
            ).inheritIO().start();

        } catch (Exception e) {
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

    @Override
    public void onConnectionError(ConnectionErrorType errorType) {
        runFx(() -> {
            showErrorAlert("Errore di Connessione",
                    "Errore: " + errorType);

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

    // ==========================================
    // ALERT
    // ==========================================


    private void showErrorAlert(String title, String content) {

        runFx(() ->
                guiNotificationContext.triggerNotification(title, content)
        );

    }


    private void showInfoAlert(String title, String content) {
        runFx(() ->
                guiNotificationContext.triggerNotification(title, content)
        );

    }

    @Override
    public void onResetAfterDisconnection(){
        runFx(() -> {
            guiModelContext.setState(GuiState.MAIN_MENU);
            guiRouter.navigateTo(Screen.MAIN_MENU);
        });
    }

    @Override
    public void onPlayerReconnectionAccepted(Totem totem, VirtualGameState gameState) {

        if (totem == null || gameState == null) {
            return;
        }

        GuiState nextState = GuiState.WAITING_TURN;

        List<VirtualPlayerTurn> order = gameState.getPlayerTurnOrder();

        if (order != null && !order.isEmpty()) {
            VirtualPlayerTurn firstTurn = order.get(0);

            if (firstTurn.getPlayerTotem().compare(totem)) {
                nextState = GuiState.CHOOSING_POSITION;
            }
        }

        GuiState finalNextState = nextState;

        runFx(() -> {
            guiModelContext.setTotem(totem);
            guiModelContext.setVirtualGameState(gameState);
            guiModelContext.setState(finalNextState);

            if (guiModelContext.getGameStateObservable() != null) {
                guiModelContext.getGameStateObservable().setModel(gameState);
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
        runFx(() -> {

                guiModelContext.setState(GuiState.WAITING_FOR_SERVER);
                guiNotificationContext.triggerNotification("Reconnection message", "Waiting for reconnection to server");

        });

    }

    @Override
    public void onNewPlayerOrder(List<VirtualPlayerTurn> playerOrder) {
        runFx(() -> {
            guiModelContext.setState(GuiState.WAITING_FOR_SERVER);
            if (guiModelContext.getGameStateObservable() != null) {
                guiModelContext.getGameStateObservable().setTotemsOrder(playerOrder.stream().map(VirtualPlayerTurn::getPlayerTotem).toList());
            }
        });
    }

    private GuiState resolveCardChoiceState(TurnType turnType) {
        if (turnType == TurnType.EXTRA) {
            return GuiState.EXTRA_CARD_TURN;
        }
        else {
            return GuiState.CHOOSING_CARD;
        }
    }
}