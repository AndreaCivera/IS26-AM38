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

import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.List;

/**
 * TCP-based implementation of {@link IConnection}.
 *
 * <p>This adapter serializes server update objects into JSON using {@link ServerUpdateMapper}
 * and writes them to a client's socket via the provided {@link PrintWriter}.</p>
 *
 * <p>Most methods create a specific ServerMessage instance, convert it to JSON and
 * send it to the client. The class intentionally leaves error handling to the caller
 * or upstream code (socket closure is handled in {@link #close()}).</p>
 */
public class TCPConnection implements IConnection {
    private final Socket socket;
    private final PrintWriter out;

    /**
     * Constructs a TCPConnection that sends updates over the given socket writer.
     *
     * @param socket the client's socket
     * @param out the PrintWriter used to send serialized updates to the client
     */
    public TCPConnection(Socket socket, PrintWriter out) {
        this.socket = socket;
        this.out = out;
    }

    /**
     * Sends a StartGame update to the client.
     *
     * @param gameStateDTO the game state DTO representing the game start
     */
    @Override
    public void updateStartGame(GameStateDTO gameStateDTO) {
        StartGameUpdate startGameUpdate = new StartGameUpdate(gameStateDTO);
        String json = ServerUpdateMapper.convertServerMessage(startGameUpdate);
        out.println(json);
        out.flush();
    }

    /**
     * Sends a SetPosition update to the client.
     *
     * @param totemDTO the player's totem DTO
     * @param position the position index
     */
    @Override
    public void updateSetPosition(TotemDTO totemDTO, Integer position) {
        SetPositionUpdate setPositionUpdate = new SetPositionUpdate(position, totemDTO);
        String json = ServerUpdateMapper.convertServerMessage(setPositionUpdate);
        out.println(json);
        out.flush();
    }

    /**
     * Sends a RoundEnded update to the client.
     *
     * @param gameStateDTO the end-round game state DTO
     * @param roundNumber the round number that ended
     */
    @Override
    public void updateRoundEnded(GameStateEndRoundDTO gameStateDTO, Integer roundNumber) {
        RoundEndedUpdate roundEndedUpdate = new RoundEndedUpdate(gameStateDTO, roundNumber);
        String json = ServerUpdateMapper.convertServerMessage(roundEndedUpdate);
        out.println(json);
        out.flush();
    }

    /**
     * Sends end-game scoring results to the client.
     *
     * @param scoringResultsDTO the scoring results DTO
     */
    @Override
    public void updateEndGame(ScoringResultsDTO scoringResultsDTO) {
        EndGameScoringUpdate endGameScoringUpdate = new EndGameScoringUpdate(scoringResultsDTO);
        String json = ServerUpdateMapper.convertServerMessage(endGameScoringUpdate);
        out.println(json);
        out.flush();
    }

    /**
     * Sends a choose-card update to the client containing available cards and resulting points.
     *
     * @param totemDTO the player's totem DTO
     * @param cardDTOList list of card DTOs to choose from
     * @param newFoodPoints new food points value for the player
     * @param newPrestigePoints new prestige points value for the player
     */
    @Override
    public void updateChooseCard(TotemDTO totemDTO, List<CardDTO> cardDTOList, Integer newFoodPoints, Integer newPrestigePoints ) {
        ChooseCardUpdate chooseCardUpdate = new ChooseCardUpdate(cardDTOList, totemDTO,  newFoodPoints, newPrestigePoints);
        String json = ServerUpdateMapper.convertServerMessage(chooseCardUpdate);
        out.println(json);
        out.flush();
    }

    /**
     * Notifies the client that a new player joined the game.
     *
     * @param totemDTO the DTO of the newly connected player
     */
    @Override
    public void updateAddNewPlayer(TotemDTO totemDTO) {
        NewPlayerConnectedUpdate newPlayerConnectedUpdate = new NewPlayerConnectedUpdate(totemDTO);
        String json = ServerUpdateMapper.convertServerMessage(newPlayerConnectedUpdate);
        out.println(json);
        out.flush();
    }

    /**
     * Sends a player state update to the client.
     *
     * @param totemDTO the player's totem DTO
     * @param playerState the new player state
     */
    @Override
    public void updatePlayerState(TotemDTO totemDTO, PlayerState playerState) {
        NewPlayerStateUpdate newPlayerStateUpdate = new NewPlayerStateUpdate(playerState, totemDTO);
        String json = ServerUpdateMapper.convertServerMessage(newPlayerStateUpdate);
        out.println(json);
        out.flush();
    }

    /**
     * Notifies the client that event effects were applied.
     *
     * @param eventEffects list of event effects applied
     * @param event the event card DTO related to the effects
     */
    @Override
    public void updateEventApplied(List<EventEffect> eventEffects, CardDTO event) {
        EventEffectUpdate eventEffectUpdate = new EventEffectUpdate(event, eventEffects);
        String json = ServerUpdateMapper.convertServerMessage(eventEffectUpdate);
        out.println(json);
        out.flush();
    }

    @Override
    public void updateNewPlayerTurn(List<PlayerTurnDTO> playerTurns) {
        NewPlayerTurnUpdate newPlayerTurnUpdate = new NewPlayerTurnUpdate(playerTurns);
        String json = ServerUpdateMapper.convertServerMessage(newPlayerTurnUpdate);
        out.println(json);
        out.flush();
    }

    /**
     * Sends leaderboard data retrieved from the database to the client.
     *
     * @param leaderBoard list of {@link GameResultEntry} entries
     */
    @Override
    public void updateScoringDatabase(List<GameResultEntry> leaderBoard) {
        DatabaseScoringUpdate databaseScoringUpdate = new DatabaseScoringUpdate(leaderBoard);
        String json = ServerUpdateMapper.convertServerMessage(databaseScoringUpdate);
        out.println(json);
        out.flush();
    }

    /**
     * Sends a game error message to the client.
     *
     * @param error the {@link GameException} to forward
     */
    @Override
    public void updateError(GameException error) {
        ErrorGameMessage errorGameMessage = new ErrorGameMessage(error);
        String json = ServerUpdateMapper.convertServerMessage(errorGameMessage);
        out.println(json);
        out.flush();
    }

    /**
     * Sends a connection error message to the client.
     *
     * @param error the {@link ConnectionException} to forward
     */
    @Override
    public void updateError(ConnectionException error) {
        ErrorConnectionMessage errorConnectionMessage = new ErrorConnectionMessage(error);
        String json = ServerUpdateMapper.convertServerMessage(errorConnectionMessage);
        out.println(json);
        out.flush();
    }

    /**
     * Notifies the client that the server is waiting for the player's reconnection.
     */
    @Override
    public void updatePlayerWaitingForReconnecting() {
        ReconnectionWaitingUpdate msg = new ReconnectionWaitingUpdate();
        String json = ServerUpdateMapper.convertServerMessage(msg);
        out.println(json);
        out.flush();
    }

    /**
     * Notifies the client that a player has reconnected.
     *
     * @param totemDTO the reconnected player's totem DTO
     */
    @Override
    public void updatePlayerReconnected(TotemDTO totemDTO) {
        PlayerReconnectedUpdate playerReconnectedUpdate = new PlayerReconnectedUpdate(totemDTO);
        String json = ServerUpdateMapper.convertServerMessage(playerReconnectedUpdate);
        out.println(json);
        out.flush();
    }

    /**
     * Notifies the client that a player disconnected and includes the current game phase.
     *
     * @param totemDTO the disconnected player's totem DTO
     * @param gamePhase the current {@link GamePhase}
     */
    @Override
    public void updatePlayerDisconnected(TotemDTO totemDTO, GamePhase gamePhase) {
        PlayerDisconnectedUpdate playerDisconnectedUpdate = new PlayerDisconnectedUpdate(totemDTO, gamePhase);
        String json = ServerUpdateMapper.convertServerMessage(playerDisconnectedUpdate);
        out.println(json);
        out.flush();
    }

    /**
     * Returns whether the underlying socket is closed.
     *
     * @return true if the socket is closed, false otherwise
     */
    @Override
    public Boolean isClosed() {
        return socket.isClosed();
    }

    /**
     * Notifies the client that their connection has been accepted and provides the assigned totem.
     *
     * @param totem the assigned {@link Totem}
     */
    @Override
    public void updateAcceptedConnection(Totem totem){
        AcceptedConnectionUpdate acceptedConnectionUpdate = new AcceptedConnectionUpdate(totem);
        String json = ServerUpdateMapper.convertServerMessage(acceptedConnectionUpdate);
        out.println(json);
        out.flush();
        System.out.println("Accepted connection: " + json);
    }

    /**
     * Closes the underlying socket.
     */
    @Override
    public void close() {
        try{
            socket.close();
        }
        catch (IOException e){
            e.printStackTrace();
        }
    }

    /**
     * Sends a pong/heartbeat message to the client.
     */
    @Override
    public void updatePong(){
        Pong pong = new Pong();
        String json = ServerUpdateMapper.convertServerMessage(pong);
        out.println(json);
        out.flush();
    }

    /**
     * Sends a reconnection accepted update including the full game state for activation.
     *
     * @param gameStateDTO the current {@link GameStateDTO}
     * @param totem the player's {@link Totem}
     */
    @Override
    public void updatePlayerActivated(GameStateDTO gameStateDTO, Totem totem){
        ReconnectionAcceptedUpdate update = new ReconnectionAcceptedUpdate(totem, gameStateDTO);
        String json = ServerUpdateMapper.convertServerMessage(update);
        out.println(json);
        out.flush();
    }
}