ALTER TABLE playlist_song
    ADD CONSTRAINT uq_playlist_song UNIQUE (playlist_id, song_id);