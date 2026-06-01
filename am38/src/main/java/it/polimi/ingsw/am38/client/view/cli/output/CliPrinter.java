package it.polimi.ingsw.am38.client.view.cli.output;

import it.polimi.ingsw.am38.DTO.PlayerPointDTO;
import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.DTO.TotemDTO;
import it.polimi.ingsw.am38.client.view.cli.CliState;
import it.polimi.ingsw.am38.client.view.cli.console.CLIConsole;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.CardDescriptionCatalog;
import it.polimi.ingsw.am38.client.view.cli.CliContext;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.database.GameResultEntry;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.network.game.GameParameters;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;
import it.polimi.ingsw.am38.model.card.CardId;

import java.util.List;
import java.util.Map;

public class CliPrinter implements UIUpdater {

    private final CliContext cliContext;

    public CliPrinter(CliContext cliContext) {
        if (cliContext == null) {
            throw new IllegalArgumentException("cliContext cannot be null");
        }
        this.cliContext = cliContext;
    }

    @Override
    public void onStartGame(VirtualGameState gameState) {
        CLIConsole.println("Game started: " + safeGameName(gameState));
    }

    @Override
    public void onReconnectionWaiting() {
        CLIConsole.println("Server accepted reconnection wait for new turn update...");
    }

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
            default -> CLIConsole.println("Unknown connection error.");
        }
    }

    @Override
    public void onAcceptedInGame(Totem totem) {
        CLIConsole.println("Accepted in game as: " + totem.getPlayerName() + " " + totem.getColor());
    }

    @Override
    public void onSetPosition(VirtualTotem totem, Integer position) {

        if (totem.compare(cliContext.getTotem())) {
            CLIConsole.println("Your totem is set in position " + cellFromPosition(position));
        } else {
            CLIConsole.println(totem.getPlayerName() + " set position " + cellFromPosition(position));
        }
    }

    private char cellFromPosition(int position) {
        switch (position) {
            case 0:
                return 'a';
            case 1:
                return 'b';
            case 2:
                return 'c';
            case 3:
                return 'd';
            case 4:
                return 'e';
            case 5:
                return 'f';
            case 6:
                return 'g';
            default:
                throw new IllegalArgumentException("Invalid position: " + position);
        }
    }
    @Override
    public void onRoundEnded(VirtualGameState gameState, Integer roundNumber) {

        CLIConsole.println("===== ROUND " + roundNumber + " ENDED =====");
        CLIConsole.println("Game: " + safeGameName(gameState));

        if(roundNumber == 10){
            CLIConsole.println("Waiting for end game results... ");
            return;
        }

        CLIConsole.println("New Totem order:");

        List<VirtualTotem> totems = gameState.getTotemsOrder();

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

        CLIConsole.println("Ranking: " +
                scoringResults.order().stream()
                        .map(TotemDTO::getPlayerName)
                        .toList()
        );

        CLIConsole.println("type menu to return to the main menu");
    }

    private boolean sameTotem(TotemDTO a, TotemDTO b) {
        return a != null
                && b != null
                && a.getColorType() != null
                && a.getColorType().equals(b.getColorType());
    }

    @Override
    public void onChooseCard(VirtualTotem totem, List<CardId> cardIds, Integer food, Integer prestige) {

        if (totem.compare(cliContext.getTotem())) {
            CLIConsole.println("You chose cards:");
        } else {
            CLIConsole.println("Player " + totem.getPlayerName() + " chose:");
        }

        printCards(cardIds);
    }

    @Override
    public void onGameException(GameException gameException) {
        CLIConsole.error("Game error: " + gameException.getMessage());
    }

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

    @Override
    public void onNewPlayerConnected(VirtualTotem totem) {

        if (totem.compare(cliContext.getTotem())) {
            CLIConsole.println("You are connected.");
        } else {
            CLIConsole.println("New player: " + totem.getPlayerName());
        }
    }

    @Override
    public void onReadyToPlay(VirtualTotem totem) {

        if (totem.compare(cliContext.getTotem())) {
            CLIConsole.println("You are ready.");
        } else {
            CLIConsole.println(totem.getPlayerName() + " is ready.");
        }
    }

    @Override
    public void onPlayerDisconnected(VirtualTotem totem) {

        if (totem.compare(cliContext.getTotem())) {
            CLIConsole.error("You have been disconnected.");
            return;
        }

        CLIConsole.println("Player disconnected: " + totem.getPlayerName());
    }

    @Override
    public void onPlayerReconnected(VirtualTotem totem) {

        if (totem.compare(cliContext.getTotem())) {
            CLIConsole.println("You reconnected.");
        } else {
            CLIConsole.println("Player reconnected: " + totem.getPlayerName());
        }
    }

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

    @Override
    public void onConnectionServerFailed() {
        CLIConsole.error("Connection failed.");
    }

    private void printCards(List<CardId> cardIds) {

        if (cardIds == null || cardIds.isEmpty()) {
            CLIConsole.println("No cards.");
            return;
        }

        for (CardId id : cardIds) {
            CLIConsole.println("- " + CardDescriptionCatalog.getDescription(id));
        }
    }

    private String safeGameName(VirtualGameState gameState) {
        if (gameState == null || gameState.getGameName() == null) {
            return "<unknown>";
        }
        return gameState.getGameName();
    }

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

    @Override
    public void onResetAfterDisconnection(){
        CLIConsole.println("You've been disconnected from game");
    }

    @Override
    public void onBackToMenu(){
        CLIConsole.println("");
    }
}