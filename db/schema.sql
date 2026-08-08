-- =========================================================================
-- CYBER HEIST: NUMBER CODE BREAKER — Reference Database Schema
-- =========================================================================
-- This script is provided for documentation / manual setup convenience.
-- By default the application manages the schema automatically via
-- Hibernate (spring.jpa.hibernate.ddl-auto=update in application.properties),
-- so running this script is OPTIONAL. If you prefer to manage the schema
-- yourself, run this once, then set spring.jpa.hibernate.ddl-auto=validate
-- (or none) in application.properties.
-- =========================================================================

CREATE DATABASE IF NOT EXISTS cyber_heist_db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE cyber_heist_db;

-- ---------------------------------------------------------------------
-- USERS
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(20) NOT NULL,
    email VARCHAR(120) NOT NULL,
    password VARCHAR(255) NOT NULL,
    avatar VARCHAR(40) DEFAULT 'avatar-01',
    xp INT NOT NULL DEFAULT 0,
    level INT NOT NULL DEFAULT 1,
    current_streak INT NOT NULL DEFAULT 0,
    best_streak INT NOT NULL DEFAULT 0,
    games_played INT NOT NULL DEFAULT 0,
    games_won INT NOT NULL DEFAULT 0,
    games_lost INT NOT NULL DEFAULT 0,
    sound_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    last_daily_challenge DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_users_username (username),
    UNIQUE KEY uq_users_email (email),
    KEY idx_users_xp (xp)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------
-- GAMES (missions)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS games (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    difficulty VARCHAR(20) NOT NULL,
    secret_code INT NOT NULL,
    max_attempts INT NOT NULL DEFAULT 10,
    attempts_used INT NOT NULL DEFAULT 0,
    result VARCHAR(20) NOT NULL DEFAULT 'IN_PROGRESS',
    xp_earned INT NOT NULL DEFAULT 0,
    is_daily_challenge BOOLEAN NOT NULL DEFAULT FALSE,
    started_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    finished_at DATETIME NULL,
    CONSTRAINT fk_games_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    KEY idx_games_user (user_id),
    KEY idx_games_result (result)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------
-- GUESSES (per-attempt history within a game)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS guesses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    game_id BIGINT NOT NULL,
    attempt_number INT NOT NULL,
    guessed_value INT NOT NULL,
    hint VARCHAR(20) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_guesses_game FOREIGN KEY (game_id) REFERENCES games(id) ON DELETE CASCADE,
    KEY idx_guesses_game (game_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------
-- ACHIEVEMENTS (static catalog, seeded by the application on startup)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS achievements (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(60) NOT NULL,
    title VARCHAR(100) NOT NULL,
    description VARCHAR(255) NOT NULL,
    icon VARCHAR(40) NOT NULL DEFAULT 'bi-award',
    xp_bonus INT NOT NULL DEFAULT 0,
    UNIQUE KEY uq_achievements_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------
-- USER_ACHIEVEMENTS (unlock records)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS user_achievements (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    achievement_id BIGINT NOT NULL,
    unlocked_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ua_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_ua_achievement FOREIGN KEY (achievement_id) REFERENCES achievements(id) ON DELETE CASCADE,
    CONSTRAINT uq_user_achievement UNIQUE (user_id, achievement_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------
-- LEADERBOARD (denormalized ranking cache, refreshed after each mission)
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS leaderboard (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    username VARCHAR(20) NOT NULL,
    xp INT NOT NULL DEFAULT 0,
    level INT NOT NULL DEFAULT 1,
    games_won INT NOT NULL DEFAULT 0,
    win_percentage DOUBLE NOT NULL DEFAULT 0,
    best_streak INT NOT NULL DEFAULT 0,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_leaderboard_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY uq_leaderboard_user (user_id),
    KEY idx_leaderboard_xp (xp)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
