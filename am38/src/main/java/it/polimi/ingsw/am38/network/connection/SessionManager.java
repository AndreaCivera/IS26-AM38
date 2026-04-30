package it.polimi.ingsw.am38.network.connection;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.card.events.Event;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.network.ConfigLoader;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.request.GameLoop;
import it.polimi.ingsw.am38.network.request.EventQueue;
import it.polimi.ingsw.am38.network.update.IConnection;
import it.polimi.ingsw.am38.network.update.IVirtualView;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.virtualview.DTO.CardDTO;
import it.polimi.ingsw.am38.virtualview.DTO.GameStateDTO;
import it.polimi.ingsw.am38.virtualview.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.virtualview.DTO.TotemDTO;

import java.io.IOException;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class SessionManager implements IVirtualView{
    private final ConcurrentHashMap<Totem, PlayerSession> sessions ;
    private final EventQueue eventQueue;
    private final long clientTimeout = new ConfigLoader("config.properties").getLong("network.client.timeout.ms");
    private final ScheduledExecutorService timeoutScheduler;

    public SessionManager(EventQueue eventQueue) throws IOException {
        sessions = new ConcurrentHashMap<>();
        this.eventQueue = eventQueue;
        this.timeoutScheduler = Executors.newSingleThreadScheduledExecutor();
        startTimeoutChecker();
    }

    private void startTimeoutChecker() {
        timeoutScheduler.scheduleAtFixedRate(() -> {
            long now = System.currentTimeMillis();

            for (PlayerSession session : sessions.values()) {
                if (now - session.getLastClientMessageTime() > this.clientTimeout) {
                    handleDisconnect(session);
                }
            }
        }, 5, 5, TimeUnit.SECONDS);
    }

    private synchronized void handleDisconnect(PlayerSession session) {

        session.getTotem().setPlayerState(PlayerState.DISCONNECTED);

        session.getConnection().close();
    }

    public boolean isConnected(Totem totemId) {
        return sessions.containsKey(totemId);
    }

    public synchronized void addPlayer(Totem totemId, PlayerSession playerSession) {
        sessions.put(totemId, playerSession);
        for(Totem totem : sessions.keySet()) {
            sessions.get(totem).getConnection().updateAddNewPlayer(new TotemDTO(totemId));
        }
    }

    public synchronized void removePlayer(Totem totemId) {
        PlayerSession p = sessions.remove(totemId);
        totemId.setPlayerState(PlayerState.DISCONNECTED);
        if (p.getConnection() != null) p.getConnection().close();
    }

    public Boolean readyToStartGame(){
        for(Totem totem : sessions.keySet()){
            if(totem.getPlayerState() != PlayerState.READY_TO_PLAY){
                return false;
            }
        }
        return true;
    }

    public IConnection getConnection(Totem totemId) {
        return sessions.get(totemId).getConnection();
    }

    public PlayerSession getPlayerSession(Totem totemId) {
        return sessions.get(totemId);
    }

    public boolean isAlreadyChosen(ColorType colorType, String playerName) {
        // TODO per GUI o CLI aggiungere messaggio con cosa non va bene
        return sessions.keySet().stream()
                    .anyMatch(totem -> totem.getColor().equals(colorType) || totem.getPlayerName().equals(playerName));
    }

    public synchronized void setState(Totem totemId, PlayerState playerState) {
        totemId.setPlayerState(playerState);
        for(Totem totem : sessions.keySet()) {
            sessions.get(totem).getConnection().updatePlayerState(new  TotemDTO(totem), playerState);
        }

        for(Totem totem : sessions.keySet()) {
            if(totem.getPlayerState() != PlayerState.READY_TO_PLAY){
                return;
            }
        }

        List<Totem> totemList = sessions.keySet().stream().toList();

        GameConfiguration gameConfiguration = new GameConfiguration(sessions.size(), UUID.randomUUID() ,"MesosGame",totemList);
        new Thread( new GameLoop(eventQueue,this,gameConfiguration,this)).start();
    }

    @Override
    public void updateStartGame(GameStateDTO gameStateDTO) {
        for(Totem totem : sessions.keySet()) {
            sessions.get(totem).getConnection().updateStartGame(gameStateDTO);
        }
    }

    @Override
    public void updateSetPosition(TotemDTO totemDTO, Integer position) {
        for(Totem totem : sessions.keySet()) {
            sessions.get(totem).getConnection().updateSetPosition(totemDTO, position);
        }
    }

    @Override
    public void updateRoundEnded(GameStateDTO gameStateDTO, Integer roundNumber) {
        for(Totem totem : sessions.keySet()) {
            sessions.get(totem).getConnection().updateRoundEnded(gameStateDTO, roundNumber);
        }
    }

    @Override
    public void updateEndGame(ScoringResultsDTO scoringResultsDTO) {
        for(Totem totem : sessions.keySet()) {
            sessions.get(totem).getConnection().updateEndGame(scoringResultsDTO);
        }
    }

    @Override
    public void updateChooseCard(TotemDTO totemDTO, List<CardDTO> cardDTOList) {
        for(Totem totem : sessions.keySet()) {
            sessions.get(totem).getConnection().updateChooseCard(totemDTO, cardDTOList);
        }
    }

    @Override
    public void updateGameException(GameException gameException) {
        sessions.get(gameException.getTotem()).getConnection().updateError(gameException);
    }

    public Collection<PlayerSession> getAllSessions() {
        return sessions.values();
    }
}