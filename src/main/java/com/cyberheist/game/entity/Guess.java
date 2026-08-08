package com.cyberheist.game.entity;

import com.cyberheist.game.enums.HintType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** A single guess submitted within a {@link Game}, with the hint returned. */
@Entity
@Table(name = "guesses", indexes = {
        @Index(name = "idx_guesses_game", columnList = "game_id")
})
@Getter
@Setter
@NoArgsConstructor
public class Guess {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "game_id", nullable = false)
    private Game game;

    @Column(name = "attempt_number", nullable = false)
    private int attemptNumber;

    @Column(name = "guessed_value", nullable = false)
    private int guessedValue;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private HintType hint;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
}
