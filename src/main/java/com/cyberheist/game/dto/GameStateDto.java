package com.cyberheist.game.dto;

import com.cyberheist.game.enums.Difficulty;
import com.cyberheist.game.enums.GameResult;
import com.cyberheist.game.enums.HintType;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

/**
 * Read-only view of an in-progress or finished mission, shaped for the
 * Thymeleaf game screen and its JavaScript-driven animations.
 */
@Getter
@AllArgsConstructor
public class GameStateDto {
    private Long gameId;
    private Difficulty difficulty;
    private int minRange;
    private int maxRange;
    private int maxAttempts;
    private int attemptsUsed;
    private int attemptsRemaining;
    private GameResult result;
    private int xpEarned;
    private Integer revealedCode; // only populated once the game has ended
    private List<GuessView> guesses;
    private HintType lastHint;

    @Getter
    @AllArgsConstructor
    public static class GuessView {
        private int attemptNumber;
        private int value;
        private HintType hint;
    }
}
