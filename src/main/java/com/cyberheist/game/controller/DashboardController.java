package com.cyberheist.game.controller;

import com.cyberheist.game.entity.Game;
import com.cyberheist.game.entity.User;
import com.cyberheist.game.enums.GameResult;
import com.cyberheist.game.service.AchievementService;
import com.cyberheist.game.service.GameService;
import com.cyberheist.game.service.LeaderboardService;
import com.cyberheist.game.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/** Player dashboard, statistics, and profile screens. */
@Controller
public class DashboardController {

    private final UserService userService;
    private final GameService gameService;
    private final AchievementService achievementService;
    private final LeaderboardService leaderboardService;

    public DashboardController(UserService userService, GameService gameService,
                                AchievementService achievementService, LeaderboardService leaderboardService) {
        this.userService = userService;
        this.gameService = gameService;
        this.achievementService = achievementService;
        this.leaderboardService = leaderboardService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails principal, Model model) {
        User user = userService.getByUsername(principal.getUsername());
        List<Game> recent = gameService.getRecentHistory(user);

        model.addAttribute("user", user);
        model.addAttribute("recentGames", recent);
        model.addAttribute("rank", leaderboardService.getRankOf(user));
        model.addAttribute("dailyPlayed", gameService.hasPlayedDailyToday(user));
        model.addAttribute("unlockedCount", achievementService.getUnlockedFor(user).size());
        model.addAttribute("totalAchievements", achievementService.getAll().size());
        return "dashboard";
    }

    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal UserDetails principal, Model model) {
        User user = userService.getByUsername(principal.getUsername());
        List<Game> history = gameService.getHistory(user);

        model.addAttribute("user", user);
        model.addAttribute("history", history);
        model.addAttribute("rank", leaderboardService.getRankOf(user));

        // Chart datasets ---------------------------------------------------
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM d");
        List<String> labels = history.stream()
                .sorted((a, b) -> a.getStartedAt().compareTo(b.getStartedAt()))
                .map(g -> g.getStartedAt().format(fmt))
                .collect(Collectors.toList());
        model.addAttribute("chartLabels", labels);

        long wins = history.stream().filter(g -> g.getResult() == GameResult.WON).count();
        long losses = history.stream().filter(g -> g.getResult() == GameResult.LOST).count();
        model.addAttribute("winCount", wins);
        model.addAttribute("lossCount", losses);

        List<Integer> xpTrajectory = new java.util.ArrayList<>();
        int running = 0;
        List<Game> chronological = history.stream()
                .sorted((a, b) -> a.getStartedAt().compareTo(b.getStartedAt()))
                .collect(Collectors.toList());
        for (Game g : chronological) {
            running += g.getXpEarned();
            xpTrajectory.add(running);
        }
        model.addAttribute("xpTrajectory", xpTrajectory);

        return "profile";
    }

    @GetMapping("/leaderboard")
    public String leaderboard(@AuthenticationPrincipal UserDetails principal, Model model) {
        User user = userService.getByUsername(principal.getUsername());
        model.addAttribute("entries", leaderboardService.getTopHackers());
        model.addAttribute("currentUsername", user.getUsername());
        return "leaderboard";
    }

    @GetMapping("/achievements")
    public String achievements(@AuthenticationPrincipal UserDetails principal, Model model) {
        User user = userService.getByUsername(principal.getUsername());
        var unlocked = achievementService.getUnlockedFor(user);
        java.util.Set<String> unlockedCodes = unlocked.stream()
                .map(ua -> ua.getAchievement().getCode())
                .collect(Collectors.toSet());

        model.addAttribute("all", achievementService.getAll());
        model.addAttribute("unlocked", unlocked);
        model.addAttribute("unlockedCodes", unlockedCodes);
        return "achievements";
    }
}
