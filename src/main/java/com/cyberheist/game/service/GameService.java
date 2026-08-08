package com.cyberheist.game.service;

import com.cyberheist.game.dto.GameStateDto;
import com.cyberheist.game.entity.Achievement;
import com.cyberheist.game.entity.Game;
import com.cyberheist.game.entity.Guess;
import com.cyberheist.game.entity.User;
import com.cyberheist.game.enums.Difficulty;
import com.cyberheist.game.enums.GameResult;
import com.cyberheist.game.enums.HintType;
import com.cyberheist.game.exception.GameException;
import com.cyberheist.game.repository.GameRepository;
import com.cyberheist.game.repository.GuessRepository;
import com.cyberheist.game.repository.UserRepository;
import com.cyberheist.game.util.CodeGenerator;
import com.cyberheist.game.util.HintCalculator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Core gameplay engine: mission creation, guess validation/scoring, XP and
 * level-up bookkeeping, and streak tracking. All mutation methods are
 * transactional so a mission's state can never be left half-updated.
 */
@Service
public class GameService {

    private final GameRepository gameRepository;
    private final GuessRepository guessRepository;
    private final UserRepository userRepository;
    private final CodeGenerator codeGenerator;
    private final HintCalculator hintCalculator;
    private final AchievementService achievementService;
    private final LeaderboardService leaderboardService;

    public GameService(GameRepository gameRepository, GuessRepository guessRepository,
                        UserRepository userRepository, CodeGenerator codeGenerator,
                        HintCalculator hintCalculator, AchievementService achievementService,
                        LeaderboardService leaderboardService) {
        this.gameRepository = gameRepository;
        this.guessRepository = guessRepository;
        this.userRepository = userRepository;
        this.codeGenerator = codeGenerator;
        this.hintCalculator = hintCalculator;
        this.achievementService = achievementService;
        this.leaderboardService = leaderboardService;
    }

    @Transactional
    public Game startMission(User user, Difficulty difficulty, boolean daily) {
        Game game = new Game();
        game.setUser(user);
        game.setDifficulty(difficulty);
        game.setMaxAttempts(10);
        game.setDailyChallenge(daily);

        int secret = daily
                ? codeGenerator.generateDaily(difficulty, dailySeed())
                : codeGenerator.generate(difficulty);
        game.setSecretCode(secret);

        return gameRepository.save(game);
    }

    private long dailySeed() {
        // Same seed for every player on a given calendar day (UTC).
        return LocalDate.now(ZoneOffset.UTC).toEpochDay();
    }

    @Transactional(readOnly = true)
    public Game getOwnedGame(User user, Long gameId) {
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new GameException("Mission record not found."));
        if (!game.getUser().getId().equals(user.getId())) {
            throw new GameException("Access denied: this mission belongs to another hacker.");
        }
        return game;
    }

    /**
     * Loads a mission and its full guess history in one transaction, so the
     * lazily-fetched {@code guesses} collection on {@link Game} is safely
     * initialised before the persistence context closes (open-in-view is
     * disabled for this application).
     */
    @Transactional(readOnly = true)
    public GameAndState loadPlayView(User user, Long gameId) {
        Game game = getOwnedGame(user, gameId);
        GameStateDto dto = toDto(game);
        return new GameAndState(game, dto);
    }

    /** Bundles a mission entity (for simple scalar rendering) with its precomputed state DTO. */
    public record GameAndState(Game game, GameStateDto state) {}

    /**
     * Applies a guess to an active mission, returning the newly-computed hint.
     * Also finalises the mission (win/loss) and updates XP/streaks/leaderboard
     * when the guess is correct or attempts are exhausted.
     */
    @Transactional
    public GuessOutcome submitGuess(User user, Long gameId, int value) {
        Game game = getOwnedGame(user, gameId);

        if (game.getResult() != GameResult.IN_PROGRESS) {
            throw new GameException("This mission has already concluded.");
        }
        if (game.getAttemptsUsed() >= game.getMaxAttempts()) {
            throw new GameException("No attempts remaining on this mission.");
        }
        if (value < game.getDifficulty().getMinRange() || value > game.getDifficulty().getMaxRange()) {
            throw new GameException("Guess must be between " + game.getDifficulty().getMinRange()
                    + " and " + game.getDifficulty().getMaxRange() + ".");
        }

        HintType hint = hintCalculator.calculate(value, game.getSecretCode(), game.getDifficulty());

        game.setAttemptsUsed(game.getAttemptsUsed() + 1);

        Guess guess = new Guess();
        guess.setGame(game);
        guess.setAttemptNumber(game.getAttemptsUsed());
        guess.setGuessedValue(value);
        guess.setHint(hint);
        guessRepository.save(guess);
        // Keep the in-memory collection in sync so toDto() below (and any other
        // access within this same transaction) sees the guess we just persisted,
        // without relying on a fresh SELECT of the lazy "guesses" collection.
        game.getGuesses().add(guess);

        List<Achievement> unlocked = List.of();
        boolean justFinished = false;

        if (hint == HintType.CORRECT) {
            finalizeGame(game, user, GameResult.WON);
            unlocked = achievementService.evaluate(user, game);
            justFinished = true;
        } else if (game.getAttemptsUsed() >= game.getMaxAttempts()) {
            finalizeGame(game, user, GameResult.LOST);
            justFinished = true;
        }

        if (justFinished) {
            userRepository.save(user);
            leaderboardService.refresh(user);
        }

        return new GuessOutcome(toDto(game), hint, unlocked);
    }

    private void finalizeGame(Game game, User user, GameResult result) {
        game.setResult(result);
        game.setFinishedAt(LocalDateTime.now());

        user.setGamesPlayed(user.getGamesPlayed() + 1);

        if (result == GameResult.WON) {
            int xp = computeXpReward(game);
            game.setXpEarned(xp);
            user.setXp(user.getXp() + xp);
            user.setLevel(User.levelForXp(user.getXp()));
            user.setGamesWon(user.getGamesWon() + 1);
            user.setCurrentStreak(user.getCurrentStreak() + 1);
            user.setBestStreak(Math.max(user.getBestStreak(), user.getCurrentStreak()));
        } else {
            user.setGamesLost(user.getGamesLost() + 1);
            user.setCurrentStreak(0);
        }
    }

    private int computeXpReward(Game game) {
        int base = game.getDifficulty().getBaseXpReward();
        // Fewer attempts used = efficiency bonus, up to +100%.
        double efficiency = 1.0 + ((game.getMaxAttempts() - game.getAttemptsUsed()) / (double) game.getMaxAttempts());
        int reward = (int) Math.round(base * efficiency);
        return game.isDailyChallenge() ? reward + 25 : reward;
    }

    public GameStateDto toDto(Game game) {
        List<GameStateDto.GuessView> views = game.getGuesses().stream()
                .map(g -> new GameStateDto.GuessView(g.getAttemptNumber(), g.getGuessedValue(), g.getHint()))
                .collect(Collectors.toList());

        HintType lastHint = views.isEmpty() ? null : views.get(views.size() - 1).getHint();
        Integer revealed = game.getResult() == GameResult.IN_PROGRESS ? null : game.getSecretCode();

        return new GameStateDto(
                game.getId(),
                game.getDifficulty(),
                game.getDifficulty().getMinRange(),
                game.getDifficulty().getMaxRange(),
                game.getMaxAttempts(),
                game.getAttemptsUsed(),
                game.getAttemptsRemaining(),
                game.getResult(),
                game.getXpEarned(),
                revealed,
                views,
                lastHint
        );
    }

    public List<Game> getHistory(User user) {
        return gameRepository.findByUserOrderByStartedAtDesc(user);
    }

    public List<Game> getRecentHistory(User user) {
        return gameRepository.findTop10ByUserOrderByStartedAtDesc(user);
    }

    public boolean hasPlayedDailyToday(User user) {
        return user.getLastDailyChallenge() != null
                && user.getLastDailyChallenge().toLocalDate().isEqual(LocalDate.now(ZoneOffset.UTC));
    }

    @Transactional
    public void markDailyPlayed(User user) {
        user.setLastDailyChallenge(LocalDateTime.now());
        userRepository.save(user);
    }

    /** Bundles the result of a guess with any achievements it unlocked, for the controller/view layer. */
    public record GuessOutcome(GameStateDto state, HintType hint, List<Achievement> newAchievements) {}
}
