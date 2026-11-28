package com.demo.playlist_api.controllers;

import com.demo.playlist_api.player.PlayRequest;
import com.demo.playlist_api.player.PlayerStatus;
import com.demo.playlist_api.services.PlayerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/player")
@RequiredArgsConstructor
public class PlayerController {

    private final PlayerService playerService;

    @PostMapping("/play")
    public PlayerStatus play(@Valid @RequestBody PlayRequest req) {
        return playerService.play(req.playlistId(), req.startSongId());
    }

    @PostMapping("/pause")    public PlayerStatus pause()    { return playerService.pause(); }
    @PostMapping("/resume")   public PlayerStatus resume()   { return playerService.resume(); }
    @PostMapping("/next")     public PlayerStatus next()     { return playerService.next(); }
    @PostMapping("/previous") public PlayerStatus previous() { return playerService.previous(); }
    @PostMapping("/stop")     public PlayerStatus stop()     { return playerService.stop(); }

    @GetMapping("/status")    public PlayerStatus status()   { return playerService.status(); }
}