package com.homework.media_management.dto;

import com.homework.media_management.controllers.HttpUrl;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public final class VideoDto {

    private VideoDto() {
    }

    public record Request(
            @NotBlank @Size(max = 128) String title,
            @NotBlank @HttpUrl String url,
            @NotNull @Positive Integer durationSeconds) {
    }

    public record Response(long id, String title, String url, int durationSeconds) {
    }

}
