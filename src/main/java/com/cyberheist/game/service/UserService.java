package com.cyberheist.game.service;

import com.cyberheist.game.dto.RegisterRequest;
import com.cyberheist.game.entity.User;
import com.cyberheist.game.exception.RegistrationException;
import com.cyberheist.game.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Handles account creation and lookups. */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User register(RegisterRequest request) {
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new RegistrationException("Passwords do not match.");
        }
        if (userRepository.existsByUsernameIgnoreCase(request.getUsername())) {
            throw new RegistrationException("That handle is already taken in the network.");
        }
        if (userRepository.existsByEmailIgnoreCase(request.getEmail())) {
            throw new RegistrationException("An account already exists for that email.");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        return userRepository.save(user);
    }

    public User getByUsername(String username) {
        return userRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found: " + username));
    }

    @Transactional
    public User toggleSound(String username) {
        User user = getByUsername(username);
        user.setSoundEnabled(!user.isSoundEnabled());
        return userRepository.save(user);
    }

    @Transactional
    public User updateAvatar(String username, String avatar) {
        User user = getByUsername(username);
        user.setAvatar(avatar);
        return userRepository.save(user);
    }
}
