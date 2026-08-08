package com.cyberheist.game.service;

import com.cyberheist.game.entity.LeaderboardEntry;
import com.cyberheist.game.entity.User;
import com.cyberheist.game.repository.LeaderboardRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/** Keeps the denormalized leaderboard cache in sync with user progression. */
@Service
public class LeaderboardService {

    private final LeaderboardRepository leaderboardRepository;

    public LeaderboardService(LeaderboardRepository leaderboardRepository) {
        this.leaderboardRepository = leaderboardRepository;
    }

    @Transactional
    public void refresh(User user) {
        LeaderboardEntry entry = leaderboardRepository.findByUser(user).orElseGet(() -> {
            LeaderboardEntry e = new LeaderboardEntry();
            e.setUser(user);
            return e;
        });
        entry.setUsername(user.getUsername());
        entry.setXp(user.getXp());
        entry.setLevel(user.getLevel());
        entry.setGamesWon(user.getGamesWon());
        entry.setWinPercentage(user.getWinPercentage());
        entry.setBestStreak(user.getBestStreak());
        entry.setUpdatedAt(LocalDateTime.now());
        leaderboardRepository.save(entry);
    }

    public List<LeaderboardEntry> getTopHackers() {
        return leaderboardRepository.findTop50ByOrderByXpDesc();
    }

    public int getRankOf(User user) {
        List<LeaderboardEntry> top = getTopHackers();
        for (int i = 0; i < top.size(); i++) {
            if (top.get(i).getUser().getId().equals(user.getId())) {
                return i + 1;
            }
        }
        return top.size() + 1;
    }
}
