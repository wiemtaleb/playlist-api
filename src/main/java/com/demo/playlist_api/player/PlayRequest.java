package com.demo.playlist_api.player;

import jakarta.validation.constraints.NotNull;

public record PlayRequest(
        @NotNull
        Long playlistId,
        Long startSongId
) {
}
