package it.polimi.ingsw.am38.database;

import java.time.LocalDateTime;

public record GameResultEntry(
        int           position,
        String        nickname,
        int           score,
        int           numPlayers,
        LocalDateTime playedAt
) {}
