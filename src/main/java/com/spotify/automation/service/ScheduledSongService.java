package com.spotify.automation.service;

import com.spotify.automation.dto.ScheduledSongRequest;
import com.spotify.automation.model.ScheduledSong;
import com.spotify.automation.repository.ScheduledSongRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ScheduledSongService {

    private final ScheduledSongRepository repository;

    public List<ScheduledSong> getAllSongsForUser(String userId) {
        return repository.findBySpotifyUserId(userId);
    }

    public List<ScheduledSong> getSongsForDay(String userId, DayOfWeek day) {
        return repository.findBySpotifyUserIdAndDayOfWeek(userId, day);
    }

    public ScheduledSong addSong(String userId, ScheduledSongRequest request) {
        ScheduledSong song = new ScheduledSong();
        song.setSpotifyUserId(userId);
        song.setTrackId(request.getTrackId());
        song.setTrackName(request.getTrackName());
        song.setArtistName(request.getArtistName());
        song.setAlbumName(request.getAlbumName());
        song.setAlbumImageUrl(request.getAlbumImageUrl());
        song.setDayOfWeek(request.getDayOfWeek());
        song.setScheduledTime(request.getScheduledTime());
        song.setAddedAt(LocalDateTime.now().toString());
        return repository.save(song);
    }

    @Transactional
    public void deleteSong(Long id, String userId) {
        repository.deleteByIdAndSpotifyUserId(id, userId);
    }
}
