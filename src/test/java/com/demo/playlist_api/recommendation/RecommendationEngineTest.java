package com.demo.playlist_api.recommendation;

import com.demo.playlist_api.repository.entities.SongEntity;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class RecommendationEngineTest {

    private final RecommendationEngine engine = new RecommendationEngine();

    private static SongEntity s(long id, String artist, String genre) {
        SongEntity song = new SongEntity();
        song.setId(id);
        song.setArtist(artist);
        song.setGenre(genre);
        song.setTitle("Titre " + id);
        return song;
    }

    private static List<Long> ids(List<ScoredSong> result) {
        return result.stream().map(r -> r.song().getId()).toList();
    }

    @Test
    void sameGenreBeatsRelatedGenre() {
        TasteProfile profile = TasteProfile.fromSongs(List.of(s(1, "A", "Rock"), s(2, "B", "Rock")));
        List<ScoredSong> result = engine.recommend(profile,
                List.of(s(10, "X", "Pop"), s(11, "Y", "Rock")), 10);

        assertThat(ids(result)).containsExactly(11L, 10L);   // Rock = 10 points, Pop = 4
    }

    @Test
    void unrelatedGenreIsExcluded() {
        TasteProfile profile = TasteProfile.fromSongs(List.of(s(1, "A", "Rock")));
        List<ScoredSong> result = engine.recommend(profile, List.of(s(10, "Z", "Classical")), 10);

        assertThat(result).isEmpty();
    }

    @Test
    void knownArtistGetsABonus() {
        TasteProfile profile = TasteProfile.fromSongs(List.of(s(1, "A", "Rock")));
        List<ScoredSong> result = engine.recommend(profile,
                List.of(s(10, "Z", "Rock"), s(11, "A", "Rock")), 10);

        assertThat(ids(result)).containsExactly(11L, 10L);   // 13 points contre 10
    }

    @Test
    void respectsTheLimitAndSortsByDescendingScore() {
        TasteProfile profile = TasteProfile.fromSongs(List.of(s(1, "A", "Rock")));
        List<SongEntity> candidates = new ArrayList<>();
        for (long i = 10; i < 20; i++) {
            candidates.add(s(i, "Artiste" + i, i % 2 == 0 ? "Rock" : "Pop"));
        }

        List<ScoredSong> result = engine.recommend(profile, candidates, 3);

        assertThat(result).hasSize(3);
        assertThat(result).isSortedAccordingTo(Comparator.comparingDouble(ScoredSong::score).reversed());
    }

    @Test
    void emptyProfileRecommendsNothing() {
        TasteProfile profile = TasteProfile.fromSongs(List.of());
        assertThat(engine.recommend(profile, List.of(s(1, "A", "Rock")), 10)).isEmpty();
    }
}