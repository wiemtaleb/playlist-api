package com.demo.playlist_api.services;

import com.demo.playlist_api.exceptions.BadRequestException;
import com.demo.playlist_api.exceptions.NotFoundException;
import com.demo.playlist_api.recommendation.RecommendationEngine;
import com.demo.playlist_api.recommendation.RecommendationResponse;
import com.demo.playlist_api.recommendation.ScoredSong;
import com.demo.playlist_api.recommendation.TasteProfile;
import com.demo.playlist_api.repository.entities.PlaylistEntity;
import com.demo.playlist_api.repository.entities.PlaylistSongEntity;
import com.demo.playlist_api.repository.entities.SongEntity;
import com.demo.playlist_api.repository.jpa.PlaylistRepository;
import com.demo.playlist_api.repository.jpa.SongRepository;
import com.demo.playlist_api.utils.mappers.PlaylistMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RecommendationService {

    private final PlaylistRepository playlistRepository;
    private final SongRepository songRepository;
    private final RecommendationEngine engine;

    public List<RecommendationResponse> forPlaylist(Long playlistId, int limit) {
        checkLimit(limit);
        PlaylistEntity playlist = playlistRepository.findWithItemsById(playlistId)
                .orElseThrow(() -> new NotFoundException("Playlist " + playlistId + " introuvable"));

        List<SongEntity> inPlaylist = playlist.getItems().stream().map(PlaylistSongEntity::getSong).toList();
        if (inPlaylist.isEmpty()) {
            return List.of();                       // rien sur quoi se baser
        }

        Set<Long> excluded = inPlaylist.stream().map(SongEntity::getId).collect(Collectors.toSet());
        List<SongEntity> candidates = songRepository.findAll().stream()
                .filter(s -> !excluded.contains(s.getId()))
                .toList();

        return engine.recommend(TasteProfile.fromSongs(inPlaylist), candidates, limit).stream()
                .map(r -> new RecommendationResponse(PlaylistMapper.toResponse(r.song()),
                        r.score(), r.reasons()))
                .toList();
    }

    /** Utilisé par le quick-start : recommandations à partir d'un genre. */
    public List<ScoredSong> forGenre(String genre, int limit) {
        checkLimit(limit);
        return engine.recommend(TasteProfile.fromGenre(genre), songRepository.findAll(), limit);
    }

    private void checkLimit(int limit) {
        if (limit < 1 || limit > 50) {
            throw new BadRequestException("limit doit être compris entre 1 et 50");
        }
    }
}