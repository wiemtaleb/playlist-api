package com.demo.playlist_api.export;

import com.demo.playlist_api.models.records.PlaylistResponse;
import com.demo.playlist_api.models.records.PlaylistSongResponse;
import com.demo.playlist_api.models.records.SongResponse;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class M3uExporterTest {

    private final M3uExporter exporter = new M3uExporter();

    @Test
    void startsWithHeaderAndKeepsOrderAndDurations() {
        String out = exporter.export(ExportFixtures.playlist());
        List<String> lines = out.lines().toList();

        assertThat(lines.get(0)).isEqualTo("#EXTM3U");
        assertThat(lines).contains("#EXTINF:200,Les \"Alpha\" - Hello, World");
        assertThat(lines).contains("#EXTINF:185,Beta - Deux");
        assertThat(out.indexOf("Hello, World")).isLessThan(out.indexOf("Deux"));
    }

    @Test
    void newlinesInTitlesCannotInjectFakeEntries() {
        PlaylistResponse p = new PlaylistResponse(1L, "P", null, LocalDateTime.now(), LocalDateTime.now(),
                List.of(new PlaylistSongResponse(1,
                        new SongResponse(1L, "Titre\n#EXTINF:1,Faux", "Artiste", null, "Rock", 100))));

        long extinfLines = exporter.export(p).lines().filter(l -> l.startsWith("#EXTINF")).count();

        assertThat(extinfLines).isEqualTo(1);
    }
}