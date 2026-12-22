package com.homework.media_management.entities;

import jakarta.persistence.*;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Entity
@Getter
public class Podcast {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 128, nullable = false)
    private String title;

    @OneToMany(mappedBy = "podcast", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("number ASC")
    private final List<PodcastEpisode> episodes = new ArrayList<>();

    protected Podcast() {
    }

    public Podcast(String title, Map<Integer, PodcastEpisode.Details> episodeDetails) {
        update(title, episodeDetails);
    }

    public void update(String title, Map<Integer, PodcastEpisode.Details> episodeDetails) {
        this.title = title;
        episodes.removeIf(episode -> !episodeDetails.containsKey(episode.getNumber()));
        var existing = episodes.stream().collect(Collectors.toMap(PodcastEpisode::getNumber, Function.identity()));
        episodeDetails.forEach((number, details) -> {
            PodcastEpisode episode = existing.get(number);
            if (episode == null) {
                episodes.add(new PodcastEpisode(this, number, details));
            } else {
                episode.update(details);
            }
        });
    }

}
