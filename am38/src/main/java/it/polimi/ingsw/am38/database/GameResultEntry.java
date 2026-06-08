package it.polimi.ingsw.am38.database;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serializable;
import java.time.LocalDateTime;

public class GameResultEntry implements Serializable {

    private final String nickname;
    private final int score;
    private final int numPlayers;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private final LocalDateTime playedAt;

    @JsonCreator
    public GameResultEntry(
            @JsonProperty("nickname") String nickname,
            @JsonProperty("score") int score,
            @JsonProperty("numPlayers") int numPlayers,
            @JsonProperty("playedAt") LocalDateTime playedAt
    ) {
        this.nickname = nickname;
        this.score = score;
        this.numPlayers = numPlayers;
        this.playedAt = (playedAt != null) ? playedAt : LocalDateTime.now();
    }

    public GameResultEntry(String nickname, int score, int numPlayers) {
        this.nickname = nickname;
        this.score = score;
        this.numPlayers = numPlayers;
        this.playedAt = LocalDateTime.now();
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

    @JsonProperty("playedAt")
    public LocalDateTime getPlayedAt() {
        return playedAt;
    }
}