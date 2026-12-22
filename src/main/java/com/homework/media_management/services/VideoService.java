package com.homework.media_management.services;

import com.homework.media_management.dto.VideoDto;
import com.homework.media_management.entities.Video;
import com.homework.media_management.exceptions.ContentNotFoundException;
import com.homework.media_management.repositories.VideoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VideoService {

    private final VideoRepository repository;

    @Transactional(readOnly = true)
    public List<VideoDto.Response> list() {
        return repository.findAllByOrderByIdAsc().stream().map(VideoService::response).toList();
    }

    @Cacheable("videos")
    @Transactional(readOnly = true)
    public VideoDto.Response get(long id) {
        return response(find(id));
    }

    @Transactional
    public VideoDto.Response create(VideoDto.Request request) {
        return response(repository.save(new Video(request.title(), request.url(), request.durationSeconds())));
    }

    @CacheEvict(value = "videos", key = "#p0")
    @Transactional
    public VideoDto.Response update(long id, VideoDto.Request request) {
        Video video = find(id);
        video.update(request.title(), request.url(), request.durationSeconds());
        return response(video);
    }

    @CacheEvict("videos")
    @Transactional
    public void delete(long id) {
        repository.delete(find(id));
    }

    private Video find(long id) {
        return repository.findById(id).orElseThrow(() -> new ContentNotFoundException("Video", id));
    }

    private static VideoDto.Response response(Video video) {
        return new VideoDto.Response(video.getId(), video.getTitle(), video.getUrl(), video.getDurationSeconds());
    }

}
