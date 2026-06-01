package com.spotify.automation.repository;

import com.spotify.automation.model.ScheduledSong;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.DayOfWeek;
import java.util.List;

@Repository
public interface ScheduledSongRepository extends JpaRepository<ScheduledSong, Long> {
    List<ScheduledSong> findBySpotifyUserId(String spotifyUserId);
    List<ScheduledSong> findBySpotifyUserIdAndDayOfWeek(String spotifyUserId, DayOfWeek dayOfWeek);
    void deleteByIdAndSpotifyUserId(Long id, String spotifyUserId);
    List<ScheduledSong> findByDayOfWeekAndScheduledTimeNotNull(DayOfWeek dayOfWeek);
}
