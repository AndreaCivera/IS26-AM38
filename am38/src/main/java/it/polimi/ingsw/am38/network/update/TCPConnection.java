package it.polimi.ingsw.am38.network.update;

import it.polimi.ingsw.am38.DTO.*;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;
import it.polimi.ingsw.am38.database.GameResultEntry;
import it.polimi.ingsw.am38.exceptions.ConnectionException;
import it.polimi.ingsw.am38.exceptions.GameException;
import it.polimi.ingsw.am38.model.turnmachine.GamePhase;
import it.polimi.ingsw.am38.network.message.PlayerState;
import it.polimi.ingsw.am38.network.servermessage.*;
import it.polimi.ingsw.am38.network.servermessage.ServerUpdateMapper;
import it.polimi.ingsw.am38.network.servermessage.messsageutils.EventEffect;

import javax.imageio.spi.ServiceRegistry;
import java.io.IOException;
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
        StartGameUpdate startGameUpdate = new StartGameUpdate(gameStateDTO);
        String json = ServerUpdateMapper.convertServerMessage(startGameUpdate);
        out.println(json);
        out.flush();
    }

    @Override
    public void updateSetPosition(TotemDTO totemDTO, Integer position) {
        SetPositionUpdate setPositionUpdate = new SetPositionUpdate(position, totemDTO);

        String json = ServerUpdateMapper.convertServerMessage(setPositionUpdate);
        out.println(json);
        out.flush();

    }

    @Override
    public void updateRoundEnded(GameStateEndRoundDTO gameStateDTO, Integer roundNumber) {
        RoundEndedUpdate roundEndedUpdate = new RoundEndedUpdate(gameStateDTO, roundNumber);

        String json = ServerUpdateMapper.convertServerMessage(roundEndedUpdate);

        out.println(json);
        out.flush();
    }

    @Override
    public void updateEndGame(ScoringResultsDTO scoringResultsDTO) {
        EndGameScoringUpdate endGameScoringUpdate = new EndGameScoringUpdate(scoringResultsDTO);
        String json = ServerUpdateMapper.convertServerMessage(endGameScoringUpdate);
        out.println(json);
        out.flush();
    }

    @Override
    public void updateChooseCard(TotemDTO totemDTO, List<CardDTO> cardDTOList, Integer newFoodPoints, Integer newPrestigePoints ) {
        ChooseCardUpdate chooseCardUpdate = new ChooseCardUpdate(cardDTOList, totemDTO,  newFoodPoints, newPrestigePoints);
        String json = ServerUpdateMapper.convertServerMessage(chooseCardUpdate);
        out.println(json);
        out.flush();
        System.out.println(json);
    }

    @Override
    public void updateAddNewPlayer(TotemDTO totemDTO) {
        NewPlayerConnectedUpdate newPlayerConnectedUpdate = new NewPlayerConnectedUpdate(totemDTO);
        String json = ServerUpdateMapper.convertServerMessage(newPlayerConnectedUpdate);
        out.println(json);
        out.flush();
    }

    @Override
    public void updatePlayerState(TotemDTO totemDTO, PlayerState playerState) {
        NewPlayerStateUpdate newPlayerStateUpdate = new NewPlayerStateUpdate(playerState, totemDTO);
        String json = ServerUpdateMapper.convertServerMessage(newPlayerStateUpdate);
        out.println(json);
        out.flush();
    }

    @Override
    public void updateEventApplied(List<EventEffect> eventEffects, CardDTO event) {
        EventEffectUpdate eventEffectUpdate = new EventEffectUpdate(event, eventEffects);
        String json = ServerUpdateMapper.convertServerMessage(eventEffectUpdate);

        out.println(json);
        out.flush();
    }

    @Override
    public void updateScoringDatabase(List<GameResultEntry> leaderBoard) {
        DatabaseScoringUpdate databaseScoringUpdate = new DatabaseScoringUpdate(leaderBoard);
        String json = ServerUpdateMapper.convertServerMessage(databaseScoringUpdate);

        out.println(json);
        out.flush();
    }

    @Override
    public void updateError(GameException error) {
        ErrorGameMessage errorGameMessage = new ErrorGameMessage(error);
        String json = ServerUpdateMapper.convertServerMessage(errorGameMessage);
        out.println(json);
        out.flush();
    }

    @Override
    public void updateError(ConnectionException error) {
        ErrorConnectionMessage errorConnectionMessage = new ErrorConnectionMessage(error);
        String json = ServerUpdateMapper.convertServerMessage(errorConnectionMessage);
        out.println(json);
        out.flush();
    }

    @Override
    public void updatePlayerWaitingForReconnecting() {
        ReconnectionWaitingUpdate msg = new ReconnectionWaitingUpdate();
        String json = ServerUpdateMapper.convertServerMessage(msg);

        out.println(json);
        out.flush();
    }

    @Override
    public void updatePlayerReconnected(TotemDTO totemDTO) {
        PlayerReconnectedUpdate playerReconnectedUpdate = new PlayerReconnectedUpdate(totemDTO);
        String json = ServerUpdateMapper.convertServerMessage(playerReconnectedUpdate);

        System.out.println(json);

        out.println(json);
        out.flush();
    }

    @Override
    public void updatePlayerDisconnected(TotemDTO totemDTO, GamePhase gamePhase) {
        PlayerDisconnectedUpdate playerDisconnectedUpdate = new PlayerDisconnectedUpdate(totemDTO, gamePhase);
        String json = ServerUpdateMapper.convertServerMessage(playerDisconnectedUpdate);
        out.println(json);
        out.flush();
    }

    @Override
    public Boolean isClosed() {
        return socket.isClosed();
    }

    @Override
    public void updateAcceptedConnection(Totem totem){
        AcceptedConnectionUpdate acceptedConnectionUpdate = new AcceptedConnectionUpdate(totem);
        String json = ServerUpdateMapper.convertServerMessage(acceptedConnectionUpdate);
        out.println(json);
        out.flush();
        System.out.println("Accepted connection: " + json);
    }

    @Override
    public void close() {
        try{
            socket.close();
        }
        catch (IOException e){
            e.printStackTrace();
        }
    }

    @Override
    public void updatePong(){
        Pong pong = new Pong();
        String json = ServerUpdateMapper.convertServerMessage(pong);
        out.println(json);
        out.flush();
    }

    @Override
    public void updatePlayerActivated(GameStateDTO gameStateDTO, Totem totem){
        ReconnectionAcceptedUpdate update = new ReconnectionAcceptedUpdate(totem, gameStateDTO);
        String json = ServerUpdateMapper.convertServerMessage(update);
        out.println(json);
        out.flush();
    }

}
