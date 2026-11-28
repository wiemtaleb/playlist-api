package com.demo.playlist_api.player;

public record PlayerTrack(
        Long songId,
        String title,
        String artist,
        int durationSecond
) {
}
