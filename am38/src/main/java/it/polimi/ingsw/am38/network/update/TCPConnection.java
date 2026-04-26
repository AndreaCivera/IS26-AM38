package it.polimi.ingsw.am38.network.update;

import it.polimi.ingsw.am38.virtualview.DTO.CardDTO;
import it.polimi.ingsw.am38.virtualview.DTO.GameStateDTO;
import it.polimi.ingsw.am38.virtualview.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.virtualview.DTO.TotemDTO;

import java.io.PrintWriter;
import java.net.Socket;
import java.util.List;

public class TCPConnection implements IConnection {
    private final Socket socket;
    private final PrintWriter out;

    public TCPConnection(Socket socket, PrintWriter out) {
        this.socket = socket;
        this.out = out;
    }

    @Override
    public void updateStartGame(GameStateDTO gameStateDTO) {

    }

    @Override
    public void updateSetPosition(TotemDTO totemDTO, Integer position) {

    }

    @Override
    public void updateRoundEnded(GameStateDTO gameStateDTO) {

    }

    @Override
    public void updateEndGame(ScoringResultsDTO scoringResultsDTO) {

    }

    @Override
    public void updateChooseCard(TotemDTO totemDTO, List<CardDTO> cardDTOList) {

    }

    @Override
    public void close() {
        try {
            socket.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
