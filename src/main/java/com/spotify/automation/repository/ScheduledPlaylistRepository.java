package com.spotify.automation.repository;

import com.spotify.automation.model.ScheduledPlaylist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.DayOfWeek;
import java.util.List;

@Repository
public interface ScheduledPlaylistRepository extends JpaRepository<ScheduledPlaylist, Long> {
    List<ScheduledPlaylist> findBySpotifyUserId(String spotifyUserId);
    List<ScheduledPlaylist> findBySpotifyUserIdAndDayOfWeek(String spotifyUserId, DayOfWeek dayOfWeek);
    void deleteByIdAndSpotifyUserId(Long id, String spotifyUserId);
    List<ScheduledPlaylist> findByDayOfWeekAndScheduledTimeNotNull(DayOfWeek dayOfWeek);
}
