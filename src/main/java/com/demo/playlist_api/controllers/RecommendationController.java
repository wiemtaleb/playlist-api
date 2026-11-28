package com.demo.playlist_api.controllers;

import com.demo.playlist_api.recommendation.RecommendationResponse;
import com.demo.playlist_api.services.RecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/playlists/{playlistId}/recommendations")
@RequiredArgsConstructor
public class RecommendationController {

    private final RecommendationService recommendationService;

    @GetMapping
    public List<RecommendationResponse> recommend(@PathVariable Long playlistId,
                                                  @RequestParam(defaultValue = "10") int limit) {
        return recommendationService.forPlaylist(playlistId, limit);
    }
}