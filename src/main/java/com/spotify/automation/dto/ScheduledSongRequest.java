package com.spotify.automation.dto;

import lombok.Data;
import java.time.DayOfWeek;

@Data
public class ScheduledSongRequest {
    private String trackId;
    private String trackName;
    private String artistName;
    private String albumName;
    private String albumImageUrl;
    private DayOfWeek dayOfWeek;
    /** Optional HH:mm, e.g. "08:30". Null means no auto-play. */
    private String scheduledTime;
}
