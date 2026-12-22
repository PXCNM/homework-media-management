package com.homework.media_management;

import com.homework.media_management.dto.PodcastDto.EpisodeRequest;
import com.homework.media_management.dto.PodcastDto.Request;
import com.homework.media_management.entities.Podcast;
import com.homework.media_management.entities.PodcastEpisode;
import com.homework.media_management.repositories.PodcastRepository;
import com.homework.media_management.exceptions.ContentNotFoundException;
import com.homework.media_management.exceptions.InvalidContentException;
import com.homework.media_management.services.PodcastService;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class PodcastServiceTests {

    private final PodcastRepository repository = mock(PodcastRepository.class);
    private final PodcastService service = new PodcastService(repository);

    @Test
    void updatesRetainedEpisodesAndAddsAndRemovesEpisodesByNumber() {
        var original = new Podcast("Original", Map.of(
                1, new PodcastEpisode.Details("To remove", "https://example.com/1.mp3", 60),
                2, new PodcastEpisode.Details("To keep", "https://example.com/2.mp3", 120)));
        ReflectionTestUtils.setField(original, "id", 1L);
        var retained = original.getEpisodes().stream()
                .filter(episode -> episode.getNumber() == 2).findFirst().orElseThrow();
        when(repository.findForUpdateById(1L)).thenReturn(Optional.of(original));

        var response = service.update(1L, new Request("Updated", List.of(
                new EpisodeRequest(3, "New", "https://example.com/3.mp3", 180),
                new EpisodeRequest(2, "Edited", "https://example.com/2.mp3", 130))));

        assertThat(response.title()).isEqualTo("Updated");
        assertThat(response.episodes()).extracting(episode -> episode.number()).containsExactly(2, 3);
        assertThat(original.getEpisodes()).contains(retained);
        assertThat(retained.getTitle()).isEqualTo("Edited");
        assertThat(retained.getDurationSeconds()).isEqualTo(130);
    }

    @Test
    void rejectsDuplicateEpisodeNumbersBeforeSaving() {
        var first = new EpisodeRequest(1, "First", "https://example.com/1.mp3", 60);
        var duplicate = new EpisodeRequest(1, "Duplicate", "https://example.com/2.mp3", 90);

        assertThatThrownBy(() -> service.create(new Request("Show", List.of(first, duplicate))))
                .isInstanceOf(InvalidContentException.class)
                .hasMessage("Duplicate episode number 1");
        verifyNoInteractions(repository);
    }

    @Test
    void returnsNotFoundForMissingPodcast() {
        assertThatThrownBy(() -> service.get(42L))
                .isInstanceOf(ContentNotFoundException.class)
                .hasMessage("Podcast 42 was not found");
    }

}
