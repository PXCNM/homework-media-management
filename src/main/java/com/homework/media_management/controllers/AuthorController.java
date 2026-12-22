package com.homework.media_management.controllers;

import com.homework.media_management.dto.ArticleDto;
import com.homework.media_management.services.ArticleService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/authors")
@RequiredArgsConstructor
public class AuthorController {

    private final ArticleService articles;

    @GetMapping
    public List<ArticleDto.Author> list() {
        return articles.listAuthors();
    }

}
