package it.polimi.ingsw.am38.network.update;

import it.polimi.ingsw.am38.DTO.*;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.database.GameResultEntry;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.model.turnmachine.GamePhase;
import it.polimi.ingsw.am38.network.api.Callback;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;

import java.rmi.RemoteException;
import java.util.List;

public class RMIConnection implements IConnection {

    private final Callback callback;
    private volatile long lastSuccesfulCall = System.currentTimeMillis();
    private volatile boolean closed;

    public RMIConnection(Callback callback) {
        this.callback = callback;
    }

    private void safeCall(Runnable remoteCall){
        try {
            if (closed) return;

            remoteCall.run();
            lastSuccesfulCall = System.currentTimeMillis();

        } catch (Exception e) {
            closed = true;
            System.out.println("[RMI] Client disconnected: " + e.getMessage());
        }
    }
    @Override
    public void updateStartGame(GameStateDTO gameStateDTO) {
        safeCall(() -> {
            try {
                callback.onStartGame(gameStateDTO);
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Override
    public void updateSetPosition(TotemDTO totemDTO, Integer position) {
        safeCall(() -> {
            try {
                callback.onSetPosition(totemDTO, position);
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Override
    public void updateRoundEnded(GameStateEndRoundDTO gameStateDTO, Integer roundNumber) {
        safeCall(() -> {
            try {
                callback.onRoundEnded(gameStateDTO, roundNumber);
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Override
    public void updateEndGame(ScoringResultsDTO scoringResultsDTO) {
        safeCall(() -> {
            try {
                callback.onEndGame(scoringResultsDTO);
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Override
    public void updateChooseCard(TotemDTO totemDTO, List<CardDTO> cardDTOList, Integer newFoofPoints, Integer newPrestigePoints) {
        safeCall(() -> {
            try {
                callback.onChooseCard(totemDTO, cardDTOList,  newFoofPoints, newPrestigePoints);
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Override
    public void updatePong() {
        safeCall(()-> {
            try {
                callback.onPong();
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Override
    public void updateAcceptedConnection(Totem totem) {
        safeCall(() -> {
            try {
                callback.updateAcceptedConnection(totem);
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Override
    public void updateAddNewPlayer(TotemDTO totemDTO) {
        safeCall(() -> {
            try {
                callback.onAddNewPlayer(totemDTO);
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Override
    public void updatePlayerState(TotemDTO totemDTO, PlayerState playerState) {
        safeCall(() -> {
            try {
                callback.onNewStatePlayer(totemDTO, playerState);
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Override
    public void updateEventApplied(List<EventEffect> eventEffects, CardDTO eventCardDTO) {
        safeCall(() -> {
            try {
                callback.updateEventApplied(eventEffects, eventCardDTO);
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Override
    public void updateScoringDatabase(List<GameResultEntry> leaderBoard) {
        safeCall(() -> {
            try{
                callback.onScoringDatabase(leaderBoard);
            }
            catch (RemoteException e){
                throw new RuntimeException(e);
            }
        });
    }

    @Override
    public void updateError(GameException error) {
        safeCall(() -> {
            try {
                callback.onError(error);
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        });
    }


    @Override
    public Boolean isClosed() {
        return closed;
    }



    @Override
    public void close() {
        if (closed) return;

        try {
            callback.close();
        } catch (Exception ignored) {}

        closed = true;
    }


    @Override
    public void updateError(ConnectionException error) {
        safeCall(() -> {
            try {
                callback.onError(error);
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Override
    public void updatePlayerReconnected(TotemDTO totemDTO) {
        safeCall(() -> {
            try{
                callback.updatePlayerReconnected(totemDTO);
            }
            catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Override
    public void updatePlayerDisconnected(TotemDTO totemDTO, GamePhase currentGamePhase) {
        safeCall(() -> {
            try {
                callback.updatePlayerDisconnected(totemDTO, currentGamePhase);
            }
            catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        });
    }

    @Override
    public void updatePlayerWaitingForReconnecting(){
        safeCall(() ->{
            try{
                callback.onReconnectionWaiting();
            }
            catch (RemoteException e){
                throw new RuntimeException(e);
            }
        });
    }

    @Override
    public void updatePlayerActivated(GameStateDTO gameStateDTO, Totem totem){
        safeCall(() -> {
            try {
                callback.onPlayerActivated(totem, gameStateDTO);
            } catch (RemoteException e) {
                throw new RuntimeException(e);
            }
        });
    }
}
