package it.polimi.ingsw.am38.network.connection;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.am38.DTO.*;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.card.events.EventType;
import it.polimi.ingsw.am38.database.GameResultEntry;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.network.api.Callback;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.server.SocketClientHandler;
import it.polimi.ingsw.am38.network.servermessage.ErrorConnectionMessage;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;
import it.polimi.ingsw.am38.network.update.IConnection;
import it.polimi.ingsw.am38.network.update.IVirtualView;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.rmi.RemoteException;
import java.util.List;

public class ConnectionBroadcaster implements IVirtualView, IErrorUpdater {

    private final SessionManager sessionManager;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ConnectionBroadcaster(SessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    private void broadcast(ConnectionAction action) {
        for (PlayerSession session : sessionManager.getAllSessions()) {

            if (session == null || session.isDisconnected()) {
                continue;
            }
            IConnection conn = session.getConnection();

            if (conn == null || conn.isClosed()) {
                continue;
            }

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
        broadcast(conn -> {conn.updateError(ex);});
    }

    public void notifyPlayerState(Totem totem, PlayerState state) {
        broadcast(conn -> conn.updatePlayerState(new TotemDTO(totem), state));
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

    public void updateFailedAddPlayer(SocketClientHandler socketClientHandler) {
        ConnectionException exception = new ConnectionException("Player parameters not valid", ConnectionErrorType.PLAYER_PARAMETERS_ALREADY_CHOSEN);
        Socket socket = socketClientHandler.getSocket();
        try{
            String json = objectMapper.writeValueAsString(new ErrorConnectionMessage(exception));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        }
        catch (JsonProcessingException e){
            System.out.println("Errore convertir json: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Errore IO json: " + e.getMessage());
        }
    }

    public void updateFailedAddPlayer(Callback callback) throws RemoteException {
        callback.onError(new ConnectionException("Player parameters not valid", ConnectionErrorType.PLAYER_PARAMETERS_ALREADY_CHOSEN));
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
    public void updatePlayerDisconnected(TotemDTO totemDTO){
        broadcast(conn -> {
            updatePlayerDisconnected(totemDTO);
        });
    }

    @Override
    public void updatePlayerReconnected(TotemDTO totemDTO) {
        broadcast(conn -> {
            updatePlayerReconnected(totemDTO);
        });
    }

    @Override
    public void updateEventApplied(List<EventEffect> eventEffects, CardDTO event) {
        broadcast(connection ->
                connection.updateEventApplied(eventEffects, event));
    }

    @Override
    public void updateDatabaseScoring(List<GameResultEntry> scoringResults) {
        broadcast(conn -> {
            conn.updateScoringDatabase(scoringResults);
        });
    }
}

