package com.demo.playlist_api.export;

import com.demo.playlist_api.models.records.PlaylistResponse;
import com.demo.playlist_api.models.records.PlaylistSongResponse;
import com.demo.playlist_api.models.records.SongResponse;
import org.springframework.stereotype.Component;

@Component("CSV")
public class CsvExporter implements PlaylistExporter{
    @Override
    public String contentType() { return "text/csv"; }

    @Override
    public String extension() { return "csv"; }

    @Override
    public String export(PlaylistResponse playlist) {
        StringBuilder sb = new StringBuilder("position,title,artist,album,genre,duration_seconds\r\n");
        for (PlaylistSongResponse item : playlist.songs()) {
            SongResponse s = item.song();
            sb.append(item.position()).append(',')
                    .append(cell(s.title())).append(',')
                    .append(cell(s.artist())).append(',')
                    .append(cell(s.album())).append(',')
                    .append(cell(s.genre())).append(',')
                    .append(s.durationSecond()).append("\r\n");
        }
        return sb.toString();
    }

    /** Règle CSV standard : on entoure de guillemets et on double les guillemets internes. */
    private String cell(String value) {
        if (value == null) return "";
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
