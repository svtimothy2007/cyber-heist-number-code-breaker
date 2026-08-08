package com.cyberheist.game.exception;

/** Thrown for any invalid game-flow operation (bad guess, wrong owner, finished game, etc.). */
public class GameException extends RuntimeException {
    public GameException(String message) {
        super(message);
    }
}
