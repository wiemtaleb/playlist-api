package com.demo.playlist_api.shuffle;

import com.demo.playlist_api.repository.entities.SongEntity;

class SongFixtures {
    private  SongFixtures() { }

    static SongEntity song(long id, String artist, String genre) {
        SongEntity s = new SongEntity();
        s.setId(id);
        s.setArtist(artist);
        s.setGenre(genre);
        s.setTitle("Titre " + id);
        return s;
    }
}
