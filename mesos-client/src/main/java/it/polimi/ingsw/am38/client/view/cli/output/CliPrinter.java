package it.polimi.ingsw.am38.client.view.cli.output;

import it.polimi.ingsw.am38.DTO.PlayerPointDTO;
import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.DTO.TotemDTO;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualBiddingCell;
import it.polimi.ingsw.am38.client.view.cli.console.CLIConsole;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.CardDescriptionCatalog;
import it.polimi.ingsw.am38.client.view.cli.context.CliContext;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.network.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.DTO.GameResultEntry;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.network.GameParameters;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;
import it.polimi.ingsw.am38.model.card.CardId;

import java.util.List;
import java.util.Map;

/**
 * CLI implementation of {@link UIUpdater}.
 *
 * <p>This class prints server updates, game events, lobby updates, scoring results
 * and errors to the command-line interface through {@link CLIConsole}.</p>
 */
public class CliPrinter implements UIUpdater {

    /**
     * CLI context used to access current player and session information.
     */
    private final CliContext cliContext;

    /**
     * Creates a new CLI printer.
     *
     * @param cliContext the CLI context used to retrieve session data
     * @throws IllegalArgumentException if {@code cliContext} is {@code null}
     */
    public CliPrinter(CliContext cliContext) {
        if (cliContext == null) {
            throw new IllegalArgumentException("cliContext cannot be null");
        }
        this.cliContext = cliContext;
    }

    /**
     * Prints a message when the game starts.
     *
     * @param gameState the virtual game state received from the server
     */
    @Override
    public void onStartGame(VirtualGameState gameState) {
        CLIConsole.println("Game started: " + safeGameName(gameState));
    }

    /**
     * Prints a message when the server accepts the reconnection request and the
     * client is waiting for reconnection activation.
     */
    @Override
    public void onReconnectionWaiting() {
        CLIConsole.println("Server accepted reconnection wait for new turn update...");
    }

    /**
     * Prints a connection error message based on the received error type.
     *
     * @param errorType the connection error type
     */
    @Override
    public void onConnectionException(ConnectionErrorType errorType) {

        CLIConsole.println("Connection error: " + errorType);

        switch (errorType) {
            case PLAYER_ALREADY_CONNECTED -> CLIConsole.println("Player already connected.");
            case LOBBY_FULL -> CLIConsole.println("Lobby is full.");
            case PLAYER_PARAMETERS_ALREADY_CHOSEN -> CLIConsole.println("Player parameters already chosen.");
            case PLAYER_REQUEST_FAILED_SERVER_SIDE -> CLIConsole.println("Request failed server side.");
            case PLAYER_NOT_IN_GAME -> CLIConsole.println("Player is not in game.");
            case GAME_LOBBY_NOT_FOUND -> CLIConsole.println("Game lobby not found.");
            case GAME_ALREADY_STARTED -> CLIConsole.println("Game has already started.");
            case RECONNECTION_FAILED -> CLIConsole.println("Reconnection failed for invalid reconnection token.");
            case DB_CONNECTION_FAILURE -> CLIConsole.println("Leaderboard database is currently unavailable.");
            case LOBBY_ALREADY_EXISTS -> CLIConsole.println("A lobby with that name already exists.");
            case INVALID_LOBBY_PARAMETERS -> CLIConsole.println("Invalid lobby parameters: name must be non-blank and players between 2 and 5.");
            case QUIT_INVALID -> CLIConsole.println("Quit command is not valid in the current state.");
            default -> CLIConsole.println("Unknown connection error.");
        }
    }

    /**
     * Prints a message when the player is accepted into a game.
     *
     * @param totem the totem assigned to the player
     */
    @Override
    public void onAcceptedInGame(Totem totem) {
        CLIConsole.println("Accepted in game as: " + totem.getPlayerName() + " " + totem.getColor());
    }

    /**
     * Prints the position chosen by a player on the bidding trail.
     *
     * @param totem the virtual totem of the player who chose the position
     * @param position the numeric position on the bidding trail
     */
    @Override
    public void onSetPosition(VirtualTotem totem, Integer position) {
        if (totem.compare(cliContext.getTotem())) {
            CLIConsole.println("Your totem is set in position " + cellFromPosition(position));
        } else {
            CLIConsole.println(totem.getPlayerName() + " set position " + cellFromPosition(position));
        }
    }

    /**
     * Converts a numeric bidding trail position into its corresponding cell letter.
     *
     * @param position the numeric position, from {@code 0} to {@code 6}
     * @return the corresponding cell letter, from {@code a} to {@code g}
     * @throws IllegalArgumentException if the position is not valid
     */
    private char cellFromPosition(int position) {
        return switch (position) {
            case 0 -> 'a';
            case 1 -> 'b';
            case 2 -> 'c';
            case 3 -> 'd';
            case 4 -> 'e';
            case 5 -> 'f';
            case 6 -> 'g';
            default -> throw new IllegalArgumentException("Invalid position: " + position);
        };
    }

    /**
     * Prints information about the end of a round and the new totem order.
     *
     * @param gameState the updated virtual game state
     * @param roundNumber the number of the round that ended
     */
    @Override
    public void onRoundEnded(VirtualGameState gameState, Integer roundNumber) {

        CLIConsole.println("===== ROUND " + roundNumber + " ENDED =====");
        CLIConsole.println("Game: " + safeGameName(gameState));

        if (roundNumber == 10) {
            CLIConsole.println("Waiting for end game results... ");
            return;
        }

        CLIConsole.println("New Totem order:");

        List<VirtualTotem> totems = gameState.getTotemInOrder();

        if (totems == null || totems.isEmpty()) {
            CLIConsole.println("Order not available.");
            return;
        }

        for (int i = 0; i < totems.size(); i++) {
            VirtualTotem t = totems.get(i);
            String marker = t.compare(cliContext.getTotem()) ? " ← YOU" : "";

            CLIConsole.println((i + 1) + ". " + t.getPlayerName() + " [" + t.getColorType() + "]" + marker);
        }

        if (totems.getFirst().compare(cliContext.getTotem())) {
            CLIConsole.println("It's your turn!");
        } else {
            CLIConsole.println("Waiting for other players.");
        }
    }

    /**
     * Prints the final game results, including winners, final scores and ranking.
     *
     * @param scoringResults the scoring results received at the end of the game
     */
    @Override
    public void onEndGame(ScoringResultsDTO scoringResults) {
        CLIConsole.println("Game ended.");

        CLIConsole.println("Winner(s): " +
                scoringResults.winners().stream()
                        .map(TotemDTO::getPlayerName)
                        .toList()
        );

        CLIConsole.println("Final scores:");

        scoringResults.order().forEach(totem -> {
            Integer score = scoringResults.playerPointDTOS().stream()
                    .filter(playerPoint -> sameTotem(playerPoint.totem(), totem))
                    .map(PlayerPointDTO::newPrestigePoint)
                    .findFirst()
                    .orElse(0);

            CLIConsole.println("- " + totem.getPlayerName() + ": " + score + " PP");
        });

        CLIConsole.println("Ranking: ");
        for (TotemDTO totem : scoringResults.order().reversed()) {
            CLIConsole.println("    - " + totem.getPlayerName() + " [" + totem.getColorType() + "]");
        }
    }

    /**
     * Checks whether two totem DTOs represent the same player color.
     *
     * @param a the first totem DTO
     * @param b the second totem DTO
     * @return {@code true} if both totems are not {@code null} and have the same color type,
     *         {@code false} otherwise
     */
    private boolean sameTotem(TotemDTO a, TotemDTO b) {
        return a != null
                && b != null
                && a.getColorType() != null
                && a.getColorType().equals(b.getColorType());
    }

    /**
     * Prints the cards chosen by a player.
     *
     * <p>If the choice is not part of an extra-card turn, the method also prints the
     * food bonus or penalty associated with the player's return to the Order Path.</p>
     *
     * @param totem the virtual totem of the player who chose the cards
     * @param cardIds the identifiers of the chosen cards
     * @param food the updated food value
     * @param prestige the updated prestige value
     */
    @Override
    public void onChooseCard(VirtualTotem totem, List<CardId> cardIds, Integer food, Integer prestige) {

        boolean extraCardTurn = isExtraCardTurn(totem);

        if (totem.compare(cliContext.getTotem())) {
            CLIConsole.println("You chose cards:");
        } else {
            CLIConsole.println("Player " + totem.getPlayerName() + " chose:");
        }

        printCards(cardIds);

        if (!extraCardTurn) {
            printReturningOrderPathFood(totem);
        } else {
            cliContext.setExtraTurnPlayer(null);
        }
    }

    /**
     * Indicates whether the specified player is currently resolving an extra-card turn.
     *
     * <p>The comparison first checks the color, when available, and then falls back
     * to a case-insensitive player-name comparison.</p>
     *
     * @param totem the player to check
     * @return {@code true} if the specified player matches the stored extra-turn player,
     *         {@code false} otherwise
     */
    private boolean isExtraCardTurn(VirtualTotem totem) {
        VirtualTotem extraTurnPlayer = cliContext.getExtraTurnPlayer();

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

    /**
     * Prints the food bonus or penalty gained from the Order Path.
     *
     * @param totem the virtual totem of the player who returned to the Order Path
     */
    private void printReturningOrderPathFood(VirtualTotem totem) {
        Integer food = getReturningOrderPathFood(totem);

        if (food == null || food == 0) {
            return;
        }

        boolean isMe = totem.compare(cliContext.getTotem());

        if (food > 0) {
            CLIConsole.println(
                    isMe
                            ? "Order Path bonus: you gained " + food + " food."
                            : "Order Path bonus: " + totem.getPlayerName() + " gained " + food + " food."
            );
        } else {
            CLIConsole.println(
                    isMe
                            ? "Order Path penalty: you must pay 1 food. If you have no food, you lose 2 prestige points."
                            : "Order Path penalty: " + totem.getPlayerName() + " must pay 1 food. If they have no food, they lose 2 prestige points."
            );
        }
    }

    /**
     * Returns the food bonus or penalty for the player who has just returned to the Order Path.
     *
     * @param totem the virtual totem of the player returning to the Order Path
     * @return the food bonus or penalty, or {@code null} if unavailable
     */
    private Integer getReturningOrderPathFood(VirtualTotem totem) {
        VirtualGameState gameState = cliContext.getVirtualGameState();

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

    /**
     * Finds the index of the bidding cell occupied by the specified virtual totem.
     *
     * @param biddingCells the bidding cells to inspect
     * @param totem the virtual totem to search for
     * @return the index of the matching cell, or {@code -1} if no matching cell is found
     */
    private int findBiddingCellIndex(List<VirtualBiddingCell> biddingCells, VirtualTotem totem) {
        for (int i = 0; i < biddingCells.size(); i++) {
            VirtualBiddingCell cell = biddingCells.get(i);

            if (cell.getTotem() != null && sameVirtualTotem(cell.getTotem(), totem)) {
                return i;
            }
        }

        return -1;
    }

    /**
     * Counts the occupied bidding cells before the specified cell index.
     *
     * @param biddingCells the bidding cells to inspect
     * @param cellIndex the exclusive upper bound index
     * @return the number of occupied cells before {@code cellIndex}
     */
    private int countOccupiedCellsBefore(List<VirtualBiddingCell> biddingCells, int cellIndex) {
        int occupiedBefore = 0;

        for (int i = 0; i < cellIndex; i++) {
            if (biddingCells.get(i).getTotem() != null) {
                occupiedBefore++;
            }
        }

        return occupiedBefore;
    }

    /**
     * Compares two virtual totems using color or player name.
     *
     * <p>The method first checks object equality, then compares color when available,
     * and finally compares player names ignoring case.</p>
     *
     * @param a the first virtual totem
     * @param b the second virtual totem
     * @return {@code true} if the two virtual totems can be considered the same player,
     *         {@code false} otherwise
     */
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

    /**
     * Determines the number of players used to evaluate Order Path rewards.
     *
     * <p>The value is inferred from the size of the bidding trail when possible.
     * If that is not possible, the method falls back to the current totem order and
     * then to the number of player hands.</p>
     *
     * @param gameState the current virtual game state
     * @return the inferred number of players, or {@code 0} if unavailable
     */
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

    /**
     * Returns the food bonus or penalty associated with an Order Path position.
     *
     * @param numberOfPlayers the number of players in the game
     * @param position the zero-based Order Path position
     * @return the food bonus or penalty for that position
     */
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

    /**
     * Prints a game exception message.
     *
     * @param gameException the game exception received from the server
     */
    @Override
    public void onGameException(GameException gameException) {
        CLIConsole.error("Game error: " + gameException.getMessage());
    }

    /**
     * Prints the players currently connected to the lobby and their states.
     *
     * @param totems map associating each virtual totem with its player state
     */
    @Override
    public void onConnectionToLobby(Map<VirtualTotem, PlayerState> totems) {

        CLIConsole.println("=== LOBBY PLAYERS ===");

        if (totems == null || totems.isEmpty()) {
            CLIConsole.println("No players.");
            return;
        }

        for (Map.Entry<VirtualTotem, PlayerState> e : totems.entrySet()) {
            CLIConsole.println(
                    e.getKey().getPlayerName() +
                            " | " + e.getKey().getColorType() +
                            " | " + e.getValue()
            );
        }
    }

    /**
     * Prints a message when a new player connects.
     *
     * @param totem the virtual totem of the connected player
     */
    @Override
    public void onNewPlayerConnected(VirtualTotem totem) {

        if (totem.compare(cliContext.getTotem())) {
            CLIConsole.println("You are connected.");
        } else {
            CLIConsole.println("New player: " + totem.getPlayerName());
        }
    }

    /**
     * Prints a message when a player becomes ready.
     *
     * @param totem the virtual totem of the ready player
     */
    @Override
    public void onReadyToPlay(VirtualTotem totem) {

        if (totem.compare(cliContext.getTotem())) {
            CLIConsole.println("You are ready.");
        } else {
            CLIConsole.println(totem.getPlayerName() + " is ready.");
        }
    }

    /**
     * Prints a message when a player disconnects.
     *
     * @param totem the virtual totem of the disconnected player
     */
    @Override
    public void onPlayerDisconnected(VirtualTotem totem) {

        if (totem.compare(cliContext.getTotem())) {
            CLIConsole.error("You have been disconnected.");
            return;
        }

        CLIConsole.println("Player disconnected: " + totem.getPlayerName());
    }

    /**
     * Prints a message when a player reconnects.
     *
     * @param totem the virtual totem of the reconnected player
     */
    @Override
    public void onPlayerReconnected(VirtualTotem totem) {
        if (totem.compare(cliContext.getTotem())) {
            CLIConsole.println("You reconnected.");
        } else {
            CLIConsole.println("Player reconnected: " + totem.getPlayerName());
        }
    }

    /**
     * Prints the available game lobbies.
     *
     * @param list the list of available game parameters
     */
    @Override
    public void onShowLobby(List<GameParameters> list) {

        CLIConsole.println("=== AVAILABLE LOBBIES ===");

        if (list == null || list.isEmpty()) {
            CLIConsole.println("No lobbies.");
            return;
        }

        for (GameParameters gp : list) {
            CLIConsole.println(gp.gameName() + " (" + gp.numberOfPlayers() + " players)");
        }
    }

    /**
     * Prints the effects applied by an event card.
     *
     * @param events the list of event effects
     * @param cardId the identifier of the event card
     */
    @Override
    public void onEventApplied(List<EventEffect> events, CardId cardId) {

        CLIConsole.println("Event: " + CardDescriptionCatalog.getDescription(cardId));

        if (events == null || events.isEmpty()) {
            CLIConsole.println("No effects.");
            return;
        }

        for (EventEffect e : events) {
            CLIConsole.println(
                    e.getTotem().getPlayerName() +
                            " -> Food: " + e.getNewFoodPoint() +
                            " Prestige: " + e.getNewPrestigePoint()
            );
        }
    }

    /**
     * Prints a message when the connection to the server fails.
     */
    @Override
    public void onConnectionServerFailed() {
        CLIConsole.error("Connection failed.");
    }

    /**
     * Prints card descriptions for the given card identifiers.
     *
     * @param cardIds the list of card identifiers to print
     */
    private void printCards(List<CardId> cardIds) {

        if (cardIds == null || cardIds.isEmpty()) {
            CLIConsole.println("No cards.");
            return;
        }

        for (CardId id : cardIds) {
            CLIConsole.println("- " + CardDescriptionCatalog.getDescription(id));
        }
    }

    /**
     * Safely retrieves the game name from a virtual game state.
     *
     * @param gameState the virtual game state
     * @return the game name, or {@code <unknown>} if it is not available
     */
    private String safeGameName(VirtualGameState gameState) {
        if (gameState == null || gameState.getGameName() == null) {
            return "<unknown>";
        }
        return gameState.getGameName();
    }

    /**
     * Prints the database leaderboard results.
     *
     * @param results the leaderboard entries to print
     */
    @Override
    public void onDatabaseScoring(List<GameResultEntry> results) {

        CLIConsole.println("=== LEADERBOARD ===");

        if (results == null || results.isEmpty()) {
            CLIConsole.println("No results.");
            return;
        }

        int rank = 1;
        for (GameResultEntry e : results) {
            CLIConsole.println(rank++ + ") " + e.getNickname() + " - " + e.getScore());
        }
    }

    /**
     * Prints a message after the client has been reset because of a disconnection.
     */
    @Override
    public void onResetAfterDisconnection() {
        CLIConsole.println("You've been disconnected from game");
    }
}