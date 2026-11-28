CREATE TABLE song (
                      id               BIGSERIAL PRIMARY KEY,
                      title            VARCHAR(200) NOT NULL,
                      artist           VARCHAR(150) NOT NULL,
                      album            VARCHAR(150),
                      genre            VARCHAR(50)  NOT NULL,
                      duration_seconds INT          NOT NULL CHECK (duration_seconds > 0)
);

CREATE TABLE playlist (
                          id          BIGSERIAL PRIMARY KEY,
                          name        VARCHAR(150) NOT NULL,
                          description VARCHAR(500),
                          created_at  TIMESTAMP    NOT NULL DEFAULT now(),
                          updated_at  TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE TABLE playlist_song (
                               id          BIGSERIAL PRIMARY KEY,
                               playlist_id BIGINT NOT NULL REFERENCES playlist(id) ON DELETE CASCADE,
                               song_id     BIGINT NOT NULL REFERENCES song(id),
                               position    INT    NOT NULL,
                               CONSTRAINT uq_playlist_position UNIQUE (playlist_id, position)
                                   DEFERRABLE INITIALLY DEFERRED
);