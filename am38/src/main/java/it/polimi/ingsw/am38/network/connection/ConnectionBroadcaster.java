package it.polimi.ingsw.am38.network.connection;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.am38.DTO.*;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.database.GameResultEntry;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.model.turnmachine.GamePhase;
import it.polimi.ingsw.am38.network.api.Callback;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.server.SocketClientHandler;
import it.polimi.ingsw.am38.network.servermessage.ErrorConnectionMessage;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;
import it.polimi.ingsw.am38.network.update.IConnection;
import it.polimi.ingsw.am38.model.API.IVirtualView;

import java.util.List;

public class ConnectionBroadcaster implements IVirtualView, IErrorUpdater {

    private final SessionManager sessionManager;

    public ConnectionBroadcaster(SessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    private void broadcast(ConnectionAction action) {
        for (PlayerSession session : sessionManager.getAllSessions()) {

            if (session == null) {
                continue;
            }

            if (!session.canReceiveGameUpdates()) {
                continue;
            }

            IConnection conn = session.getConnection();

            try {
                action.execute(conn);
                session.markServerCallSuccess();
            } catch (Exception e) {
                System.out.println("[Broadcast ERROR] " + e.getMessage());
                session.setDisconnected(true);
            }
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
                e.printStackTrace();
            }
        });
    }

    @Override
    public void updateSetPosition(TotemDTO dto, Integer pos) {
        broadcast(conn -> conn.updateSetPosition(dto, pos));
    }

    @Override
    public void updateRoundEnded(GameStateEndRoundDTO dto, Integer round) {
        broadcast(conn -> conn.updateRoundEnded(dto, round));
    }

    @Override
    public void updateEndGame(ScoringResultsDTO dto) {
        broadcast(conn -> conn.updateEndGame(dto));
    }

    @Override
    public void updateChooseCard(TotemDTO dto, List<CardDTO> cards, Integer newFoodPoints, Integer newPrestigePoints) {
        broadcast(conn -> conn.updateChooseCard(dto, cards,  newFoodPoints, newPrestigePoints));
    }

    @Override
    public void updateGameException(GameException ex) {
        sessionManager.getConnection(ex.getTotem()).updateError(ex);
    }

    @Override
    public void updateError(Totem playerTotem, GameException gameException) {
        IConnection connection = sessionManager.getConnection(playerTotem);
        connection.updateError(gameException);
    }

    @Override
    public void updateError(Totem playerTotem, ConnectionException connectionException) {
        IConnection connection = sessionManager.getConnection(playerTotem);
        connection.updateError(connectionException);
    }

    public void updateNewPlayer(Totem totem){
        for(PlayerSession session : sessionManager.getAllSessions()){
            if (session.getTotem() == null) {
                System.out.println("Skipping NULL session");
                continue;
            }

            if(session.getTotem().equals(totem)){
                session.getConnection().updateAcceptedConnection(totem);
            }
            else {
                session.getConnection().updateAddNewPlayer(new TotemDTO(totem));
            }
        }

    }

    public void updateReadyToPlay(Totem totem){
        broadcast(conn -> {
            conn.updatePlayerState(new TotemDTO(totem), PlayerState.READY_TO_PLAY);
        });
    }

    @Override
    public void updatePlayerDisconnected(TotemDTO totemDTO, GamePhase gamePhase){
        broadcast(conn -> {
            conn.updatePlayerDisconnected(totemDTO, gamePhase);
        });
    }

    private void updatePlayerReconnected(Totem totem, GameStateDTO gameStateDTO) {
        for (PlayerSession session : sessionManager.getAllSessions()) {

            if (session == null) {
                continue;
            }

            if (!session.canReceiveGameUpdates()) {
                continue;
            }

            IConnection conn = session.getConnection();

            try {
                if(session.getTotem().equals(totem)) {
                    conn.updatePlayerActivated(gameStateDTO, totem);
                }
                else{
                    conn.updatePlayerReconnected(new  TotemDTO(totem));
                }
                session.markServerCallSuccess();
            } catch (Exception e) {
                System.out.println("[Broadcast ERROR] " + e.getMessage());
                session.setDisconnected(true);
            }
        }
    }

    @Override
    public void updateEventApplied(List<EventEffect> eventEffects, CardDTO event) {
        broadcast(connection ->
                connection.updateEventApplied(eventEffects, event));
    }

    @Override
    public void activateReconnectedPlayer(Totem totem, GameStateDTO gameStateDTO) {
        if (totem == null) {
            System.out.println(totem);
            return;
        }

        PlayerSession session = sessionManager.getPlayerSession(totem);

        if (session == null) {
            System.out.println("[RECONNECT WARN] Session not found for player: "
                    + totem.getPlayerName());
            return;
        }

        synchronized (session) {
            if (session.isDisconnected()) {
                System.out.println("[RECONNECT WARN] Cannot activate disconnected player: "
                        + totem.getPlayerName());
                return;
            }

            session.activateAfterReconnection();

        }

        updatePlayerReconnected(totem, gameStateDTO);
    }
}

