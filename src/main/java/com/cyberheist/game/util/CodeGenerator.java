package com.cyberheist.game.util;

import com.cyberheist.game.enums.Difficulty;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

/** Generates the secret code for a new mission within a difficulty's range. */
@Component
public class CodeGenerator {

    private final SecureRandom random = new SecureRandom();

    public int generate(Difficulty difficulty) {
        int min = difficulty.getMinRange();
        int max = difficulty.getMaxRange();
        return min + random.nextInt(max - min + 1);
    }

    /** Deterministic "code of the day" for the Daily Challenge, seeded by the calendar date. */
    public int generateDaily(Difficulty difficulty, long daySeed) {
        SecureRandom seeded = new SecureRandom();
        seeded.setSeed(daySeed);
        int min = difficulty.getMinRange();
        int max = difficulty.getMaxRange();
        return min + seeded.nextInt(max - min + 1);
    }
}
