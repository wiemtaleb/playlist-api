package com.demo.playlist_api.models.records;

public record SongResponse(
        Long id,
        String title,
        String artist,
        String album,
        String genre,
        int durationSecond) {
}
