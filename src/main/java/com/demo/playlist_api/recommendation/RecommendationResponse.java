package com.demo.playlist_api.recommendation;

import com.demo.playlist_api.models.records.SongResponse;

import java.util.List;

public record RecommendationResponse(
        SongResponse song,
        double score,
        List<String> reasons
) {
}
