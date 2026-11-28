package com.demo.playlist_api.shuffle;


import com.demo.playlist_api.repository.entities.SongEntity;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static com.demo.playlist_api.shuffle.SongFixtures.song;
import static org.assertj.core.api.Assertions.assertThat;

class SmartShuffleTest {

    @Test
    void neverRepeatsAnArtistBackToBack_whenAvoidable() {
        List<SongEntity> songs = new ArrayList<>();
        long id = 1;
        for (String artist : List.of("A", "B", "C")) {
            for (int i = 0; i < 3; i++) {
                songs.add(song(id++, artist, "Rock"));
            }
        }

        for (long seed = 0; seed < 200; seed++) {
            List<SongEntity> result = new SmartShuffle(new Random(seed)).shuffle(songs);
            for (int i = 1; i < result.size(); i++) {
                assertThat(result.get(i).getArtist())
                        .as("seed %d, position %d", seed, i)
                        .isNotEqualTo(result.get(i - 1).getArtist());
            }
        }
    }

    @Test
    void keepsExactlyTheSameSongs() {
        List<SongEntity> songs = List.of(song(1, "A", "Rock"), song(2, "A", "Rock"),
                song(3, "B", "Pop"), song(4, "C", "Jazz"));
        List<SongEntity> result = new SmartShuffle(new Random(1)).shuffle(songs);
        assertThat(result).containsExactlyInAnyOrderElementsOf(songs);
    }

    @Test
    void doesNotFail_whenAvoidingRepeatsIsImpossible() {
        List<SongEntity> songs = List.of(song(1, "A", "Rock"), song(2, "A", "Rock"), song(3, "A", "Rock"));
        List<SongEntity> result = new SmartShuffle(new Random(1)).shuffle(songs);
        assertThat(result).containsExactlyInAnyOrderElementsOf(songs);
    }

    @Test
    void handlesEmptyList() {
        assertThat(new SmartShuffle(new Random(1)).shuffle(List.of())).isEmpty();
    }

    @Test
    void doesNotModifyItsInput() {
        List<SongEntity> songs = new ArrayList<>(List.of(song(1, "A", "Rock"), song(2, "B", "Pop")));
        List<SongEntity> copy = new ArrayList<>(songs);
        new SmartShuffle(new Random(1)).shuffle(songs);
        assertThat(songs).containsExactlyElementsOf(copy);
    }
}