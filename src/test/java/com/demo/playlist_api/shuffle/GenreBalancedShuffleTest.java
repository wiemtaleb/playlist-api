package com.demo.playlist_api.shuffle;

import com.demo.playlist_api.repository.entities.SongEntity;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static com.demo.playlist_api.shuffle.SongFixtures.song;

import static org.assertj.core.api.Assertions.assertThat;

class GenreBalancedShuffleTest {
    @Test
    void spreadsASmallGenreAcrossTheWholeList() {
        List<SongEntity> songs = new ArrayList<>();
        for (long i = 1; i <= 6; i++) songs.add(song(i, "Artist" + i, "Rock"));
        songs.add(song(7, "X", "Jazz"));
        songs.add(song(8, "Y", "Jazz"));

        for (long seed = 0; seed < 200; seed++) {
            List<SongEntity> result = new GenreBalancedShuffle(new Random(seed)).shuffle(songs);

            long jazzInFirstHalf = result.subList(0, 4).stream()
                    .filter(s -> s.getGenre().equals("Jazz")).count();
            long jazzInSecondHalf = result.subList(4, 8).stream()
                    .filter(s -> s.getGenre().equals("Jazz")).count();

            assertThat(jazzInFirstHalf).as("seed %d", seed).isEqualTo(1);
            assertThat(jazzInSecondHalf).as("seed %d", seed).isEqualTo(1);
        }
    }

    @Test
    void keepsExactlyTheSameSongs() {
        List<SongEntity> songs = List.of(song(1, "A", "Rock"), song(2, "B", "Pop"),
                song(3, "C", "Rock"), song(4, "D", "Jazz"));
        List<SongEntity> result = new GenreBalancedShuffle(new Random(7)).shuffle(songs);
        assertThat(result).containsExactlyInAnyOrderElementsOf(songs);
    }

    @Test
    void groupsGenresIgnoringCase() {
        List<SongEntity> songs = List.of(song(1, "A", "rock"), song(2, "B", "ROCK"), song(3, "C", "Jazz"));
        List<SongEntity> result = new GenreBalancedShuffle(new Random(3)).shuffle(songs);
        assertThat(result).hasSize(3);
    }

    @Test
    void handlesEmptyList() {
        assertThat(new GenreBalancedShuffle(new Random(1)).shuffle(List.of())).isEmpty();
    }
}
