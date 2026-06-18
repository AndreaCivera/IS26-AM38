package it.polimi.ingsw.am38.client.network.reconnection;

import com.fasterxml.jackson.annotation.*;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;

import java.math.BigInteger;
import java.time.Instant;

/**
 * Represents a token used to support client reconnection.
 *
 * <p>The token stores the information required to identify a player and the game
 * lobby to reconnect to. It includes the player's token identifier, game identifier,
 * color, player name, creation time and expiration time.</p>
 *
 * <p>Jackson annotations allow instances of this class to be serialized and
 * deserialized while ignoring unknown JSON properties. Date-time values are
 * serialized as strings.</p>
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ConnectionToken {

    private final BigInteger tokenId;
    private final String gameId;
    private final ColorType colorType;
    private final String playerName;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private final Instant createdAt;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private final Instant expiresAt;

    /**
     * Creates a new connection token from the specified player totem.
     *
     * <p>The token identifier, player color and player name are extracted from the
     * provided {@link Totem}. The creation time is set to the current instant and
     * the expiration time is computed by adding the specified number of seconds.</p>
     *
     * @param totem the totem identifying the player
     * @param gameId the identifier of the game lobby associated with the token
     * @param secondsInterval the token validity duration, in seconds
     */
    public ConnectionToken(Totem totem, String gameId, Integer secondsInterval) {
        this.tokenId = totem.getId();
        this.colorType = totem.getColor();
        this.playerName = totem.getPlayerName();
        this.gameId = gameId;
        this.createdAt = Instant.now();
        this.expiresAt = Instant.now().plusSeconds(secondsInterval);
    }

    /**
     * Creates a connection token from serialized JSON data.
     *
     * <p>If {@code createdAt} is {@code null}, the current instant is used. If
     * {@code expiresAt} is {@code null}, the expiration time is set to ten minutes
     * after the creation time.</p>
     *
     * @param playerName the name of the player associated with the token
     * @param gameId the identifier of the game lobby associated with the token
     * @param tokenId the token identifier, usually matching the player's totem id
     * @param colorType the color chosen by the player
     * @param createdAt the instant when the token was created
     * @param expiresAt the instant when the token expires
     */
    @JsonCreator
    public ConnectionToken(
            @JsonProperty("playerName") String playerName,
            @JsonProperty("gameId") String gameId,
            @JsonProperty("tokenId") BigInteger tokenId,
            @JsonProperty("colorType") ColorType colorType,
            @JsonProperty("createdAt") Instant createdAt,
            @JsonProperty("expiresAt") Instant expiresAt
    ) {
        this.playerName = playerName;
        this.gameId = gameId;
        this.tokenId = tokenId;
        this.colorType = colorType;
        this.createdAt = (createdAt != null) ? createdAt : Instant.now();
        this.expiresAt = (expiresAt != null)
                ? expiresAt
                : this.createdAt.plusSeconds(600);
    }

    /**
     * Returns the token identifier.
     *
     * @return the token identifier
     */
    public BigInteger getTokenId() {
        return tokenId;
    }

    /**
     * Returns the identifier of the game lobby associated with this token.
     *
     * @return the game lobby identifier
     */
    public String getGameId() {
        return gameId;
    }

    /**
     * Returns the player color stored in this token.
     *
     * @return the player's color
     */
    public ColorType getColorType() {
        return colorType;
    }

    /**
     * Returns the player name stored in this token.
     *
     * @return the player's name
     */
    public String getPlayerName() {
        return playerName;
    }

    /**
     * Indicates whether this token has expired.
     *
     * <p>This method is ignored during JSON serialization and deserialization because
     * it represents derived runtime information rather than stored token data.</p>
     *
     * @return {@code true} if the current instant is after the expiration instant,
     *         {@code false} otherwise
     */
    @JsonIgnore
    public boolean isExpired() {
        return Instant.now().isAfter(expiresAt);
    }
}