package com.cyberheist.game.util;

import com.cyberheist.game.enums.Difficulty;
import com.cyberheist.game.enums.HintType;
import org.springframework.stereotype.Component;

/**
 * Determines what feedback tier a guess earns. Harder difficulties shrink
 * the "very close" / "critical range" bands so less information leaks per
 * guess, matching the game design brief (fewer obvious hints at higher
 * difficulty).
 */
@Component
public class HintCalculator {

    public HintType calculate(int guess, int secret, Difficulty difficulty) {
        if (guess == secret) {
            return HintType.CORRECT;
        }

        int range = difficulty.getMaxRange() - difficulty.getMinRange() + 1;
        int distance = Math.abs(guess - secret);

        // Critical / very-close bands shrink as difficulty increases.
        double criticalFraction = switch (difficulty) {
            case EASY -> 0.03;
            case MEDIUM -> 0.02;
            case HARD -> 0.012;
            case EXTREME -> 0.0; // Extreme never reveals proximity, only direction
        };
        double closeFraction = switch (difficulty) {
            case EASY -> 0.08;
            case MEDIUM -> 0.05;
            case HARD -> 0.03;
            case EXTREME -> 0.0;
        };

        int criticalBand = (int) Math.ceil(range * criticalFraction);
        int closeBand = (int) Math.ceil(range * closeFraction);

        if (criticalBand > 0 && distance <= criticalBand) {
            return HintType.CRITICAL_RANGE;
        }
        if (closeBand > 0 && distance <= closeBand) {
            return HintType.VERY_CLOSE;
        }
        return guess > secret ? HintType.TOO_HIGH : HintType.TOO_LOW;
    }
}
