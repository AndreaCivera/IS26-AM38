package it.polimi.ingsw.am38.network.connection;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.update.IConnection;
import it.polimi.ingsw.am38.network.update.IVirtualView;
import it.polimi.ingsw.am38.virtualview.DTO.CardDTO;
import it.polimi.ingsw.am38.virtualview.DTO.GameStateDTO;
import it.polimi.ingsw.am38.virtualview.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.virtualview.DTO.TotemDTO;

import java.util.List;

public class ConnectionBroadcaster implements IVirtualView {

    private final SessionManager sessionManager;

    public ConnectionBroadcaster(SessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    private void broadcast(ConnectionAction action) {
        for (PlayerSession session : sessionManager.getAllSessions()) {
                IConnection conn = session.getConnection();
                action.execute(conn);
        }
    }

    @FunctionalInterface
    interface ConnectionAction {
        void execute(IConnection connection);
    }

    @Override
    public void updateStartGame(GameStateDTO dto) {
        broadcast(conn -> {
            try {
                conn.updateStartGame(dto);
            } catch (Exception e) {
                System.out.println("Errore invio updateStartGame: " + e.getMessage());
            }
        });
    }

    @Override
    public void updateSetPosition(TotemDTO dto, Integer pos) {
        broadcast(conn -> conn.updateSetPosition(dto, pos));
    }

    @Override
    public void updateRoundEnded(GameStateDTO dto, Integer round) {
        broadcast(conn -> conn.updateRoundEnded(dto, round));
    }

    @Override
    public void updateEndGame(ScoringResultsDTO dto) {
        broadcast(conn -> conn.updateEndGame(dto));
    }

    @Override
    public void updateChooseCard(TotemDTO dto, List<CardDTO> cards) {
        broadcast(conn -> conn.updateChooseCard(dto, cards));
    }

    @Override
    public void updateGameException(GameException ex) {
        PlayerSession session = sessionManager.getSession(ex.getTotem());
        if (session != null && session.getConnection() != null) {
            session.getConnection().updateError(ex);
        }
    }

    public void notifyNewPlayer(Totem totem) {
        broadcast(conn -> conn.updateAddNewPlayer(new TotemDTO(totem)));
    }

    public void notifyPlayerState(Totem totem, PlayerState state) {
        broadcast(conn -> conn.updatePlayerState(new TotemDTO(totem), state));
    }

    private void handleBrokenConnection(IConnection connection){

    }
}

