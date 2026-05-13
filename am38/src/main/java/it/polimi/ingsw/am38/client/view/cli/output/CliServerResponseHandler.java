package it.polimi.ingsw.am38.client.view.cli.output;

import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.view.cli.CliContext;
import it.polimi.ingsw.am38.client.view.cli.CliState;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.network.game.GameParameters;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.utilities.CardDescriptionCatalog;
import it.polimi.ingsw.am38.utilities.CardId;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.Map;

public class CliServerResponseHandler implements CliOutPrinter {
    private final OutputStream outputStream;
    private final PrintStream printStream;
    private final CliContext cliContext;

    public CliServerResponseHandler(OutputStream outputStream, CliContext cliContext) {
        this.outputStream = outputStream;
        printStream = new PrintStream(outputStream);
        this.cliContext = cliContext;
    }


    @Override
    public void onStartGame(VirtualGameState gameState) {
        printStream.println("Game started");
    }

    @Override
    public void onConnectionException(ConnectionErrorType errorType) {
        printStream.println("Connection error: " + errorType);

        switch (errorType) {
            case PLAYER_ALREADY_CONNECTED:
                printStream.println("Player already connected.");
                break;

            case LOBBY_FULL:
                printStream.println("Lobby is full.");
                break;

            case PLAYER_PARAMETERS_ALREADY_CHOSEN:
                printStream.println("Player parameters already chosen.");
                break;

            case PLAYER_REQUEST_FAILED_SERVER_SIDE:
                printStream.println("Request failed server side.");
                break;

            case PLAYER_NOT_IN_GAME:
                printStream.println("Player is not in game.");
                break;

            case GAME_LOBBY_NOT_FOUND:
                printStream.println("Game lobby not found.");
                break;

            default:
                printStream.println("Unknown connection error.");
                break;
        }
    }


    @Override
    public void onAcceptedInGame(Totem totem) {
        printStream.println("Accepted in Game as: " + totem.getPlayerName() + " " + totem.getColor());
    }

    @Override
    public void onSetPosition(VirtualTotem totem, Integer position) {
        if(totem.equals(cliContext.getTotem())) {
            printStream.println("You're set in position" + position + "of Bidding Trail");
        } else {
            printStream.println(totem.getPlayerName() + "'s totem is set in position" + position + "of Bidding Trail");
        }

    }

    @Override
    public void onRoundEnded(VirtualGameState gameState, Integer roundNumber) {
        printStream.println("Round " + roundNumber + "of game" + gameState.getGameName() + " ended");
    }

    @Override
    public void onEndGame(ScoringResultsDTO scoringResults) {
        printStream.println("Game ended! Well played you all!");
        printStream.println("And the winner is...: \n");
        printStream.println(scoringResults.winners());
        printStream.println("Congrats!");
        printStream.println("Here are the player rankings for the game: ");
        printStream.println(scoringResults.order());
    }

    @Override
    public void onChooseCard(VirtualTotem totem, List<CardId> cardIds ) {
        if(totem.equals(cliContext.getTotem())) {
            printStream.println("You've chosen these cards: ");
            for(CardId cardId : cardIds) {
                printStream.println(CardDescriptionCatalog.getDescription(cardId));
            }
        } else {
            printStream.println("Player" + totem.getPlayerName() + "chose these cards:");
            for(CardId cardId : cardIds) {
                printStream.println(CardDescriptionCatalog.getDescription(cardId));
            }
        }
    }

    @Override
    public void onGameException(GameException gameException) {
        printStream.println("Game exception: " + gameException.getErrorType());
        printStream.println(gameException.getMessage());
    }

    @Override
    public void onConnectionToLobby(Map<VirtualTotem, PlayerState> totems) {
        printStream.println("=== Giocatori nella lobby ===\n");

        for (VirtualTotem totem : totems.keySet()) {
            String nome = totem.getPlayerName();
            String colore = totem.getColorType().toString();   // o getColorName()
            String stato = totems.get(totem).toString();   // es: CONNECTED, READY, ecc.

            printStream.println(String.format(
                    "• %s  |  Pedina: %s  |  Stato: %s",
                    nome, colore, stato
            ));
        }
        printStream.println("\n=============================\n");
    }

    @Override
    public void onNewPlayerConnected(VirtualTotem totem) {
        if(totem.equals(cliContext.getTotem())) {
            printStream.println("You're now connected to game" + cliContext.getVirtualGameState().getGameName());
        }
        else{
            printStream.println("New player joined: \n");
            printStream.println("Name:\n " + totem.getPlayerName());
            printStream.println("Color: \n" + totem.getColorType());
        }
    }

    @Override
    public void onReadyToPlay(VirtualTotem totem) {
        if(totem.compare(cliContext.getTotem())) {
            printStream.println("You're ready");
        }
        else{
            printStream.println(totem.getPlayerName()+ " is now ready to play a game!");
        }
    }

    @Override
    public void onPlayerDisconnected(VirtualTotem totem) {
        if(totem.compare(cliContext.getTotem())) {
            printStream.println("Player" + totem.getPlayerName() + "disconnected from game");
        }
    }


    @Override
    public void onShowLobby(List<GameParameters> gameParametersList) {
        printStream.println("\n=== LOBBY DISPONIBILI ===");

        for (GameParameters gp : gameParametersList) {
            printStream.println(
                    "\nNome partita : " + gp.gameName() +
                            "\nGiocatori    : " + gp.numberOfPlayers() +
                            "\n--------------------------"
            );
        }
    }
    @Override
    public void onConnectionServerFailed(){
        printStream.println("Connection failed");
    }
}
