package com.spotify.automation.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.DayOfWeek;

@Entity
@Table(name = "scheduled_playlists")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ScheduledPlaylist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String spotifyUserId;

    @Column(nullable = false)
    private String playlistId;

    @Column(nullable = false)
    private String playlistName;

    private String playlistDescription;

    private String imageUrl;

    private int totalTracks;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DayOfWeek dayOfWeek;

    /** Optional HH:mm time at which this playlist should auto-play. Null = manual only. */
    private String scheduledTime;

    private String addedAt;
}
