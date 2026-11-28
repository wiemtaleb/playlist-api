package com.demo.playlist_api.utils.mappers;

import com.demo.playlist_api.models.records.PlaylistResponse;
import com.demo.playlist_api.models.records.PlaylistSongResponse;
import com.demo.playlist_api.models.records.SongResponse;
import com.demo.playlist_api.repository.entities.PlaylistEntity;
import com.demo.playlist_api.repository.entities.PlaylistSongEntity;
import com.demo.playlist_api.repository.entities.SongEntity;

import java.util.Comparator;
import java.util.List;

public final class PlaylistMapper {
    private PlaylistMapper() {}

    public static SongResponse toResponse(SongEntity s) {
        return new SongResponse(s.getId(), s.getTitle(), s.getArtist(),
                s.getAlbum(), s.getGenre(), s.getDurationSeconds());
    }

    public static PlaylistResponse toResponse(PlaylistEntity p) {
        List<PlaylistSongResponse> songs = p.getItems().stream()
                .sorted(Comparator.comparingInt(PlaylistSongEntity::getPosition))
                .map(i -> new PlaylistSongResponse(i.getPosition(), toResponse(i.getSong())))
                .toList();
        return new PlaylistResponse(p.getId(), p.getName(), p.getDescription(),
                p.getCreatedAt(), p.getUpdatedAt(), songs);
    }
}



