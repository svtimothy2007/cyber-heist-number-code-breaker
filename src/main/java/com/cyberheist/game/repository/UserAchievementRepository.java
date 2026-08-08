package com.cyberheist.game.repository;

import com.cyberheist.game.entity.User;
import com.cyberheist.game.entity.UserAchievement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserAchievementRepository extends JpaRepository<UserAchievement, Long> {
    List<UserAchievement> findByUserOrderByUnlockedAtDesc(User user);
    boolean existsByUserAndAchievement_Code(User user, String code);
}
