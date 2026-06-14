package it.polimi.ingsw.am38.database;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Represents a single game result entry.
 * <p>
 * This class stores the nickname of the player, the score achieved,
 * the number of players in the game, and the date and time when the
 * game was played.
 * </p>
 *
 * <p>
 * It implements {@link Serializable} and supports JSON serialization
 * and deserialization through Jackson annotations.
 * </p>
 */
public class GameResultEntry implements Serializable {

    /**
     * The nickname of the player.
     */
    private final String nickname;

    /**
     * The score achieved by the player.
     */
    private final int score;

    /**
     * The number of players in the game.
     */
    private final int numPlayers;

    /**
     * The date and time when the game was played.
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private final LocalDateTime playedAt;

    /**
     * Creates a new game result entry with the specified values.
     * <p>
     * If {@code playedAt} is {@code null}, the current date and time
     * are used instead.
     * </p>
     *
     * @param nickname the player's nickname
     * @param score the player's score
     * @param numPlayers the number of players in the game
     * @param playedAt the date and time when the game was played;
     *                 if {@code null}, the current date and time is used
     */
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

    /**
     * Creates a new game result entry using the current date and time
     * as the play timestamp.
     *
     * @param nickname the player's nickname
     * @param score the player's score
     * @param numPlayers the number of players in the game
     */
    public GameResultEntry(String nickname, int score, int numPlayers) {
        this.nickname = nickname;
        this.score = score;
        this.numPlayers = numPlayers;
        this.playedAt = LocalDateTime.now();
    }

    /**
     * Returns the player's nickname.
     *
     * @return the player's nickname
     */
    public String getNickname() {
        return nickname;
    }

    /**
     * Returns the player's score.
     *
     * @return the player's score
     */
    public int getScore() {
        return score;
    }

    /**
     * Returns the number of players in the game.
     *
     * @return the number of players
     */
    public int getNumPlayers() {
        return numPlayers;
    }

    /**
     * Returns the date and time when the game was played.
     *
     * @return the play timestamp
     */
    @JsonProperty("playedAt")
    public LocalDateTime getPlayedAt() {
        return playedAt;
    }
}
