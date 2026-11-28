package com.demo.playlist_api.controllers;

import com.demo.playlist_api.export.ExportedFile;
import com.demo.playlist_api.services.PlaylistExportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PlaylistExportController {
    private final PlaylistExportService playlistExportService;

    @GetMapping("/playlists/{playlistId}/export")
    public ResponseEntity<byte[]> export(@PathVariable Long playlistId,
                                         @RequestParam(defaultValue = "json") String format) {
        ExportedFile file = playlistExportService.export(playlistId, format);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename(file.filename(), StandardCharsets.UTF_8).build().toString())
                .contentType(MediaType.parseMediaType(file.contentType() + ";charset=UTF-8"))
                .body(file.content().getBytes(StandardCharsets.UTF_8));
    }

    @GetMapping("/export-formats")
    public List<String> formats() {
        return playlistExportService.formats();
    }
}
