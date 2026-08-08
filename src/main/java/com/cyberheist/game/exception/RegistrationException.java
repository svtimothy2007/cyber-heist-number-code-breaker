package com.cyberheist.game.exception;

/** Thrown when a registration request fails business validation (duplicate username/email, mismatched passwords). */
public class RegistrationException extends RuntimeException {
    public RegistrationException(String message) {
        super(message);
    }
}
