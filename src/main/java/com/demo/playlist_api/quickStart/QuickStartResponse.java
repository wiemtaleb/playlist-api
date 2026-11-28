package com.demo.playlist_api.quickStart;

import com.demo.playlist_api.models.records.PlaylistResponse;
import com.demo.playlist_api.player.PlayerStatus;

public record QuickStartResponse(
        PlaylistResponse playlist,
        PlayerStatus player
) {
}
