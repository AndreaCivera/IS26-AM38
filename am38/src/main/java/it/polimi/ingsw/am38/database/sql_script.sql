DROP DATABASE IF EXISTS mesos_db;
CREATE DATABASE mesos_db;
USE mesos_db;

CREATE TABLE game_results (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nickname VARCHAR(64) NOT NULL,
    score INT NOT NULL,
    num_players SMALLINT NOT NULL CHECK (num_players >= 1),
    played_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_num_players_score
ON game_results (num_players, score);

INSERT INTO game_results (nickname, score, num_players) VALUES
('Marco', 150, 2),
('Tom', 25, 4),
('Giulia', 69, 3),
('Tony Pitony', 99, 2),
('Silviona', 66, 5),
('Davide', 37, 3),
('SirCivus', 90, 4),
('CollegaAurora', 100, 2);

INSERT INTO game_results (nickname, score, num_players) VALUES
('xX_DarkVoid_Xx', 50, 2),
('GlitchMaster99', 65, 3),
('NeonBanana', 80, 2),
('404_NotFound', 95, 4),
('QuantumPasta', 110, 3),
('LaserUnicorn', 125, 2),
('PixelGoblin', 140, 5),
('CyberPickle', 150, 3),
('OmegaPotato', 70, 2),
('VoidPenguin', 85, 3),
('TurboMuffin', 100, 4),
('CosmicZucchini', 115, 2);

