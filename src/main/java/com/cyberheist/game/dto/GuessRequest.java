package com.cyberheist.game.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/** A single guess submission for an active mission. */
@Getter
@Setter
public class GuessRequest {

    @NotNull(message = "Enter a number")
    @Min(value = 1, message = "Code must be at least 1")
    @Max(value = 250, message = "Code is out of range")
    private Integer value;
}
