package com.homework.media_management.entities;

import jakarta.persistence.*;
import lombok.Getter;

@Entity
@Getter
public class PodcastEpisode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "podcast_id", nullable = false)
    private Podcast podcast;

    @Column(name = "episode_number", nullable = false)
    private int number;

    @Column(length = 128, nullable = false)
    private String title;

    @Column(nullable = false, columnDefinition = "text")
    private String audioUrl;

    @Column(name = "duration", nullable = false)
    private int durationSeconds;

    protected PodcastEpisode() {
    }

    PodcastEpisode(Podcast podcast, int number, Details details) {
        this.podcast = podcast;
        this.number = number;
        update(details);
    }

    void update(Details details) {
        title = details.title();
        audioUrl = details.audioUrl();
        durationSeconds = details.durationSeconds();
    }

    public record Details(String title, String audioUrl, int durationSeconds) {
    }

}
