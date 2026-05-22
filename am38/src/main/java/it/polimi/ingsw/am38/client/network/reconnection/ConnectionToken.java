package it.polimi.ingsw.am38.client.network.reconnection;

import com.fasterxml.jackson.annotation.*;
import it.polimi.ingsw.am38.model.board.playerHand.ColorType;
import it.polimi.ingsw.am38.model.board.playerHand.Totem;

import java.math.BigInteger;
import java.time.Instant;

@JsonIgnoreProperties(ignoreUnknown = true) // ✅ ignora campi tipo "expired"
public class ConnectionToken {

    private final BigInteger tokenId;
    private final String gameId;
    private final ColorType colorType;
    private final String playerName;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private final Instant createdAt;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private final Instant expiresAt;

    // ✅ costruttore runtime (da Totem)
    public ConnectionToken(Totem totem, String gameId, Integer secondsInterval) {
        this.tokenId = totem.getId();
        this.colorType = totem.getColor();
        this.playerName = totem.getPlayerName();
        this.gameId = gameId;
        this.createdAt = Instant.now();
        this.expiresAt = Instant.now().plusSeconds(secondsInterval);
    }

    // ✅ costruttore per Jackson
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

    public BigInteger getTokenId() {
        return tokenId;
    }

    public String getGameId() {
        return gameId;
    }

    public ColorType getColorType() {
        return colorType;
    }

    public String getPlayerName() {
        return playerName;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    @JsonIgnore
    public boolean isExpired() {
        return Instant.now().isAfter(expiresAt);
    }
}