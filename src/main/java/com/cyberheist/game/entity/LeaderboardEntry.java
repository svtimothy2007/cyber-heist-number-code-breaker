package com.cyberheist.game.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Denormalized leaderboard cache. Refreshed whenever a user's XP/level
 * changes so the global rankings page is a cheap indexed read instead of an
 * aggregate query across the full users table on every request.
 */
@Entity
@Table(name = "leaderboard", indexes = {
        @Index(name = "idx_leaderboard_xp", columnList = "xp")
})
@Getter
@Setter
@NoArgsConstructor
public class LeaderboardEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // EAGER for the same reason as Game.user — accessed outside explicit
    // transactions (e.g. LeaderboardService.getRankOf) with open-in-view off.
    @OneToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(nullable = false, length = 20)
    private String username;

    @Column(nullable = false)
    private int xp;

    @Column(nullable = false)
    private int level;

    @Column(name = "games_won", nullable = false)
    private int gamesWon;

    @Column(name = "win_percentage", nullable = false)
    private double winPercentage;

    @Column(name = "best_streak", nullable = false)
    private int bestStreak;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();
}
