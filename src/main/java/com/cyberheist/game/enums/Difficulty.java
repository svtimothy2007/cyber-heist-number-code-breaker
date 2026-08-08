package com.cyberheist.game.enums;

/**
 * Difficulty levels available for a mission. Each level defines the secret
 * code range, number of hint tiers revealed to the player, and the XP
 * multiplier awarded on a successful breach.
 */
public enum Difficulty {
    EASY(1, 50, 4, 10, "Generous hints, narrow code range."),
    MEDIUM(1, 100, 3, 20, "Standard range, standard hints."),
    HARD(1, 150, 2, 35, "Wider range, tighter feedback."),
    EXTREME(1, 250, 1, 60, "Minimal feedback, maximum reward.");

    private final int minRange;
    private final int maxRange;
    private final int hintTiers;
    private final int baseXpReward;
    private final String description;

    Difficulty(int minRange, int maxRange, int hintTiers, int baseXpReward, String description) {
        this.minRange = minRange;
        this.maxRange = maxRange;
        this.hintTiers = hintTiers;
        this.baseXpReward = baseXpReward;
        this.description = description;
    }

    public int getMinRange() { return minRange; }
    public int getMaxRange() { return maxRange; }
    public int getHintTiers() { return hintTiers; }
    public int getBaseXpReward() { return baseXpReward; }
    public String getDescription() { return description; }
}
