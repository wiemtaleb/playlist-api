package com.demo.playlist_api.export;

import com.demo.playlist_api.models.records.PlaylistResponse;
import com.demo.playlist_api.models.records.PlaylistSongResponse;
import com.demo.playlist_api.models.records.SongResponse;
import org.springframework.stereotype.Component;

@Component("M3U")
public class M3uExporter implements PlaylistExporter{
    @Override
    public String contentType() { return "audio/x-mpegurl"; }

    @Override
    public String extension() { return "m3u"; }

    @Override
    public String export(PlaylistResponse playlist) {
        StringBuilder sb = new StringBuilder("#EXTM3U\n");
        sb.append("#PLAYLIST:").append(clean(playlist.name())).append('\n');
        for (PlaylistSongResponse item : playlist.songs()) {
            SongResponse song = item.song();
            String label = clean(song.artist()) + " - " + clean(song.title());
            sb.append("#EXTINF:").append(song.durationSecond()).append(',').append(label).append('\n');
            sb.append(label).append(".mp3\n");
        }
        return sb.toString();
    }

    /** Supprime les retours à la ligne : ils casseraient la structure du fichier. */
    private String clean(String text) {
        return text == null ? "" : text.replaceAll("[\\r\\n]+", " ").trim();
    }
}
