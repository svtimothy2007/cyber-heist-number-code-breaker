package com.cyberheist.game.repository;

import com.cyberheist.game.entity.Game;
import com.cyberheist.game.entity.Guess;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GuessRepository extends JpaRepository<Guess, Long> {
    List<Guess> findByGameOrderByAttemptNumberAsc(Game game);
}
