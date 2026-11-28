package com.demo.playlist_api.models.records;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PlaylistRequest(
        @NotBlank
        @Size(max = 150) String name,
        @Size(max = 500) String description
) {
}
