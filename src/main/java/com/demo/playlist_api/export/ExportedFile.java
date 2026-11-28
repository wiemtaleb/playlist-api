package com.demo.playlist_api.export;

public record ExportedFile(
        String filename,
        String contentType,
        String content) {
}
