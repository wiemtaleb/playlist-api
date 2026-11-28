package com.demo.playlist_api.recommendation;

import com.demo.playlist_api.repository.entities.SongEntity;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class RecommendationEngine {
    private static final double GENRE_WEIGHT = 10;
    private static final double RELATED_WEIGHT = 4;
    private static final double ARTIST_BONUS = 3;

    private static final Map<String, Set<String>> RELATED = Map.of(
            "rock", Set.of("pop", "folk"),
            "pop", Set.of("rock", "electronic", "hip-hop"),
            "electronic", Set.of("pop", "hip-hop"),
            "jazz", Set.of("classical", "folk"),
            "hip-hop", Set.of("pop", "electronic"),
            "folk", Set.of("rock", "jazz"),
            "classical", Set.of("jazz"));

    public List<ScoredSong> recommend(TasteProfile profile, Collection<SongEntity> candidates, int limit) {
        return candidates.stream()
                .map(song -> score(profile, song))
                .filter(scored -> scored.score() > 0)
                .sorted(Comparator.comparingDouble(ScoredSong::score).reversed()
                        .thenComparing(s -> s.song().getArtist())
                        .thenComparing(s -> s.song().getTitle()))
                .limit(limit)
                .toList();
    }

    private ScoredSong score(TasteProfile profile, SongEntity song) {
        String genre = TasteProfile.key(song.getGenre());
        double same = profile.genreShare().getOrDefault(genre, 0.0);
        double related = RELATED.getOrDefault(genre, Set.of()).stream()
                .mapToDouble(g -> profile.genreShare().getOrDefault(g, 0.0))
                .sum();
        boolean knownArtist = profile.artists().contains(TasteProfile.key(song.getArtist()));

        List<String> reasons = new ArrayList<>();
        if (same > 0) {
            reasons.add("Même genre que " + Math.round(same * 100) + " % de la sélection");
        }
        if (related > 0) {
            reasons.add("Genre proche de ceux de la sélection");
        }
        if (knownArtist) {
            reasons.add("Artiste déjà présent");
        }

        double score = GENRE_WEIGHT * same + RELATED_WEIGHT * related
                + (knownArtist ? ARTIST_BONUS : 0);
        return new ScoredSong(song, Math.round(score * 100) / 100.0, reasons);
    }
}
