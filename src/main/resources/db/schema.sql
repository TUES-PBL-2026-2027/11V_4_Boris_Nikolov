-- HoopSim: схема на базата (MySQL 8, InnoDB, utf8mb4)

-- ===== Импортирани данни (зареждат се веднъж от CSV) =====

CREATE TABLE season (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    start_year  SMALLINT NOT NULL UNIQUE,          -- 1995 = сезон 1995-96
    CHECK (start_year >= 1979)                      -- от първия сезон с тройки
);

CREATE TABLE franchise (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    abbreviation  VARCHAR(3)  NOT NULL,
    name          VARCHAR(50) NOT NULL,
    UNIQUE (abbreviation, name)                     -- преместен отбор = нов ред
);

CREATE TABLE player (
    id    INT AUTO_INCREMENT PRIMARY KEY,
    name  VARCHAR(100) NOT NULL                     -- не е UNIQUE: има съименници
);

CREATE TABLE player_season (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    player_id     INT NOT NULL,
    season_id     INT NOT NULL,
    franchise_id  INT NOT NULL,
    position      VARCHAR(5),
    games         SMALLINT     NOT NULL,
    minutes_pg    DECIMAL(4,1) NOT NULL,            -- всичко е средно на мач
    fga           DECIMAL(4,1) NOT NULL,
    fg3a          DECIMAL(4,1) NOT NULL,
    fta           DECIMAL(4,1) NOT NULL,
    orb           DECIMAL(4,1) NOT NULL,
    drb           DECIMAL(4,1) NOT NULL,
    ast           DECIMAL(4,1) NOT NULL,
    stl           DECIMAL(4,1) NOT NULL,
    blk           DECIMAL(4,1) NOT NULL,
    tov           DECIMAL(4,1) NOT NULL,
    pts           DECIMAL(4,1) NOT NULL,
    fg2_pct       DECIMAL(4,3) NULL,                -- NULL = 0 опита, не 0%
    fg3_pct       DECIMAL(4,3) NULL,
    ft_pct        DECIMAL(4,3) NULL,
    UNIQUE (player_id, season_id, franchise_id),    -- трейд през сезона = 2 реда
    FOREIGN KEY (player_id)    REFERENCES player(id),
    FOREIGN KEY (season_id)    REFERENCES season(id),
    FOREIGN KEY (franchise_id) REFERENCES franchise(id)
);

-- ===== Собствени отбори =====

CREATE TABLE custom_team (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(50) NOT NULL UNIQUE,
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE custom_team_member (
    custom_team_id    INT NOT NULL,
    player_season_id  INT NOT NULL,
    slot              TINYINT NOT NULL,             -- 1-5 титуляри, 6-8 резерви
    PRIMARY KEY (custom_team_id, player_season_id),
    UNIQUE (custom_team_id, slot),
    CHECK (slot BETWEEN 1 AND 8),
    FOREIGN KEY (custom_team_id)   REFERENCES custom_team(id) ON DELETE CASCADE,
    FOREIGN KEY (player_season_id) REFERENCES player_season(id)
);

-- ===== Изиграни мачове =====

CREATE TABLE series (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    team_a_label  VARCHAR(80) NOT NULL,
    team_b_label  VARCHAR(80) NOT NULL,
    created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE game (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    series_id    INT NULL,                          -- NULL = единичен мач
    game_number  TINYINT NULL,                      -- 1-7 в серия
    seed         BIGINT NOT NULL,
    played_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    home_label   VARCHAR(80) NOT NULL,
    away_label   VARCHAR(80) NOT NULL,
    home_score   SMALLINT NOT NULL,                 -- кеш, иначе се смята от събитията
    away_score   SMALLINT NOT NULL,
    UNIQUE (series_id, game_number),
    FOREIGN KEY (series_id) REFERENCES series(id) ON DELETE CASCADE
);

CREATE TABLE game_roster (
    game_id           INT NOT NULL,
    player_season_id  INT NOT NULL,
    side              ENUM('HOME', 'AWAY') NOT NULL,
    slot              TINYINT NOT NULL,             -- 1-5 титуляри, 6-8 резерви
    PRIMARY KEY (game_id, player_season_id),
    UNIQUE (game_id, side, slot),
    CHECK (slot BETWEEN 1 AND 8),
    FOREIGN KEY (game_id)          REFERENCES game(id) ON DELETE CASCADE,
    FOREIGN KEY (player_season_id) REFERENCES player_season(id)
);

CREATE TABLE game_event (
    game_id                 INT NOT NULL,
    seq                     INT NOT NULL,           -- пореден номер в мача
    period                  TINYINT NOT NULL,       -- 1-4, 5+ = продължения
    clock_seconds           SMALLINT NOT NULL,      -- оставащи секунди в периода
    type                    ENUM('SHOT', 'FREE_THROW', 'PASS', 'REBOUND',
                                 'TURNOVER', 'SUBSTITUTION', 'PERIOD_END') NOT NULL,
    player_season_id        INT NULL,               -- NULL само при PERIOD_END
    other_player_season_id  INT NULL,               -- асистент / откраднал / излизащ
    shot_value              TINYINT NULL,           -- 1, 2 или 3 (само за стрелба)
    made                    BOOLEAN NULL,           -- точки = made * shot_value
    x                       DECIMAL(4,1) NULL,      -- координати на игрището във футове
    y                       DECIMAL(4,1) NULL,
    PRIMARY KEY (game_id, seq),
    CHECK (shot_value BETWEEN 1 AND 3),
    FOREIGN KEY (game_id) REFERENCES game(id) ON DELETE CASCADE,
    -- играчът в събитието трябва да е в състава на същия мач:
    FOREIGN KEY (game_id, player_season_id)
        REFERENCES game_roster(game_id, player_season_id) ON DELETE CASCADE,
    FOREIGN KEY (game_id, other_player_season_id)
        REFERENCES game_roster(game_id, player_season_id) ON DELETE CASCADE
);
