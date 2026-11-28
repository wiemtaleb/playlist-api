package com.demo.playlist_api.models.records;

public record PlaylistSongResponse(
        int position,
        SongResponse song
) {
}
