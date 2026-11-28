package com.demo.playlist_api.controllers;

import com.demo.playlist_api.quickStart.QuickStartRequest;
import com.demo.playlist_api.quickStart.QuickStartResponse;
import com.demo.playlist_api.services.QuickStartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/playlists/quick-start")
@RequiredArgsConstructor
public class QuickStartController {

    private final QuickStartService quickStartService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public QuickStartResponse quickStart(@Valid @RequestBody QuickStartRequest req) {
        return quickStartService.quickStart(req);
    }
}