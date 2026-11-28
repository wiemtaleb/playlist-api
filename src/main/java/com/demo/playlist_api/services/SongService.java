package com.demo.playlist_api.services;

import com.demo.playlist_api.exceptions.NotFoundException;
import com.demo.playlist_api.models.records.SongResponse;
import com.demo.playlist_api.repository.entities.SongEntity;
import com.demo.playlist_api.repository.jpa.SongRepository;
import com.demo.playlist_api.utils.mappers.PlaylistMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SongService {

    private final SongRepository songRepository;

    public List<SongResponse> findAll(String genre) {
        List<SongEntity> songs = (genre == null || genre.isBlank())
                ? songRepository.findAllByOrderByArtistAscTitleAsc()
                : songRepository.findByGenreIgnoreCaseOrderByArtistAscTitleAsc(genre.trim());
        return songs.stream().map(s -> PlaylistMapper.toResponse(s)).toList();
    }

    public SongResponse findById(Long id) {
        return songRepository.findById(id)
                .map(s -> PlaylistMapper.toResponse(s))
                .orElseThrow(() -> new NotFoundException("Chanson " + id + " introuvable"));
    }
}
