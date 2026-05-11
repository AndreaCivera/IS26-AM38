package it.polimi.ingsw.am38.database;

import java.time.LocalDateTime;

public class GameResultEntry {
    private final String nickname;
    private final int score;
    private final int numPlayers;
    private final LocalDateTime playedAt;

    public GameResultEntry(String nickname, int score, int numPlayers) {
        this.nickname = nickname;
        this.score = score;
        this.numPlayers = numPlayers;
        this.playedAt = LocalDateTime.now();
    }

    public GameResultEntry(String nickname, int score, int numPlayers, LocalDateTime playedAt) {
        this.nickname = nickname;
        this.score = score;
        this.numPlayers = numPlayers;
        this.playedAt = playedAt;
    }


    public String getNickname() {
        return nickname;
    }

    public int getScore() {
        return score;
    }

    public int getNumPlayers() {
        return numPlayers;
    }

    public LocalDateTime getPlayedAt() {
        return playedAt;
    }
}