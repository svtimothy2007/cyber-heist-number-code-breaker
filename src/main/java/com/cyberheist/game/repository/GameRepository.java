package com.cyberheist.game.repository;

import com.cyberheist.game.entity.Game;
import com.cyberheist.game.entity.User;
import com.cyberheist.game.enums.GameResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GameRepository extends JpaRepository<Game, Long> {
    List<Game> findByUserOrderByStartedAtDesc(User user);
    List<Game> findTop10ByUserOrderByStartedAtDesc(User user);
    Optional<Game> findFirstByUserAndResultOrderByStartedAtDesc(User user, GameResult result);
    long countByUserAndDailyChallengeTrue(User user);
}
