package com.demo.playlist_api.export;

import com.demo.playlist_api.models.records.PlaylistResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;

@Component("JSON")
@RequiredArgsConstructor
public class JsonExporter implements PlaylistExporter {

    private final ObjectMapper objectMapper;

    public record Track(int position, String title, String artist,
                        String album, String genre, int durationSeconds) { }

    public record Document(String name, String description, String exportedAt,
                           int trackCount, int totalDurationSeconds, List<Track> tracks) { }

    @Override
    public String contentType() { return "application/json"; }

    @Override
    public String extension() { return "json"; }

    @Override
    public String export(PlaylistResponse playlist) {
        List<Track> tracks = playlist.songs().stream()
                .map(i -> new Track(i.position(), i.song().title(), i.song().artist(),
                        i.song().album(), i.song().genre(), i.song().durationSecond()))
                .toList();
        int total = tracks.stream().mapToInt(Track::durationSeconds).sum();

        Document doc = new Document(playlist.name(), playlist.description(),
                LocalDateTime.now().toString(), tracks.size(), total, tracks);
        return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(doc);
    }
}
