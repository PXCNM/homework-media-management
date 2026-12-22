package com.homework.media_management.services;

import com.homework.media_management.dto.ArticleDto;
import com.homework.media_management.entities.Article;
import com.homework.media_management.exceptions.ContentNotFoundException;
import com.homework.media_management.repositories.ArticleRepository;
import com.homework.media_management.entities.User;
import com.homework.media_management.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ArticleService {

    private final ArticleRepository repository;
    private final UserRepository users;

    @Transactional(readOnly = true)
    public List<ArticleDto.Response> list() {
        return repository.findAllByOrderByIdAsc().stream().map(ArticleService::response).toList();
    }

    @Cacheable("articles")
    @Transactional(readOnly = true)
    public ArticleDto.Response get(long id) {
        return response(find(id));
    }

    @Transactional
    public ArticleDto.Response create(ArticleDto.Request request) {
        return response(repository.save(new Article(request.title(), request.contents(), author(request.authorId()), request.publishDate())));
    }

    @CacheEvict(value = "articles", key = "#p0")
    @Transactional
    public ArticleDto.Response update(long id, ArticleDto.Request request) {
        Article article = find(id);
        article.update(request.title(), request.contents(), author(request.authorId()), request.publishDate());
        return response(article);
    }

    @CacheEvict("articles")
    @Transactional
    public void delete(long id) {
        repository.delete(find(id));
    }

    private Article find(long id) {
        return repository.findById(id).orElseThrow(() -> new ContentNotFoundException("Article", id));
    }

    @Transactional(readOnly = true)
    public List<ArticleDto.Author> listAuthors() {
        return users.findAllByOrderByIdAsc().stream().map(ArticleService::authorResponse).toList();
    }

    private User author(long id) {
        return users.findById(id).orElseThrow(() -> new ContentNotFoundException("Author", id));
    }

    private static ArticleDto.Author authorResponse(User author) {
        return new ArticleDto.Author(author.getId(), author.getName());
    }

    private static ArticleDto.Response response(Article article) {
        return new ArticleDto.Response(article.getId(), article.getTitle(), article.getContents(),
                authorResponse(article.getAuthor()), article.getPublishDate());
    }

}
