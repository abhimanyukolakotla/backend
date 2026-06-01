package com.spotify.automation.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> getCurrentUser(@AuthenticationPrincipal OAuth2User user) {
        if (user == null) {
            return ResponseEntity.status(401).build();
        }
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getAttribute("id"));
        userInfo.put("displayName", user.getAttribute("display_name"));
        userInfo.put("email", user.getAttribute("email"));
        userInfo.put("images", user.getAttribute("images"));
        return ResponseEntity.ok(userInfo);
    }

    @GetMapping("/login-url")
    public ResponseEntity<Map<String, String>> getLoginUrl() {
        Map<String, String> response = new HashMap<>();
        response.put("url", "/oauth2/authorization/spotify");
        return ResponseEntity.ok(response);
    }
}
