package com.spotify.automation.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.DayOfWeek;

@Entity
@Table(name = "scheduled_songs")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ScheduledSong {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String spotifyUserId;

    @Column(nullable = false)
    private String trackId;

    @Column(nullable = false)
    private String trackName;

    @Column(nullable = false)
    private String artistName;

    private String albumName;

    private String albumImageUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DayOfWeek dayOfWeek;

    /** Optional HH:mm time at which this song should auto-play. Null = manual only. */
    private String scheduledTime;

    private String addedAt;
}
