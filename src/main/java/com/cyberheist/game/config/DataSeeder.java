package com.cyberheist.game.config;

import com.cyberheist.game.entity.Achievement;
import com.cyberheist.game.repository.AchievementRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Seeds the static achievement catalog on startup (idempotent — skips codes
 * that already exist). Keeps the achievement definitions in code, next to
 * the logic in {@code AchievementService} that unlocks them, instead of a
 * brittle external data.sql that must be kept in sync by hand.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final AchievementRepository achievementRepository;

    public DataSeeder(AchievementRepository achievementRepository) {
        this.achievementRepository = achievementRepository;
    }

    @Override
    public void run(String... args) {
        seed("FIRST_BLOOD", "First Blood", "Breach your very first system.", "bi-unlock-fill", 25);
        seed("PERFECTIONIST", "Perfectionist", "Win a mission in 3 attempts or fewer.", "bi-bullseye", 50);
        seed("HARD_HACKER", "Hard Hacker", "Successfully breach a Hard difficulty system.", "bi-shield-lock-fill", 40);
        seed("GHOST_PROTOCOL", "Ghost Protocol", "Successfully breach an Extreme difficulty system.", "bi-eye-slash-fill", 75);
        seed("DAILY_BREACH", "Daily Breach", "Complete a Daily Challenge mission.", "bi-calendar-check-fill", 30);
        seed("CENTURION", "Centurion", "Reach 10 total mission wins.", "bi-award-fill", 60);
        seed("STREAK_3", "Hot Streak", "Win 3 missions in a row.", "bi-fire", 35);
        seed("UNSTOPPABLE", "Unstoppable", "Win 10 missions in a row.", "bi-lightning-charge-fill", 100);
    }

    private void seed(String code, String title, String description, String icon, int xpBonus) {
        if (achievementRepository.findByCode(code).isPresent()) {
            return;
        }
        Achievement achievement = new Achievement();
        achievement.setCode(code);
        achievement.setTitle(title);
        achievement.setDescription(description);
        achievement.setIcon(icon);
        achievement.setXpBonus(xpBonus);
        achievementRepository.save(achievement);
    }
}
