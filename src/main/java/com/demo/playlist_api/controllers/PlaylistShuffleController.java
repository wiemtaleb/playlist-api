package com.demo.playlist_api.controllers;

import com.demo.playlist_api.models.records.PlaylistResponse;
import com.demo.playlist_api.services.PlaylistSongService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PlaylistShuffleController {
    private final PlaylistSongService playlistSongService;

    @PostMapping("/playlists/{playlistId}/shuffle")
    public PlaylistResponse shuffle(@PathVariable Long playlistId,
                                    @RequestParam(defaultValue = "RANDOM") String strategy) {
        return playlistSongService.shuffle(playlistId, strategy);
    }

    @GetMapping("/shuffle-strategies")
    public List<String> strategies() {
        return playlistSongService.strategyNames();
    }
}
