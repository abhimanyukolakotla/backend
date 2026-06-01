package com.spotify.automation.controller;

import com.spotify.automation.dto.ScheduledSongRequest;
import com.spotify.automation.model.ScheduledSong;
import com.spotify.automation.service.ScheduledSongService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import java.time.DayOfWeek;
import java.util.List;

@RestController
@RequestMapping("/api/songs")
@RequiredArgsConstructor
public class ScheduledSongController {

    private final ScheduledSongService service;

    @GetMapping
    public ResponseEntity<List<ScheduledSong>> getAllSongs(@AuthenticationPrincipal OAuth2User user) {
        return ResponseEntity.ok(service.getAllSongsForUser(getUserId(user)));
    }

    @GetMapping("/day/{day}")
    public ResponseEntity<List<ScheduledSong>> getSongsByDay(
            @AuthenticationPrincipal OAuth2User user,
            @PathVariable DayOfWeek day) {
        return ResponseEntity.ok(service.getSongsForDay(getUserId(user), day));
    }

    @PostMapping
    public ResponseEntity<ScheduledSong> addSong(
            @AuthenticationPrincipal OAuth2User user,
            @RequestBody ScheduledSongRequest request) {
        return ResponseEntity.ok(service.addSong(getUserId(user), request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSong(
            @AuthenticationPrincipal OAuth2User user,
            @PathVariable Long id) {
        service.deleteSong(id, getUserId(user));
        return ResponseEntity.noContent().build();
    }

    private String getUserId(OAuth2User user) {
        return user.getAttribute("id");
    }
}
