package com.cyberheist.game.service;

import com.cyberheist.game.entity.*;
import com.cyberheist.game.enums.Difficulty;
import com.cyberheist.game.repository.AchievementRepository;
import com.cyberheist.game.repository.UserAchievementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Evaluates achievement unlock conditions after a mission ends. New unlocks
 * are returned to the caller so the controller can surface an animated
 * "achievement unlocked" pop-up on the result page.
 */
@Service
public class AchievementService {

    private final AchievementRepository achievementRepository;
    private final UserAchievementRepository userAchievementRepository;

    public AchievementService(AchievementRepository achievementRepository,
                               UserAchievementRepository userAchievementRepository) {
        this.achievementRepository = achievementRepository;
        this.userAchievementRepository = userAchievementRepository;
    }

    @Transactional
    public List<Achievement> evaluate(User user, Game finishedGame) {
        List<Achievement> unlocked = new ArrayList<>();

        if (finishedGame.getResult() == com.cyberheist.game.enums.GameResult.WON) {
            tryUnlock(user, "FIRST_BLOOD", unlocked);

            if (finishedGame.getAttemptsUsed() <= 3) {
                tryUnlock(user, "PERFECTIONIST", unlocked);
            }
            if (finishedGame.getDifficulty() == Difficulty.HARD) {
                tryUnlock(user, "HARD_HACKER", unlocked);
            }
            if (finishedGame.getDifficulty() == Difficulty.EXTREME) {
                tryUnlock(user, "GHOST_PROTOCOL", unlocked);
            }
            if (finishedGame.isDailyChallenge()) {
                tryUnlock(user, "DAILY_BREACH", unlocked);
            }
            if (user.getGamesWon() >= 10) {
                tryUnlock(user, "CENTURION", unlocked);
            }
            if (user.getCurrentStreak() >= 3) {
                tryUnlock(user, "STREAK_3", unlocked);
            }
            if (user.getCurrentStreak() >= 10) {
                tryUnlock(user, "UNSTOPPABLE", unlocked);
            }
        }

        return unlocked;
    }

    private void tryUnlock(User user, String code, List<Achievement> unlocked) {
        if (userAchievementRepository.existsByUserAndAchievement_Code(user, code)) {
            return;
        }
        achievementRepository.findByCode(code).ifPresent(achievement -> {
            UserAchievement ua = new UserAchievement();
            ua.setUser(user);
            ua.setAchievement(achievement);
            userAchievementRepository.save(ua);
            user.setXp(user.getXp() + achievement.getXpBonus());
            unlocked.add(achievement);
        });
    }

    public List<UserAchievement> getUnlockedFor(User user) {
        return userAchievementRepository.findByUserOrderByUnlockedAtDesc(user);
    }

    public List<Achievement> getAll() {
        return achievementRepository.findAll();
    }
}
