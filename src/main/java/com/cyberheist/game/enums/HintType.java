package com.cyberheist.game.enums;

/** Feedback category returned to the player after each guess. */
public enum HintType {
    TOO_HIGH("Too High", "The signal weakens above this value."),
    TOO_LOW("Too Low", "The signal weakens below this value."),
    VERY_CLOSE("Very Close", "Firewall integrity dropping fast!"),
    CRITICAL_RANGE("Critical Range", "You are inside the breach radius!"),
    CORRECT("Access Granted", "System breached successfully.");

    private final String label;
    private final String message;

    HintType(String label, String message) {
        this.label = label;
        this.message = message;
    }

    public String getLabel() { return label; }
    public String getMessage() { return message; }
}
