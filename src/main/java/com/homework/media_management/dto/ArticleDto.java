package com.homework.media_management.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public final class ArticleDto {

    private ArticleDto() {
    }

    public record Request(
            @NotBlank @Size(max = 128) String title,
            @NotBlank String contents,
            @NotNull @Positive Long authorId,
            @NotNull LocalDate publishDate) {
    }

    public record Response(long id, String title, String contents, Author author, LocalDate publishDate) {
    }

    public record Author(long id, String name) {
    }

}
