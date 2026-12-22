package com.homework.media_management.controllers;

import com.homework.media_management.dto.ArticleDto;
import com.homework.media_management.services.ArticleService;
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
@RequestMapping("/api/articles")
@Tag(name = "Articles")
@RequiredArgsConstructor
public class ArticleController {

    private final ArticleService service;
    private final PopularityService popularity;

    @GetMapping
    public List<ArticleDto.Response> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public ArticleDto.Response get(@PathVariable @Positive long id) {
        var response = service.get(id);
        popularity.recordView(ContentType.ARTICLE, id);
        return response;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<ArticleDto.Response> create(@Valid @RequestBody ArticleDto.Request request) {
        var response = service.create(request);
        var location = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .path("/{id}").buildAndExpand(response.id()).toUri();
        return ResponseEntity.created(location).body(response);
    }

    @PutMapping("/{id}")
    public ArticleDto.Response update(@PathVariable @Positive long id,  @Valid @RequestBody ArticleDto.Request request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable @Positive long id) {
        service.delete(id);
        popularity.remove(ContentType.ARTICLE, id);
    }

}
