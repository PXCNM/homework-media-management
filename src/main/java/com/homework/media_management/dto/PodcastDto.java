package com.homework.media_management.dto;

import com.homework.media_management.controllers.HttpUrl;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public final class PodcastDto {

    private PodcastDto() {
    }

    public record Request(
            @NotBlank @Size(max = 128) String title,
            @NotNull List<@NotNull @Valid EpisodeRequest> episodes) {
    }

    public record EpisodeRequest(
            @NotNull @Positive Integer number,
            @NotBlank @Size(max = 128) String title,
            @NotBlank @HttpUrl String audioUrl,
            @NotNull @Positive Integer durationSeconds) {
    }

    public record Response(long id, String title, List<EpisodeResponse> episodes) {
    }

    public record EpisodeResponse(int number, String title, String audioUrl, int durationSeconds) {
    }

}
