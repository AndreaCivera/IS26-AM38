package it.polimi.ingsw.am38.network.server;

import it.polimi.ingsw.am38.board.playerHand.ColorType;
import it.polimi.ingsw.am38.board.playerHand.Totem;
import it.polimi.ingsw.am38.exceptions.ConnectionErrorType;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.network.connection.PlayerSession;
import it.polimi.ingsw.am38.network.connection.SessionManager;
import it.polimi.ingsw.am38.network.api.Callback;
import it.polimi.ingsw.am38.network.game.GameParameters;
import it.polimi.ingsw.am38.network.game.LobbyGame;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.request.EventQueue;
import it.polimi.ingsw.am38.network.api.ClientToServer;
import it.polimi.ingsw.am38.network.update.RMIConnection;
import it.polimi.ingsw.am38.utilities.CardId;
import it.polimi.ingsw.am38.network.game.gamevent.event.ChooseCard;
import it.polimi.ingsw.am38.network.game.gamevent.event.SetPosition;
import it.polimi.ingsw.am38.virtualview.DTO.CardDTO;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;

public class RmiClientHandler extends UnicastRemoteObject implements ClientToServer{
    private LobbyGame lobbyGame;
    private EventQueue eventQueue;
    private Totem totem;
    private Callback  callback;

    protected RmiClientHandler() throws Exception {
    }

    @Override
    public List<GameParameters> getGames() throws RemoteException {
        return LobbyGameManager.getAllGamesAsList();
    }

    @Override
    public void selectLobbyGame(String gameName) throws ConnectionException {
        lobbyGame = LobbyGameManager.getGameById(gameName);
        lobbyGame.connectLobby(this);
    }

    @Override
    public void addPlayer(ColorType color, String name, Callback callback) throws ConnectionException {
        if(totem == null || eventQueue == null){
            lobbyGame.addPlayer(color, name, this, callback);
        }
        else{
            throw new ConnectionException("Player Already Connected", ConnectionErrorType.PLAYER_ALREADY_CONNECTED);
        }
    }

    @Override
    public void readyToPlay() throws ConnectionException {
        if(totem == null || eventQueue == null){
            throw new ConnectionException("Player Not In Game Lobby", ConnectionErrorType.PLAYER_NOT_IN_GAME);

        }
        lobbyGame.setPlayerReady(totem);
    }

    @Override
    public void setPosition(Integer position) throws RemoteException{
        lobbyGame.playerConnectionAlive(totem);
        eventQueue.enqueue(new SetPosition(totem, position));
    }

    @Override
    public void chooseCard(List<CardDTO> selectedCharacters, List<CardDTO> selectedBuilding) throws RemoteException{
        lobbyGame.playerConnectionAlive(totem);
        List<CardId> cardIds = new ArrayList<>();
        if (selectedCharacters != null) {
            for (CardDTO card : selectedCharacters) {
                cardIds.add(card.Id());
            }

        }
        if (selectedBuilding != null) {
            for (CardDTO card : selectedBuilding) {
                cardIds.add(card.Id());
            }
        }
        eventQueue.enqueue(new ChooseCard(totem, cardIds));
    }

    @Override
    public void ping(Totem totem) {
        lobbyGame.playerConnectionAlive(totem);
    }

    public void acceptConnection(Totem totem, EventQueue eventQueue, Callback callback){
        this.callback = callback;
        this.eventQueue = eventQueue;
        this.totem = totem;
    }

}
