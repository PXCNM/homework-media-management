package com.homework.media_management.controllers;

import com.homework.media_management.services.PopularityService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/content")
@RequiredArgsConstructor
public class PopularityController {

    private final PopularityService popularity;

    @GetMapping("/popular")
    @Operation(summary = "Get the ten most viewed items in the current UTC hour")
    public PopularityService.Ranking top() {
        return popularity.top();
    }

}
