package com.spotify.automation.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@RestController
@RequestMapping("/api/spotify")
@RequiredArgsConstructor
public class SpotifyController {

    private final RestTemplate restTemplate;
    private final OAuth2AuthorizedClientService authorizedClientService;

    private String getAccessToken(OAuth2User user) {
        OAuth2AuthorizedClient client = authorizedClientService.loadAuthorizedClient(
                "spotify", user.getAttribute("id"));
        if (client == null || client.getAccessToken() == null) {
            throw new IllegalStateException("No authorized client found for user");
        }
        return client.getAccessToken().getTokenValue();
    }

    private HttpEntity<Void> bearerEntity(String accessToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        return new HttpEntity<>(headers);
    }

    @GetMapping("/search")
    public ResponseEntity<Map> searchTracks(
            @AuthenticationPrincipal OAuth2User user,
            @RequestParam String query) {

        String url = "https://api.spotify.com/v1/search?q=" + query + "&type=track&limit=10";
        ResponseEntity<Map> response = restTemplate.exchange(
                url, HttpMethod.GET, bearerEntity(getAccessToken(user)), Map.class);
        return ResponseEntity.ok(response.getBody());
    }

    @GetMapping("/playlists")
    public ResponseEntity<Map> getUserPlaylists(
            @AuthenticationPrincipal OAuth2User user) {

        String url = "https://api.spotify.com/v1/me/playlists?limit=50";
        ResponseEntity<Map> response = restTemplate.exchange(
                url, HttpMethod.GET, bearerEntity(getAccessToken(user)), Map.class);
        return ResponseEntity.ok(response.getBody());
    }

    @GetMapping("/playlists/{playlistId}/tracks")
    public ResponseEntity<Map> getPlaylistTracks(
            @AuthenticationPrincipal OAuth2User user,
            @PathVariable String playlistId) {

        String url = "https://api.spotify.com/v1/playlists/" + playlistId
                + "/tracks?limit=50&fields=items(track(id,name,artists,album))";
        ResponseEntity<Map> response = restTemplate.exchange(
                url, HttpMethod.GET, bearerEntity(getAccessToken(user)), Map.class);
        return ResponseEntity.ok(response.getBody());
    }

    @GetMapping("/devices")
    public ResponseEntity<Map> getDevices(
            @AuthenticationPrincipal OAuth2User user) {
        String url = "https://api.spotify.com/v1/me/player/devices";
        ResponseEntity<Map> response = restTemplate.exchange(
                url, HttpMethod.GET, bearerEntity(getAccessToken(user)), Map.class);
        return ResponseEntity.ok(response.getBody());
    }

    @PostMapping("/play/{trackId}")
    public ResponseEntity<Map<String, String>> playTrack(
            @AuthenticationPrincipal OAuth2User user,
            @PathVariable String trackId,
            @RequestParam(required = false) String deviceId) {

        String accessToken = getAccessToken(user);
        String url = "https://api.spotify.com/v1/me/player/play"
                + (deviceId != null ? "?device_id=" + deviceId : "");

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        String body = "{\"uris\": [\"spotify:track:" + trackId + "\"]}";
        HttpEntity<String> entity = new HttpEntity<>(body, headers);

        try {
            restTemplate.exchange(url, HttpMethod.PUT, entity, Void.class);
            return ResponseEntity.ok(Map.of("status", "playing"));
        } catch (org.springframework.web.client.HttpClientErrorException e) {
            String msg = e.getResponseBodyAsString();
            if (e.getStatusCode().value() == 404) {
                return ResponseEntity.status(404)
                        .body(Map.of("error", "No active Spotify device found. Open Spotify on any device first.", "detail", msg));
            } else if (e.getStatusCode().value() == 403) {
                return ResponseEntity.status(403)
                        .body(Map.of("error", "Spotify Premium is required for playback control.", "detail", msg));
            }
            return ResponseEntity.status(e.getStatusCode())
                    .body(Map.of("error", "Playback failed: " + e.getStatusCode(), "detail", msg));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(Map.of("error", "Unexpected error: " + e.getMessage()));
        }
    }

    @PostMapping("/play-playlist/{playlistId}")
    public ResponseEntity<Map<String, String>> playPlaylist(
            @AuthenticationPrincipal OAuth2User user,
            @PathVariable String playlistId,
            @RequestParam(required = false) String deviceId) {

        String accessToken = getAccessToken(user);
        String url = "https://api.spotify.com/v1/me/player/play"
                + (deviceId != null ? "?device_id=" + deviceId : "");

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        String body = "{\"context_uri\": \"spotify:playlist:" + playlistId + "\"}";
        HttpEntity<String> entity = new HttpEntity<>(body, headers);

        try {
            restTemplate.exchange(url, HttpMethod.PUT, entity, Void.class);
            return ResponseEntity.ok(Map.of("status", "playing"));
        } catch (org.springframework.web.client.HttpClientErrorException e) {
            String msg = e.getResponseBodyAsString();
            if (e.getStatusCode().value() == 404) {
                return ResponseEntity.status(404)
                        .body(Map.of("error", "No active Spotify device found. Open Spotify on any device first.", "detail", msg));
            } else if (e.getStatusCode().value() == 403) {
                return ResponseEntity.status(403)
                        .body(Map.of("error", "Spotify Premium is required for playback control.", "detail", msg));
            }
            return ResponseEntity.status(e.getStatusCode())
                    .body(Map.of("error", "Playback failed: " + e.getStatusCode(), "detail", msg));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(Map.of("error", "Unexpected error: " + e.getMessage()));
        }
    }
}
