package com.demo.playlist_api.models.records;

import jakarta.validation.constraints.NotNull;

public record AddSongRequest(
        @NotNull
        Long songId
) {
}
