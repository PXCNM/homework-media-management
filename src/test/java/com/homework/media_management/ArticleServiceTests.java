package com.homework.media_management;

import com.homework.media_management.dto.ArticleDto;
import com.homework.media_management.repositories.ArticleRepository;
import com.homework.media_management.repositories.UserRepository;
import com.homework.media_management.services.ArticleService;
import com.homework.media_management.exceptions.ContentNotFoundException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class ArticleServiceTests {

    @Test
    void rejectsAnUnknownAuthorWithoutSavingTheArticle() {
        var articles = mock(ArticleRepository.class);
        var authors = mock(UserRepository.class);
        var service = new ArticleService(articles, authors);

        assertThatThrownBy(() -> service.create(new ArticleDto.Request(
                "News", "Article text", 42L, LocalDate.of(2026, 12, 19))))
                .isInstanceOf(ContentNotFoundException.class)
                .hasMessage("Author 42 was not found");
        verifyNoInteractions(articles);
    }

}
