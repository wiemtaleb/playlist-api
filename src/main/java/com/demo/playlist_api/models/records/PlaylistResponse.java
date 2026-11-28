package com.demo.playlist_api.models.records;

import java.time.LocalDateTime;
import java.util.List;

public record PlaylistResponse(
        Long id,
        String name,
        String description,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        List<PlaylistSongResponse> songs
) {
}
