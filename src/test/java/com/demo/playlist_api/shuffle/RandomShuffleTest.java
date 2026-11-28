package com.demo.playlist_api.shuffle;

import com.demo.playlist_api.repository.entities.SongEntity;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static com.demo.playlist_api.shuffle.SongFixtures.song;
import static org.assertj.core.api.Assertions.assertThat;

class RandomShuffleTest {
    @Test
    void keepsExactlyTheSameSongsAndDoesNotModifyInput() {
        List<SongEntity> songs = new ArrayList<>();
        for (long i = 1; i <= 20; i++) songs.add(song(i, "A" + i, "Rock"));
        List<SongEntity> original = new ArrayList<>(songs);

        List<SongEntity> result = new RandomShuffle(new Random(5)).shuffle(songs);

        assertThat(result).containsExactlyInAnyOrderElementsOf(original);
        assertThat(songs).containsExactlyElementsOf(original);
    }

    @Test
    void isReproducibleWithTheSameSeed() {
        List<SongEntity> songs = new ArrayList<>();
        for (long i = 1; i <= 20; i++) songs.add(song(i, "A" + i, "Rock"));

        List<SongEntity> first = new RandomShuffle(new Random(42)).shuffle(songs);
        List<SongEntity> second = new RandomShuffle(new Random(42)).shuffle(songs);

        assertThat(first).containsExactlyElementsOf(second);
    }
}
