package com.spotify.automation.service;

import com.spotify.automation.model.ScheduledPlaylist;
import com.spotify.automation.model.ScheduledSong;
import com.spotify.automation.repository.ScheduledPlaylistRepository;
import com.spotify.automation.repository.ScheduledSongRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

/**
 * Fires every minute. For each scheduled song/playlist whose scheduledTime
 * matches the current HH:mm and whose dayOfWeek matches today, triggers
 * Spotify playback for that user.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PlaybackSchedulerService {

    private final ScheduledSongRepository songRepository;
    private final ScheduledPlaylistRepository playlistRepository;
    private final OAuth2AuthorizedClientService authorizedClientService;
    private final RestTemplate restTemplate;

    @Scheduled(cron = "0 * * * * *", zone = "Asia/Kolkata") // every minute at :00 seconds IST
    public void triggerScheduledPlayback() {
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Kolkata")); // explicitly IST
        DayOfWeek today = now.getDayOfWeek();
        String currentTime = String.format("%02d:%02d", now.getHour(), now.getMinute());

        log.info("[Scheduler] Checking scheduled items for {} at {}", today, currentTime);

        // --- Songs ---
        List<ScheduledSong> songs = songRepository.findByDayOfWeekAndScheduledTimeNotNull(today);
        for (ScheduledSong song : songs) {
            if (!currentTime.equals(song.getScheduledTime())) continue;
            String accessToken = getAccessToken(song.getSpotifyUserId());
            if (accessToken == null) {
                log.warn("[Scheduler] No token for user {}, skipping song {}", song.getSpotifyUserId(), song.getTrackName());
                continue;
            }
            String body = "{\"uris\": [\"spotify:track:" + song.getTrackId() + "\"]}";
            play(accessToken, body, "song '" + song.getTrackName() + "'");
        }

        // --- Playlists ---
        List<ScheduledPlaylist> playlists = playlistRepository.findByDayOfWeekAndScheduledTimeNotNull(today);
        for (ScheduledPlaylist playlist : playlists) {
            if (!currentTime.equals(playlist.getScheduledTime())) continue;
            String accessToken = getAccessToken(playlist.getSpotifyUserId());
            if (accessToken == null) {
                log.warn("[Scheduler] No token for user {}, skipping playlist {}", playlist.getSpotifyUserId(), playlist.getPlaylistName());
                continue;
            }
            String body = "{\"context_uri\": \"spotify:playlist:" + playlist.getPlaylistId() + "\"}";
            play(accessToken, body, "playlist '" + playlist.getPlaylistName() + "'");
        }
    }

    private void play(String accessToken, String body, String label) {
        String url = "https://api.spotify.com/v1/me/player/play";
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> entity = new HttpEntity<>(body, headers);
        try {
            restTemplate.exchange(url, HttpMethod.PUT, entity, Void.class);
            log.info("[Scheduler] ✅ Started playback for {}", label);
        } catch (HttpClientErrorException e) {
            log.warn("[Scheduler] ❌ Playback failed for {} — {} {}", label, e.getStatusCode(), e.getResponseBodyAsString());
        } catch (Exception e) {
            log.warn("[Scheduler] ❌ Unexpected error for {}: {}", label, e.getMessage());
        }
    }

    private String getAccessToken(String userId) {
        try {
            OAuth2AuthorizedClient client = authorizedClientService.loadAuthorizedClient("spotify", userId);
            if (client != null && client.getAccessToken() != null) {
                return client.getAccessToken().getTokenValue();
            }
        } catch (Exception e) {
            log.warn("[Scheduler] Could not load token for user {}: {}", userId, e.getMessage());
        }
        return null;
    }
}
