package com.cyberheist.game.entity;

import com.cyberheist.game.enums.Difficulty;
import com.cyberheist.game.enums.GameResult;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * A single mission (one secret code, up to 10 attempts). Stores the secret
 * code so the guess loop can be validated server-side on every request,
 * plus a snapshot of the outcome for history / analytics purposes.
 */
@Entity
@Table(name = "games", indexes = {
        @Index(name = "idx_games_user", columnList = "user_id"),
        @Index(name = "idx_games_result", columnList = "result")
})
@Getter
@Setter
@NoArgsConstructor
public class Game {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // EAGER: the owning user is accessed for ownership checks in request flows
    // that are not always wrapped in an explicit @Transactional boundary
    // (open-in-view is disabled), so a LAZY proxy here would risk a
    // LazyInitializationException. The join is cheap (single row).
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Difficulty difficulty;

    @Column(name = "secret_code", nullable = false)
    private int secretCode;

    @Column(name = "max_attempts", nullable = false)
    private int maxAttempts = 10;

    @Column(name = "attempts_used", nullable = false)
    private int attemptsUsed = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private GameResult result = GameResult.IN_PROGRESS;

    @Column(name = "xp_earned", nullable = false)
    private int xpEarned = 0;

    @Column(name = "is_daily_challenge", nullable = false)
    private boolean dailyChallenge = false;

    @Column(name = "started_at", nullable = false)
    private LocalDateTime startedAt = LocalDateTime.now();

    @Column(name = "finished_at")
    private LocalDateTime finishedAt;

    @OneToMany(mappedBy = "game", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("attemptNumber ASC")
    private List<Guess> guesses = new ArrayList<>();

    public int getAttemptsRemaining() {
        return maxAttempts - attemptsUsed;
    }
}
