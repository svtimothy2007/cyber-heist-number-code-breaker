package com.cyberheist.game.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/** Registration form payload, validated before a {@code User} is created. */
@Getter
@Setter
public class RegisterRequest {

    @NotBlank(message = "Handle is required")
    @Size(min = 3, max = 20, message = "Handle must be 3-20 characters")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "Handle may only contain letters, numbers and underscores")
    private String username;

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email address")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, max = 100, message = "Password must be at least 6 characters")
    private String password;

    @NotBlank(message = "Please confirm your password")
    private String confirmPassword;
}
