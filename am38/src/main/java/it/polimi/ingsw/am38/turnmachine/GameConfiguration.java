package it.polimi.ingsw.am38.turnmachine;

public class GameConfiguration {
    private final Integer numOfPlayer;
    private final Integer gameId;
    private final String gameName;

    public GameConfiguration(Integer numOfPlayer, Integer gameId, String gameName) {
        this.numOfPlayer = numOfPlayer;
        this.gameId = gameId;
        this.gameName = gameName;
    }

    public Integer getNumOfPlayer() {
        return numOfPlayer;
    }

    public Integer getGameId() {
        return gameId;
    }

    public String getGameName() {
        return gameName;
    }
}
