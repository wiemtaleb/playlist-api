package com.demo.playlist_api.export;

import com.demo.playlist_api.models.records.PlaylistResponse;

public interface PlaylistExporter {

    String contentType();

    String extension();

    String export(PlaylistResponse playlist);
}
