package com.spotify.automation.dto;

import lombok.Data;
import java.time.DayOfWeek;

@Data
public class ScheduledPlaylistRequest {
    private String playlistId;
    private String playlistName;
    private String playlistDescription;
    private String imageUrl;
    private int totalTracks;
    private DayOfWeek dayOfWeek;
    /** Optional HH:mm, e.g. "08:30". Null means no auto-play. */
    private String scheduledTime;
}
