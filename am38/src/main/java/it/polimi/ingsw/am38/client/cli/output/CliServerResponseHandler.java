package it.polimi.ingsw.am38.client.cli.output;

import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualGameState;
import it.polimi.ingsw.am38.client.virtualmodel.VirtualTotem;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.network.game.GameParameters;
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
        printStream.println("Game started");
    }

    @Override
    public void onConnectionServerFailed() {
        printStream.println("Connessione persa con il server!");
    }

    @Override
    public void onSetPosition(VirtualTotem totem, Integer position) {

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
    public void onConnectionToLobby(List<GameParameters> gameParameters) {

    }

    @Override
    public void onNewPlayerConnected(VirtualTotem totem) {

    }
}
