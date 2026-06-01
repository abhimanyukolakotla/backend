package com.spotify.automation.controller;

import com.spotify.automation.dto.ScheduledPlaylistRequest;
import com.spotify.automation.model.ScheduledPlaylist;
import com.spotify.automation.service.ScheduledPlaylistService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import java.time.DayOfWeek;
import java.util.List;

@RestController
@RequestMapping("/api/playlists")
@RequiredArgsConstructor
public class ScheduledPlaylistController {

    private final ScheduledPlaylistService service;

    @GetMapping
    public ResponseEntity<List<ScheduledPlaylist>> getAll(@AuthenticationPrincipal OAuth2User user) {
        return ResponseEntity.ok(service.getAllForUser(getUserId(user)));
    }

    @GetMapping("/day/{day}")
    public ResponseEntity<List<ScheduledPlaylist>> getByDay(
            @AuthenticationPrincipal OAuth2User user,
            @PathVariable DayOfWeek day) {
        return ResponseEntity.ok(service.getForDay(getUserId(user), day));
    }

    @PostMapping
    public ResponseEntity<ScheduledPlaylist> add(
            @AuthenticationPrincipal OAuth2User user,
            @RequestBody ScheduledPlaylistRequest request) {
        return ResponseEntity.ok(service.add(getUserId(user), request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal OAuth2User user,
            @PathVariable Long id) {
        service.delete(id, getUserId(user));
        return ResponseEntity.noContent().build();
    }

    private String getUserId(OAuth2User user) {
        return user.getAttribute("id");
    }
}
