package it.polimi.ingsw.am38.network.connection;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.request.GameLoop;
import it.polimi.ingsw.am38.network.request.MessageQueue;
import it.polimi.ingsw.am38.network.update.IConnection;
import it.polimi.ingsw.am38.network.update.IVirtualView;
import it.polimi.ingsw.am38.turnmachine.GameConfiguration;
import it.polimi.ingsw.am38.virtualview.DTO.CardDTO;
import it.polimi.ingsw.am38.virtualview.DTO.GameStateDTO;
import it.polimi.ingsw.am38.virtualview.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.virtualview.DTO.TotemDTO;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class SessionManager implements IVirtualView{
    private final ConcurrentHashMap<Totem, IConnection> sessions ;
    private final ConcurrentHashMap<Totem, PlayerState> totemState;
    private final MessageQueue messageQueue;

    public SessionManager(MessageQueue messageQueue) {
        sessions = new ConcurrentHashMap<>();
        totemState = new ConcurrentHashMap<>();
        this.messageQueue = messageQueue;
    }

    public boolean isConnected(Totem totemId) {
        return sessions.containsKey(totemId);
    }

    public synchronized void addPlayer(Totem totemId, IConnection connection) {
        sessions.put(totemId, connection);
        totemState.put(totemId, PlayerState.WAITING_FOR_PLAY);
        for(Totem totem : sessions.keySet()) {
            sessions.get(totem).updateAddNewPlayer(new TotemDTO(totemId));
        }
    }

    public void removePlayer(Totem totemId) {
        IConnection c = sessions.remove(totemId);
        totemState.remove(totemId);
        if (c != null) c.close();
    }

    public Boolean readyToStartGame(){
        for(Totem totem : sessions.keySet()){
            if(totemState.get(totem) != PlayerState.READY_TO_PLAY){ return false;}
        }
        return true;
    }

    public IConnection getConnection(Totem totemId) {
        return sessions.get(totemId);
    }

    public boolean isAlreadyChosen(ColorType colorType, String playerName) {
        // TODO per GUI o CLI aggiungere messaggio con cosa non va bene
        return sessions.keySet().stream()
                    .anyMatch(totem -> totem.getColor().equals(colorType) || totem.getPlayerName().equals(playerName));
    }

    public synchronized void setState(Totem totemId, PlayerState playerState) {
        totemState.put(totemId, playerState);
        for(Totem totem : sessions.keySet()) {
            sessions.get(totem).updatePlayerState(new  TotemDTO(totem), playerState);
        }

        for(Totem totem : sessions.keySet()) {
            if(totemState.get(totem) != PlayerState.READY_TO_PLAY){
                return;
            }
        }

        List<Totem> totemList = sessions.keySet().stream().toList();

        GameConfiguration gameConfiguration = new GameConfiguration(sessions.size(), UUID.randomUUID() ,"MesosGame",totemList);
        new GameLoop(messageQueue,this,gameConfiguration).run();

    }

    @Override
    public void updateStartGame(GameStateDTO gameStateDTO) {
        for(Totem totem : sessions.keySet()) {
            sessions.get(totem).updateStartGame(gameStateDTO);
        }
    }

    @Override
    public void updateSetPosition(TotemDTO totemDTO, Integer position) {
        for(Totem totem : sessions.keySet()) {
            sessions.get(totem).updateSetPosition(totemDTO, position);
        }
    }

    @Override
    public void updateRoundEnded(GameStateDTO gameStateDTO, Integer roundNumber) {
        for(Totem totem : sessions.keySet()) {
            sessions.get(totem).updateRoundEnded(gameStateDTO, roundNumber);
        }
    }

    @Override
    public void updateEndGame(ScoringResultsDTO scoringResultsDTO) {
        for(Totem totem : sessions.keySet()) {
            sessions.get(totem).updateEndGame(scoringResultsDTO);
        }
    }

    @Override
    public void updateChooseCard(TotemDTO totemDTO, List<CardDTO> cardDTOList) {
        for(Totem totem : sessions.keySet()) {
            sessions.get(totem).updateChooseCard(totemDTO, cardDTOList);
        }
    }

    @Override
    public void updateGameException(GameException gameException) {
        sessions.get(gameException.getTotem()).updateError(gameException);
    }
}