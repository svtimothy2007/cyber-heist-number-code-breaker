package com.cyberheist.game.controller;

import com.cyberheist.game.dto.GameStateDto;
import com.cyberheist.game.dto.GuessRequest;
import com.cyberheist.game.entity.Achievement;
import com.cyberheist.game.entity.Game;
import com.cyberheist.game.entity.User;
import com.cyberheist.game.enums.Difficulty;
import com.cyberheist.game.exception.GameException;
import com.cyberheist.game.service.GameService;
import com.cyberheist.game.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** Mission selection, active gameplay screen, and the AJAX guess endpoint. */
@Controller
@RequestMapping("/game")
public class GameController {

    private final GameService gameService;
    private final UserService userService;

    public GameController(GameService gameService, UserService userService) {
        this.gameService = gameService;
        this.userService = userService;
    }

    @GetMapping("/select")
    public String selectDifficulty(@AuthenticationPrincipal UserDetails principal, Model model) {
        User user = userService.getByUsername(principal.getUsername());
        model.addAttribute("difficulties", Difficulty.values());
        model.addAttribute("dailyPlayed", gameService.hasPlayedDailyToday(user));
        return "game/select-difficulty";
    }

    @PostMapping("/start")
    public String start(@AuthenticationPrincipal UserDetails principal,
                         @RequestParam Difficulty difficulty,
                         @RequestParam(required = false, defaultValue = "false") boolean daily) {
        User user = userService.getByUsername(principal.getUsername());

        if (daily && gameService.hasPlayedDailyToday(user)) {
            throw new GameException("You already completed today's Daily Challenge. Come back tomorrow, hacker.");
        }

        Game game = gameService.startMission(user, difficulty, daily);
        if (daily) {
            gameService.markDailyPlayed(user);
        }
        return "redirect:/game/play/" + game.getId();
    }

    @GetMapping("/play/{id}")
    public String play(@AuthenticationPrincipal UserDetails principal, @PathVariable Long id, Model model) {
        User user = userService.getByUsername(principal.getUsername());
        GameService.GameAndState view = gameService.loadPlayView(user, id);

        model.addAttribute("game", view.game());
        model.addAttribute("state", view.state());
        model.addAttribute("soundEnabled", user.isSoundEnabled());
        return "game/play";
    }

    @PostMapping("/{id}/guess")
    @ResponseBody
    public ResponseEntity<?> guess(@AuthenticationPrincipal UserDetails principal, @PathVariable Long id,
                                    @Valid @RequestBody GuessRequest request, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", bindingResult.getFieldError() != null
                            ? bindingResult.getFieldError().getDefaultMessage() : "Invalid guess"));
        }

        User user = userService.getByUsername(principal.getUsername());
        GameService.GuessOutcome outcome = gameService.submitGuess(user, id, request.getValue());

        GameStateDto state = outcome.state();
        List<Achievement> achievements = outcome.newAchievements();

        return ResponseEntity.ok(Map.of(
                "state", state,
                "hint", outcome.hint(),
                "newAchievements", achievements,
                "playerXp", user.getXp(),
                "playerLevel", user.getLevel(),
                "playerStreak", user.getCurrentStreak()
        ));
    }
}
