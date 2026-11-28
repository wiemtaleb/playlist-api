package com.demo.playlist_api.shuffle;

import com.demo.playlist_api.repository.entities.SongEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.*;

@Component("SMART")
@RequiredArgsConstructor
public class SmartShuffle implements ShuffleStrategy {

        private final Random random;

        @Override
        public List<SongEntity> shuffle(List<SongEntity> songs) {
            // 1. Mélange initial, puis regroupement par artiste (TreeMap : ordre stable)
            List<SongEntity> shuffled = new ArrayList<>(songs);
            Collections.shuffle(shuffled, random);

            Map<String, Deque<SongEntity>> byArtist = new TreeMap<>();
            for (SongEntity song : shuffled) {
                byArtist.computeIfAbsent(song.getArtist(), a -> new ArrayDeque<>()).add(song);
            }

            // 2. Construction : à chaque pas, on choisit un artiste différent du précédent
            List<SongEntity> result = new ArrayList<>(songs.size());
            String last = null;
            while (result.size() < songs.size()) {
                String artist = pickArtist(byArtist, last);
                Deque<SongEntity> queue = byArtist.get(artist);
                result.add(queue.poll());
                if (queue.isEmpty()) {
                    byArtist.remove(artist);
                }
                last = artist;
            }
            return result;
        }

        private String pickArtist(Map<String, Deque<SongEntity>> byArtist, String last) {
            List<String> candidates = byArtist.keySet().stream()
                    .filter(a -> !a.equals(last))
                    .toList();
            if (candidates.isEmpty()) {
                return last; // il ne reste que l'artiste précédent : répétition inévitable
            }
            int max = candidates.stream().mapToInt(a -> byArtist.get(a).size()).max().orElseThrow();
            List<String> best = candidates.stream()
                    .filter(a -> byArtist.get(a).size() == max)
                    .toList();
            return best.get(random.nextInt(best.size()));
        }
}
