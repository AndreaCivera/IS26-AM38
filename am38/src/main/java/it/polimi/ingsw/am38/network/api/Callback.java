package it.polimi.ingsw.am38.network.api;

import it.polimi.ingsw.am38.DTO.*;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.database.GameResultEntry;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.model.turnmachine.GamePhase;
import it.polimi.ingsw.am38.network.GameParameters;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface Callback extends Remote {
    void onSelectedLobby(List<PlayerInLobbyDTO> playerInLobby) throws RemoteException;
    void onStartGame(GameStateDTO gameStateDTO) throws RemoteException;
    void onSetPosition(TotemDTO totemDTO, Integer position) throws RemoteException;
    void onRoundEnded(GameStateEndRoundDTO gameStateDTO, Integer roundNumber) throws RemoteException;
    void onEndGame(ScoringResultsDTO scoringResultsDTO) throws RemoteException;
    void onChooseCard(TotemDTO totemDTO, List<CardDTO> cardDTOList, Integer newFoodPoint, Integer newPrestigePoint) throws RemoteException;
    void onAddNewPlayer(TotemDTO totemDTO) throws RemoteException;
    void onNewStatePlayer(TotemDTO totemDTO, PlayerState playerState)throws RemoteException;
    void onPong() throws RemoteException;
    void updateEventApplied(List<EventEffect> eventApplied, CardDTO event) throws RemoteException;
    void updatePlayerReconnected(TotemDTO totemDTO) throws RemoteException;
    void updatePlayerDisconnected(TotemDTO totemDTO, GamePhase gamePhase) throws RemoteException;
    void onReconnectionWaiting() throws RemoteException;

    void onSendGameParameters(List<GameParameters> gameParameters) throws  RemoteException;
    void updateAcceptedConnection(Totem totem) throws RemoteException;
    void close() throws  RemoteException;

    void onScoringDatabase(List<GameResultEntry> leaderBoard) throws RemoteException;
    void onError(GameException error)throws RemoteException;
    void onError(ConnectionException error) throws RemoteException;
    void onQuitGame() throws RemoteException;
    void onPlayerActivated(Totem totem, GameStateDTO gameStateDTO) throws RemoteException;
    void onRmiConnectionError() throws RemoteException;

    void updateNewPlayerTurn(List<PlayerTurnDTO> playerTurns) throws RemoteException;
}
