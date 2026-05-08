package it.polimi.ingsw.am38.client.view.cli.output;

import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.utilities.CardId;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.List;

public class CliServerResponseHandler implements CliOutPrinter {
    private final OutputStream outputStream;
    private final PrintStream printStream;

    public CliServerResponseHandler(OutputStream outputStream) {
        this.outputStream = outputStream;
        printStream = new PrintStream(outputStream);
    }


    @Override
    public void onStartGame(VirtualGameState gameState) {
        printStream.println("[Server]> Game started.");
    }

    @Override
    public void onConnectionServerFailed() {
        printStream.println("Connessione persa con il server!");
    }

    @Override
    public void onAcceptedInGame(Totem totem) {
        printStream.println("Accepted in Game as:" + totem.getPlayerName() + totem.getColor() + totem.getId());
    }

    @Override
    public void onSetPosition(VirtualTotem totem, Integer position) {
        printStream.println("Player Placed.");
    }

    @Override
    public void onRoundEnded(VirtualGameState gameState, Integer roundNumber) {

    }

    @Override
    public void onEndGame(ScoringResultsDTO scoringResults) {

    }

    @Override
    public void onChooseCard(VirtualTotem totem, List<CardId> cards) {

    }

    @Override
    public void onGameException(GameException gameException) {

    }

    @Override
    public void onConnectionToLobby(List<VirtualTotem> totems) {
        printStream.println("=== Giocatori nella lobby ===\n");

        for (VirtualTotem totem : totems) {
            String nome = totem.getPlayerName();
            String colore = totem.getPlayerName();   // o getColorName()
            String stato = totem.getPlayerState().toString();   // es: CONNECTED, READY, ecc.

            printStream.println(String.format(
                    "• %s  |  Pedina: %s  |  Stato: %s",
                    nome, colore, stato
            ));
        }
        printStream.println("\n=============================\n");
    }

    @Override
    public void onNewPlayerConnected(VirtualTotem totem) {

    }
}
