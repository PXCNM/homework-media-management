package com.homework.media_management.controllers;

import com.homework.media_management.dto.PodcastDto;
import com.homework.media_management.services.PodcastService;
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
@RequestMapping("/api/podcasts")
@Tag(name = "Podcasts")
@RequiredArgsConstructor
public class PodcastController {

    private final PodcastService service;
    private final PopularityService popularity;

    @GetMapping
    public List<PodcastDto.Response> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public PodcastDto.Response get(@PathVariable @Positive long id) {
        var response = service.get(id);
        popularity.recordView(ContentType.PODCAST, id);
        return response;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<PodcastDto.Response> create(@Valid @RequestBody PodcastDto.Request request) {
        var response = service.create(request);
        var location = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .path("/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    @PutMapping("/{id}")
    public PodcastDto.Response update(@PathVariable @Positive long id,  @Valid @RequestBody PodcastDto.Request request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable @Positive long id) {
        service.delete(id);
        popularity.remove(ContentType.PODCAST, id);
    }

}
