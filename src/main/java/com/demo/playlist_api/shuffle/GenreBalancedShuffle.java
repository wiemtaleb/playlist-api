package com.demo.playlist_api.shuffle;

import com.demo.playlist_api.repository.entities.SongEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.*;

@Component("GENRE_BALANCED")
@RequiredArgsConstructor
public class GenreBalancedShuffle implements ShuffleStrategy{
    private final Random random;

    private record Keyed(double key, SongEntity song) { }

    @Override
    public List<SongEntity> shuffle(List<SongEntity> songs) {
        // Regroupement par genre (insensible à la casse)
        Map<String, List<SongEntity>> byGenre = new TreeMap<>();
        for (SongEntity song : songs) {
            byGenre.computeIfAbsent(song.getGenre().toLowerCase(Locale.ROOT), g -> new ArrayList<>())
                    .add(song);
        }

        // Chaque chanson reçoit une clé qui l'espace régulièrement parmi celles de son genre
        List<Keyed> keyed = new ArrayList<>(songs.size());
        for (List<SongEntity> group : byGenre.values()) {
            Collections.shuffle(group, random);
            int k = group.size();
            for (int j = 0; j < k; j++) {
                keyed.add(new Keyed((j + random.nextDouble()) / k, group.get(j)));
            }
        }

        keyed.sort(Comparator.comparingDouble(Keyed::key));
        return keyed.stream().map(Keyed::song).toList();
    }
}
