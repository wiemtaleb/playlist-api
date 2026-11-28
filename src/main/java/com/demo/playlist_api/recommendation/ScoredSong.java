package com.demo.playlist_api.recommendation;

import com.demo.playlist_api.repository.entities.SongEntity;

import java.util.List;

public record ScoredSong(
        SongEntity song,
        double score,
        List<String> reasons
) {
}
