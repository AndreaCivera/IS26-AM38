package it.polimi.ingsw.am38.network.api;

import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.network.game.GameParameters;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.DTO.CardDTO;
import it.polimi.ingsw.am38.DTO.GameStateDTO;
import it.polimi.ingsw.am38.DTO.ScoringResultsDTO;
import it.polimi.ingsw.am38.DTO.TotemDTO;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;
import java.util.Map;

public interface Callback extends Remote {
    void onSelectedLobby(Map<TotemDTO, PlayerState> playerInLobby) throws RemoteException;
    void onStartGame(GameStateDTO gameStateDTO) throws RemoteException;
    void onSetPosition(TotemDTO totemDTO, Integer position) throws RemoteException;
    void onRoundEnded(GameStateDTO gameStateDTO, Integer roundNumber) throws RemoteException;
    void onEndGame(ScoringResultsDTO scoringResultsDTO) throws RemoteException;
    void onChooseCard(TotemDTO totemDTO, List<CardDTO> cardDTOList) throws RemoteException;
    void onAddNewPlayer(TotemDTO totemDTO) throws RemoteException;
    void onNewStatePlayer(TotemDTO totemDTO, PlayerState playerState)throws RemoteException;
    void onPong() throws RemoteException;

    void onSendGameParameters(List<GameParameters> gameParameters) throws  RemoteException;
    void updateAcceptedConnection(Totem totem) throws RemoteException;
    void close() throws  RemoteException;

    void onError(GameException error)throws RemoteException;
    void onError(ConnectionException error) throws RemoteException;
}
