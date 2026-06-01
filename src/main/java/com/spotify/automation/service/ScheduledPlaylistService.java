package com.spotify.automation.service;

import com.spotify.automation.dto.ScheduledPlaylistRequest;
import com.spotify.automation.model.ScheduledPlaylist;
import com.spotify.automation.repository.ScheduledPlaylistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ScheduledPlaylistService {

    private final ScheduledPlaylistRepository repository;

    public List<ScheduledPlaylist> getAllForUser(String userId) {
        return repository.findBySpotifyUserId(userId);
    }

    public List<ScheduledPlaylist> getForDay(String userId, DayOfWeek day) {
        return repository.findBySpotifyUserIdAndDayOfWeek(userId, day);
    }

    public ScheduledPlaylist add(String userId, ScheduledPlaylistRequest request) {
        ScheduledPlaylist playlist = new ScheduledPlaylist();
        playlist.setSpotifyUserId(userId);
        playlist.setPlaylistId(request.getPlaylistId());
        playlist.setPlaylistName(request.getPlaylistName());
        playlist.setPlaylistDescription(request.getPlaylistDescription());
        playlist.setImageUrl(request.getImageUrl());
        playlist.setTotalTracks(request.getTotalTracks());
        playlist.setDayOfWeek(request.getDayOfWeek());
        playlist.setScheduledTime(request.getScheduledTime());
        playlist.setAddedAt(LocalDateTime.now().toString());
        return repository.save(playlist);
    }

    @Transactional
    public void delete(Long id, String userId) {
        repository.deleteByIdAndSpotifyUserId(id, userId);
    }
}
