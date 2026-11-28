package com.demo.playlist_api.controllers;

import com.demo.playlist_api.models.records.SongResponse;
import com.demo.playlist_api.services.SongService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/songs")
@RequiredArgsConstructor
public class SongController {
    private final SongService songService;

    @GetMapping
    public List<SongResponse> list(@RequestParam(required = false) String genre) {
        return songService.findAll(genre);
    }

    @GetMapping("/{id}")
    public SongResponse get(@PathVariable Long id) {
        return songService.findById(id);
    }
}
