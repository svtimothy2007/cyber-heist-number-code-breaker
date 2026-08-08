package com.cyberheist.game.repository;

import com.cyberheist.game.entity.LeaderboardEntry;
import com.cyberheist.game.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LeaderboardRepository extends JpaRepository<LeaderboardEntry, Long> {
    Optional<LeaderboardEntry> findByUser(User user);
    List<LeaderboardEntry> findTop50ByOrderByXpDesc();
}
