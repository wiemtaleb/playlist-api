package com.demo.playlist_api.controllers;

import com.demo.playlist_api.models.records.PlaylistRequest;
import com.demo.playlist_api.models.records.PlaylistResponse;
import com.demo.playlist_api.models.records.PlaylistSummary;
import com.demo.playlist_api.services.PlaylistService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/playlists")
@RequiredArgsConstructor
public class PlaylistController {
    private final PlaylistService playlistService;

    @GetMapping
    public List<PlaylistSummary> list() { return playlistService.findAll(); }

    @GetMapping("/{id}")
    public PlaylistResponse get(@PathVariable Long id) { return playlistService.findById(id); }

    @PostMapping
    public ResponseEntity<PlaylistResponse> create(@Valid @RequestBody PlaylistRequest req) {
        PlaylistResponse created = playlistService.create(req);
        return ResponseEntity.created(URI.create("/api/playlists/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public PlaylistResponse update(@PathVariable Long id, @Valid @RequestBody PlaylistRequest req) {
        return playlistService.update(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { playlistService.delete(id); }
}
