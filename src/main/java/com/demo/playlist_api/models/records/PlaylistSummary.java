package com.demo.playlist_api.models.records;

public record PlaylistSummary(
        Long id,
        String name,
        String description,
        Long songCount
) {
}
