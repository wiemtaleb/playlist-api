package com.demo.playlist_api.player;

import java.util.List;

public record PlayerStatus(
        PlaybackStatus status,
        Long playlistId,
        int index,
        int queueSize,
        PlayerTrack current,
        List<PlayerTrack> queue) {
}
