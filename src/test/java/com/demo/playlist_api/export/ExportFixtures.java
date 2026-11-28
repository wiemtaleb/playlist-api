package com.demo.playlist_api.export;

import com.demo.playlist_api.models.records.PlaylistResponse;
import com.demo.playlist_api.models.records.PlaylistSongResponse;
import com.demo.playlist_api.models.records.SongResponse;

import java.time.LocalDateTime;
import java.util.List;

final class ExportFixtures {
    private ExportFixtures() { }

    static PlaylistResponse playlist() {
        return new PlaylistResponse(1L, "Road trip", "Pour la route",
                LocalDateTime.now(), LocalDateTime.now(),
                List.of(
                        new PlaylistSongResponse(1, new SongResponse(10L, "Hello, World", "Les \"Alpha\"", null, "Rock", 200)),
                        new PlaylistSongResponse(2, new SongResponse(11L, "Deux", "Beta", "Album B", "Pop", 185))));
    }
}