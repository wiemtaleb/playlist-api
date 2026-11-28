package com.demo.playlist_api.shuffle;

import com.demo.playlist_api.repository.entities.SongEntity;

import java.util.List;

public interface ShuffleStrategy {
    /** Renvoie une NOUVELLE liste mélangée, sans modifier celle reçue. */
    List<SongEntity> shuffle(List<SongEntity> songs);
}
