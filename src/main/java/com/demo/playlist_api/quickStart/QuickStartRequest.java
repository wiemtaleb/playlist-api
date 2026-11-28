package com.demo.playlist_api.quickStart;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record QuickStartRequest(
        @NotBlank @Size(max = 150) String name,
        @Size(max = 500) String description,
        @NotBlank String seedGenre,
        @Min(1)
        @Max(30) Integer size,
        String shuffleStrategy) {

    public int sizeOrDefault() {
        return size == null ? 8 : size;
    }
}