package com.demo.playlist_api.repository.jpa;

import com.demo.playlist_api.repository.entities.SongEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SongRepository extends JpaRepository<SongEntity, Long> {

    List<SongEntity> findAllByOrderByArtistAscTitleAsc();

    List<SongEntity> findByGenreIgnoreCaseOrderByArtistAscTitleAsc(String genre);
}
