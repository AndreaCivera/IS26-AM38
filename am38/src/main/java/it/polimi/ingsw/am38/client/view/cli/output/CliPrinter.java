package it.polimi.ingsw.am38.client.view.cli.output;

import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.CardDescriptionCatalog;
import it.polimi.ingsw.am38.client.view.cli.CliContext;
import it.polimi.ingsw.am38.client.view.cli.CliState;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.network.game.GameParameters;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;
import it.polimi.ingsw.am38.utilities.CardId;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.Map;

public class CliPrinter implements UIUpdater {

    private final PrintStream printStream;
    private final CliContext cliContext;

    public CliPrinter(OutputStream outputStream, CliContext cliContext) {
        if (outputStream == null) {
            throw new IllegalArgumentException("outputStream cannot be null");
        }
        if (cliContext == null) {
            throw new IllegalArgumentException("cliContext cannot be null");
        }

        this.printStream = new PrintStream(outputStream);
        this.cliContext = cliContext;
    }

    @Override
    public void onStartGame(VirtualGameState gameState) {
        printStream.println("Game started: " + safeGameName(gameState));
    }

    @Override
    public void onConnectionException(ConnectionErrorType errorType) {
        printStream.println("Connection error: " + errorType);

        switch (errorType) {
            case PLAYER_ALREADY_CONNECTED ->
                    printStream.println("Player already connected.");
            case LOBBY_FULL ->
                    printStream.println("Lobby is full.");
            case PLAYER_PARAMETERS_ALREADY_CHOSEN ->
                    printStream.println("Player parameters already chosen.");
            case PLAYER_REQUEST_FAILED_SERVER_SIDE ->
                    printStream.println("Request failed server side.");
            case PLAYER_NOT_IN_GAME ->
                    printStream.println("Player is not in game.");
            case GAME_LOBBY_NOT_FOUND ->
                    printStream.println("Game lobby not found.");
            default ->
                    printStream.println("Unknown connection error.");
        }
    }

    @Override
    public void onAcceptedInGame(Totem totem) {
        printStream.println(
                "Accepted in game as: "
                        + totem.getPlayerName()
                        + " "
                        + totem.getColor()
        );
    }

    @Override
    public void onSetPosition(VirtualTotem totem, Integer position) {
        if (totem.compare(cliContext.getTotem())) {
            printStream.println(
                    "Your totem is set in position "
                            + position
                            + " of the Bidding Trail."
            );
        } else {
            printStream.println(
                    totem.getPlayerName()
                            + "'s totem is set in position "
                            + position
                            + " of the Bidding Trail."
            );
        }
    }

    @Override
    public void onRoundEnded(VirtualGameState gameState, Integer roundNumber) {
        printStream.println(
                "\n╔════════════════════════════════════╗"
        );
        printStream.println(
                "║         ROUND " + roundNumber + " TERMINATO          ║"
        );
        printStream.println(
                "╚════════════════════════════════════╝"
        );

        printStream.println("Partita: " + safeGameName(gameState));

        printStream.println("\nNuovo ordine dei Totem:");
        printStream.println("-----------------------");

        List<VirtualTotem> totems = gameState.getTotemsOrder();

        if (totems == null || totems.isEmpty()) {
            printStream.println("Ordine non disponibile.");
            return;
        }

        for (int i = 0; i < totems.size(); i++) {
            VirtualTotem totem = totems.get(i);

            String marker = totem.compare(cliContext.getTotem()) ? "  ← TU" : "";

            printStream.println(String.format(
                    "%d. %-15s [%s]%s",
                    i + 1,
                    totem.getPlayerName(),
                    totem.getColorType(),
                    marker
            ));
        }

        if (cliContext.getVirtualGameState().getTotemsOrder().getFirst().compare(cliContext.getTotem())) {
            System.out.println("It's your turn to choose!");
        }
        else{
            System.out.println("Wait for other players' turn");
        }
    }
    @Override
    public void onEndGame(ScoringResultsDTO scoringResults) {
        printStream.println("Game ended. Well played!");
        printStream.println("Winner(s):");
        printStream.println(scoringResults.winners());
        printStream.println("Final ranking:");
        printStream.println(scoringResults.order());
    }

    @Override
    public void onChooseCard(VirtualTotem totem, List<CardId> cardIds) {
        if (totem.compare(cliContext.getTotem())) {
            printStream.println("You chose these cards:");
        } else {
            printStream.println("Player " + totem.getPlayerName() + " chose these cards:");
        }

        printCards(cardIds);
    }

    @Override
    public void onGameException(GameException gameException) {
        printStream.println("Game exception: " + gameException.getErrorType());
        printStream.println(gameException.getMessage());
    }

    @Override
    public void onConnectionToLobby(Map<VirtualTotem, PlayerState> totems) {
        printStream.println("\n=== Giocatori nella lobby ===\n");

        if (totems == null || totems.isEmpty()) {
            printStream.println("Nessun giocatore presente.");
        } else {
            for (Map.Entry<VirtualTotem, PlayerState> entry : totems.entrySet()) {
                VirtualTotem totem = entry.getKey();
                PlayerState state = entry.getValue();

                printStream.println(String.format(
                        "• %s | Pedina: %s | Stato: %s",
                        totem.getPlayerName(),
                        totem.getColorType(),
                        state
                ));
            }
        }

        printStream.println("\n=============================\n");
    }

    @Override
    public void onNewPlayerConnected(VirtualTotem totem) {
        if (totem.compare(cliContext.getTotem())) {
            printStream.println("You are now connected to the game.");
        } else {
            printStream.println("New player joined:");
            printStream.println("Name: " + totem.getPlayerName());
            printStream.println("Color: " + totem.getColorType());
        }
    }

    @Override
    public void onReadyToPlay(VirtualTotem totem) {
        if (totem.compare(cliContext.getTotem())) {
            printStream.println("You are ready.");
        } else {
            printStream.println(totem.getPlayerName() + " is now ready to play.");
        }
    }

    @Override
    public void onPlayerDisconnected(VirtualTotem totem) {
        if (totem.compare(cliContext.getTotem())) {
            printStream.println("You disconnected from the game.");
        } else {
            printStream.println("Player " + totem.getPlayerName() + " disconnected from the game.");
        }
    }

    @Override
    public void onShowLobby(List<GameParameters> gameParametersList) {
        printStream.println("\n=== LOBBY DISPONIBILI ===");

        if (gameParametersList == null || gameParametersList.isEmpty()) {
            printStream.println("Nessuna lobby disponibile.");
            return;
        }

        for (GameParameters gp : gameParametersList) {
            printStream.println(
                    "\nNome partita : " + gp.gameName()
                            + "\nGiocatori    : " + gp.numberOfPlayers()
                            + "\n--------------------------"
            );
        }
    }

    @Override
    public void onEventApplied(List<EventEffect> eventEffects, CardId cardId) {
        printStream.println("Event card resolved: " + cardId);

        if (eventEffects == null || eventEffects.isEmpty()) {
            printStream.println("No player effects applied.");
            return;
        }

        printStream.println("Updated player scores:");

        for (EventEffect effect : eventEffects) {
            printStream.println(
                    "- "
                            + effect.getTotem().getPlayerName()
                            + " | Food: "
                            + effect.getNewFoodPoint()
                            + " | Prestige: "
                            + effect.getNewPrestigePoint()
            );
        }
    }

    @Override
    public void onConnectionServerFailed() {
        printStream.println("Connection failed.");
    }

    private void printCards(List<CardId> cardIds) {
        if (cardIds == null || cardIds.isEmpty()) {
            printStream.println("- No cards.");
            return;
        }

        for (CardId cardId : cardIds) {
            printStream.println("- " + CardDescriptionCatalog.getDescription(cardId));
        }
    }

    private String safeGameName(VirtualGameState gameState) {
        if (gameState == null || gameState.getGameName() == null) {
            return "<unknown>";
        }

        return gameState.getGameName();
    }
}