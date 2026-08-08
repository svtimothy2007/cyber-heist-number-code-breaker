package com.cyberheist.game.controller;

import com.cyberheist.game.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Small AJAX endpoints for the settings panel (sound toggle, avatar pick). */
@RestController
@RequestMapping("/settings")
public class SettingsController {

    private final UserService userService;

    public SettingsController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/sound")
    public ResponseEntity<?> toggleSound(@AuthenticationPrincipal UserDetails principal) {
        var user = userService.toggleSound(principal.getUsername());
        return ResponseEntity.ok(Map.of("soundEnabled", user.isSoundEnabled()));
    }

    @PostMapping("/avatar")
    public ResponseEntity<?> setAvatar(@AuthenticationPrincipal UserDetails principal, @RequestParam String avatar) {
        var user = userService.updateAvatar(principal.getUsername(), avatar);
        return ResponseEntity.ok(Map.of("avatar", user.getAvatar()));
    }
}
