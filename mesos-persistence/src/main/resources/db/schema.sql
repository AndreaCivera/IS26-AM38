-- Mesos Leaderboard Schema (MySQL 8+)
-- Idempotent initialization script used by Docker Compose or manual setup.

CREATE DATABASE IF NOT EXISTS mesos_db;
USE mesos_db;

CREATE TABLE IF NOT EXISTS game_results (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nickname VARCHAR(64) NOT NULL,
    score INT NOT NULL,
    played_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    num_players SMALLINT NOT NULL CHECK (num_players >= 2 AND num_players <= 5)
);

-- Composite index to optimize leaderboard queries filtered by player count
-- and sorted by descending score / earliest timestamp.
CREATE INDEX idx_num_players_score
    ON game_results (num_players, score DESC, played_at ASC);
