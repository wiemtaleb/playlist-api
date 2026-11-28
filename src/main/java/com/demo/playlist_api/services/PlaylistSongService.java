package com.demo.playlist_api.services;

import com.demo.playlist_api.exceptions.BadRequestException;
import com.demo.playlist_api.exceptions.ConflictException;
import com.demo.playlist_api.exceptions.NotFoundException;
import com.demo.playlist_api.models.records.PlaylistResponse;
import com.demo.playlist_api.repository.entities.PlaylistEntity;
import com.demo.playlist_api.repository.entities.PlaylistSongEntity;
import com.demo.playlist_api.repository.entities.SongEntity;
import com.demo.playlist_api.repository.jpa.PlaylistRepository;
import com.demo.playlist_api.repository.jpa.SongRepository;
import com.demo.playlist_api.shuffle.ShuffleStrategy;
import com.demo.playlist_api.utils.mappers.PlaylistMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class PlaylistSongService  {

    private final PlaylistRepository playlistRepository;
    private final SongRepository songRepository;
    private final Map<String, ShuffleStrategy> strategies;

    public PlaylistResponse addSong(Long playlistId, Long songId) {
        PlaylistEntity playlist = load(playlistId);
        SongEntity song = songRepository.findById(songId)
                .orElseThrow(() -> new NotFoundException("Chanson " + songId + " introuvable"));

        boolean alreadyIn = playlist.getItems().stream()
                .anyMatch(i -> i.getSong().getId().equals(songId));
        if (alreadyIn) {
            throw new ConflictException("Cette chanson est déjà dans la playlist");
        }

        PlaylistSongEntity item = new PlaylistSongEntity();
        item.setPlaylist(playlist);
        item.setSong(song);
        item.setPosition(playlist.getItems().size() + 1);
        playlist.getItems().add(item);
        return touchAndMap(playlist);
    }

    public PlaylistResponse removeSong(Long playlistId, Long songId) {
        PlaylistEntity playlist = load(playlistId);
        PlaylistSongEntity target = playlist.getItems().stream()
                .filter(i -> i.getSong().getId().equals(songId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Cette chanson n'est pas dans la playlist"));

        playlist.getItems().remove(target);
        renumber(playlist);
        return touchAndMap(playlist);
    }

    public PlaylistResponse reorder(Long playlistId, List<Long> orderedSongIds) {
        PlaylistEntity playlist = load(playlistId);
        applyOrder(playlist, orderedSongIds);
        return touchAndMap(playlist);
    }

    /** Applique un nouvel ordre. Réutilisé plus tard par le shuffle. */
    void applyOrder(PlaylistEntity playlist, List<Long> orderedSongIds) {
        Map<Long, PlaylistSongEntity> bySongId = playlist.getItems().stream()
                .collect(Collectors.toMap(i -> i.getSong().getId(), Function.identity()));

        boolean sameSongs = new HashSet<>(orderedSongIds).equals(bySongId.keySet());
        if (orderedSongIds.size() != bySongId.size() || !sameSongs) {
            throw new BadRequestException(
                    "La liste doit contenir exactement les chansons de la playlist, sans doublon");
        }
        for (int i = 0; i < orderedSongIds.size(); i++) {
            bySongId.get(orderedSongIds.get(i)).setPosition(i + 1);
        }
    }

    private void renumber(PlaylistEntity playlist) {
        List<PlaylistSongEntity> sorted = playlist.getItems().stream()
                .sorted(Comparator.comparingInt(PlaylistSongEntity::getPosition))
                .toList();
        for (int i = 0; i < sorted.size(); i++) {
            sorted.get(i).setPosition(i + 1);
        }
    }

    private PlaylistResponse touchAndMap(PlaylistEntity playlist) {
        playlist.setUpdatedAt(LocalDateTime.now());
        return PlaylistMapper.toResponse(playlist);
    }

    private PlaylistEntity load(Long id) {
        return playlistRepository.findWithItemsById(id)
                .orElseThrow(() -> new NotFoundException("Playlist " + id + " introuvable"));
    }

    public PlaylistResponse shuffle(Long playlistId, String strategyName) {
        ShuffleStrategy strategy = strategies.get(strategyName.toUpperCase(Locale.ROOT));
        if (strategy == null) {
            throw new BadRequestException(
                    "Stratégie inconnue : " + strategyName + ". Valeurs possibles : " + strategyNames());
        }

        PlaylistEntity playlist = load(playlistId);
        List<SongEntity> current = playlist.getItems().stream()
                .sorted(Comparator.comparingInt(PlaylistSongEntity::getPosition))
                .map(PlaylistSongEntity::getSong)
                .toList();

        List<SongEntity> shuffled = strategy.shuffle(current);

        applyOrder(playlist, shuffled.stream().map(SongEntity::getId).toList());
        return touchAndMap(playlist);
    }

    public List<String> strategyNames() {
        return strategies.keySet().stream().sorted().toList();
    }

}
