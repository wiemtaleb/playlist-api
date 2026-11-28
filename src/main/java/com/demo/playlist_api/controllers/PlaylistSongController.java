package com.demo.playlist_api.controllers;

import com.demo.playlist_api.models.records.AddSongRequest;
import com.demo.playlist_api.models.records.PlaylistResponse;
import com.demo.playlist_api.models.records.ReorderRequest;
import com.demo.playlist_api.services.PlaylistSongService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/playlists/{playlistId}/songs")
@RequiredArgsConstructor
public class PlaylistSongController {
    private final PlaylistSongService playlistSongService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PlaylistResponse add(@PathVariable Long playlistId,
                                @Valid @RequestBody AddSongRequest req) {
        return playlistSongService.addSong(playlistId, req.songId());
    }

    @DeleteMapping("/{songId}")
    public PlaylistResponse remove(@PathVariable Long playlistId,
                                   @PathVariable Long songId) {
        return playlistSongService.removeSong(playlistId, songId);
    }

    @PutMapping("/reorder")
    public PlaylistResponse reorder(@PathVariable Long playlistId,
                                    @Valid @RequestBody ReorderRequest req) {
        return playlistSongService.reorder(playlistId, req.songIds());
    }
}
