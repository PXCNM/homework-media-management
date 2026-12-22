package com.homework.media_management.controllers;

import com.homework.media_management.dto.VideoDto;
import com.homework.media_management.services.VideoService;
import com.homework.media_management.services.PopularityService;
import com.homework.media_management.services.PopularityService.ContentType;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/api/videos")
@Tag(name = "Videos")
@RequiredArgsConstructor
public class VideoController {

    private final VideoService service;
    private final PopularityService popularity;

    @GetMapping
    public List<VideoDto.Response> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public VideoDto.Response get(@PathVariable @Positive long id) {
        var response = service.get(id);
        popularity.recordView(ContentType.VIDEO, id);
        return response;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<VideoDto.Response> create(@Valid @RequestBody VideoDto.Request request) {
        var response = service.create(request);
        var location = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .path("/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    @PutMapping("/{id}")
    public VideoDto.Response update(@PathVariable @Positive long id,  @Valid @RequestBody VideoDto.Request request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable @Positive long id) {
        service.delete(id);
        popularity.remove(ContentType.VIDEO, id);
    }

}
