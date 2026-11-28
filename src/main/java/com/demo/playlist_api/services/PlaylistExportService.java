package com.demo.playlist_api.services;

import com.demo.playlist_api.exceptions.BadRequestException;
import com.demo.playlist_api.export.ExportedFile;
import com.demo.playlist_api.export.PlaylistExporter;
import com.demo.playlist_api.models.records.PlaylistResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PlaylistExportService {
    private final PlaylistService playlistService;
    private final Map<String, PlaylistExporter> exporters;

    public ExportedFile export(Long playlistId, String format) {
        PlaylistExporter exporter = exporters.get(format.toUpperCase(Locale.ROOT));
        if (exporter == null) {
            throw new BadRequestException(
                    "Format inconnu : " + format + ". Valeurs possibles : " + formats());
        }
        PlaylistResponse playlist = playlistService.findById(playlistId);
        String filename = slug(playlist.name()) + "." + exporter.extension();
        return new ExportedFile(filename, exporter.contentType(), exporter.export(playlist));
    }

    public List<String> formats() {
        return exporters.keySet().stream().map(k -> k.toLowerCase(Locale.ROOT)).sorted().toList();
    }

    private String slug(String name) {
        String s = name.trim().replaceAll("[^\\p{L}\\p{N}]+", "_").replaceAll("^_|_$", "");
        return s.isEmpty() ? "playlist" : s;
    }
}
