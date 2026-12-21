-- Mesos Leaderboard Schema (PostgreSQL 14+)
-- Optional schema for running the leaderboard backed by PostgreSQL.

CREATE TABLE IF NOT EXISTS game_results (
    id SERIAL PRIMARY KEY,
    nickname VARCHAR(64) NOT NULL,
    score INT NOT NULL,
    played_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    num_players SMALLINT NOT NULL CHECK (num_players >= 2 AND num_players <= 5)
);

CREATE INDEX IF NOT EXISTS idx_num_players_score
    ON game_results (num_players, score DESC, played_at ASC);
