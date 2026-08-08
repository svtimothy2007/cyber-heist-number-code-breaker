package com.cyberheist.game.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * A registered hacker (player) account. Holds authentication credentials as
 * well as the denormalized progression counters (XP, level, streak) that
 * drive the dashboard and leaderboard without needing to re-aggregate the
 * full game history on every page load.
 */
@Entity
@Table(name = "users", indexes = {
        @Index(name = "idx_users_username", columnList = "username", unique = true),
        @Index(name = "idx_users_xp", columnList = "xp")
})
@Getter
@Setter
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(min = 3, max = 20)
    @Column(nullable = false, unique = true, length = 20)
    private String username;

    @NotBlank
    @Email
    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @NotBlank
    @Column(nullable = false, length = 255)
    private String password;

    @Column(length = 40)
    private String avatar = "avatar-01";

    @Column(nullable = false)
    private int xp = 0;

    @Column(nullable = false)
    private int level = 1;

    @Column(name = "current_streak", nullable = false)
    private int currentStreak = 0;

    @Column(name = "best_streak", nullable = false)
    private int bestStreak = 0;

    @Column(name = "games_played", nullable = false)
    private int gamesPlayed = 0;

    @Column(name = "games_won", nullable = false)
    private int gamesWon = 0;

    @Column(name = "games_lost", nullable = false)
    private int gamesLost = 0;

    @Column(name = "sound_enabled", nullable = false)
    private boolean soundEnabled = true;

    @Column(name = "last_daily_challenge")
    private LocalDateTime lastDailyChallenge;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Game> games = new ArrayList<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<UserAchievement> achievements = new HashSet<>();

    public double getWinPercentage() {
        return gamesPlayed == 0 ? 0.0 : Math.round((gamesWon * 10000.0) / gamesPlayed) / 100.0;
    }

    /**
     * Levels use a flat 150 XP-per-level curve: total XP needed to reach
     * level L is (L - 1) * 150. These helpers derive the progress bar
     * values shown on the dashboard from the raw xp counter.
     */
    private static final int XP_PER_LEVEL = 150;

    public int getXpForNextLevel() {
        return XP_PER_LEVEL;
    }

    public int getXpIntoCurrentLevel() {
        return xp % XP_PER_LEVEL;
    }

    public static int levelForXp(int totalXp) {
        return (totalXp / XP_PER_LEVEL) + 1;
    }
}
