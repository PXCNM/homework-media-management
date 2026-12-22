package com.homework.media_management.services;

import com.homework.media_management.dto.PodcastDto;
import com.homework.media_management.entities.Podcast;
import com.homework.media_management.exceptions.ContentNotFoundException;
import com.homework.media_management.exceptions.InvalidContentException;
import com.homework.media_management.repositories.PodcastRepository;
import com.homework.media_management.entities.PodcastEpisode;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PodcastService {

    private final PodcastRepository repository;

    @Transactional(readOnly = true)
    public List<PodcastDto.Response> list() {
        return repository.findAllByOrderByIdAsc().stream().map(PodcastService::response).toList();
    }

    @Cacheable("podcasts")
    @Transactional(readOnly = true)
    public PodcastDto.Response get(long id) {
        return response(find(id));
    }

    @Transactional
    public PodcastDto.Response create(PodcastDto.Request request) {
        return response(repository.save(new Podcast(request.title(), episodeDetails(request))));
    }

    @CacheEvict(value = "podcasts", key = "#p0")
    @Transactional
    public PodcastDto.Response update(long id, PodcastDto.Request request) {
        Podcast podcast = findForWrite(id);
        podcast.update(request.title(), episodeDetails(request));
        return response(podcast);
    }

    @CacheEvict("podcasts")
    @Transactional
    public void delete(long id) {
        repository.delete(findForWrite(id));
    }

    private Podcast find(long id) {
        return repository.findById(id).orElseThrow(() -> new ContentNotFoundException("Podcast", id));
    }

    private Podcast findForWrite(long id) {
        return repository.findForUpdateById(id).orElseThrow(() -> new ContentNotFoundException("Podcast", id));
    }

    private static Map<Integer, PodcastEpisode.Details> episodeDetails(PodcastDto.Request request) {
        Map<Integer, PodcastEpisode.Details> details = new HashMap<>();
        for (var episode : request.episodes()) {
            var previous = details.putIfAbsent(episode.number(), new PodcastEpisode.Details(
                    episode.title(), episode.audioUrl(), episode.durationSeconds()));
            if (previous != null) {
                throw new InvalidContentException("Duplicate episode number " + episode.number());
            }
        }
        return details;
    }

    private static PodcastDto.Response response(Podcast podcast) {
        var episodes = podcast.getEpisodes().stream()
                .sorted(Comparator.comparingInt(PodcastEpisode::getNumber))
                .map(episode -> new PodcastDto.EpisodeResponse(episode.getNumber(), episode.getTitle(),
                        episode.getAudioUrl(), episode.getDurationSeconds()))
                .toList();
        return new PodcastDto.Response(podcast.getId(), podcast.getTitle(), episodes);
    }

}
