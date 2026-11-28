package com.demo.playlist_api.services;

import com.demo.playlist_api.exceptions.NotFoundException;
import com.demo.playlist_api.models.records.PlaylistRequest;
import com.demo.playlist_api.models.records.PlaylistResponse;
import com.demo.playlist_api.models.records.PlaylistSummary;
import com.demo.playlist_api.repository.entities.PlaylistEntity;
import com.demo.playlist_api.repository.jpa.PlaylistRepository;
import com.demo.playlist_api.utils.mappers.PlaylistMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PlaylistService {
    private final PlaylistRepository playlistRepository;

    public List<PlaylistSummary> findAll() {
        return playlistRepository.findAllSummaries();
    }

    public PlaylistResponse findById(Long id) {
        return PlaylistMapper.toResponse(load(id));
    }

    @Transactional
    public PlaylistResponse create(PlaylistRequest req) {
        PlaylistEntity p = new PlaylistEntity();
        p.setName(req.name());
        p.setDescription(req.description());
        return PlaylistMapper.toResponse(playlistRepository.save(p));
    }

    @Transactional
    public PlaylistResponse update(Long id, PlaylistRequest req) {
        PlaylistEntity p = load(id);
        p.setName(req.name());
        p.setDescription(req.description());
        return PlaylistMapper.toResponse(p);
    }

    @Transactional
    public void delete(Long id) {
        playlistRepository.delete(load(id));
    }

    PlaylistEntity load(Long id) {
        return playlistRepository.findWithItemsById(id)
                .orElseThrow(() -> new NotFoundException("Playlist " + id + " introuvable"));
    }
}
