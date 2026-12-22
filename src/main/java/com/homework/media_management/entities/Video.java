package com.homework.media_management.entities;

import jakarta.persistence.*;
import lombok.Getter;

@Entity
@Getter
public class Video {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 128, nullable = false)
    private String title;

    @Column(nullable = false, columnDefinition = "text")
    private String url;

    @Column(name = "duration", nullable = false)
    private int durationSeconds;

    protected Video() {
    }

    public Video(String title, String url, int durationSeconds) {
        update(title, url, durationSeconds);
    }

    public void update(String title, String url, int durationSeconds) {
        this.title = title;
        this.url = url;
        this.durationSeconds = durationSeconds;
    }

}
