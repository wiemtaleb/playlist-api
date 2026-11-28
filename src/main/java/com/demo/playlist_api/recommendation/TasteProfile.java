package com.demo.playlist_api.recommendation;

import com.demo.playlist_api.repository.entities.SongEntity;

import java.util.*;

public record TasteProfile(Map<String, Double> genreShare, Set<String> artists) {

        /** Profil déduit du contenu d'une playlist. */
        public static TasteProfile fromSongs(Collection<SongEntity> songs) {
            Map<String, Double> share = new HashMap<>();
            Set<String> artists = new HashSet<>();
            for (SongEntity s : songs) {
                share.merge(key(s.getGenre()), 1.0 / songs.size(), Double::sum);
                artists.add(key(s.getArtist()));
            }
            return new TasteProfile(share, artists);
        }

        /** Profil à 100 % d'un seul genre (utilisé par le quick-start). */
        public static TasteProfile fromGenre(String genre) {
            return new TasteProfile(Map.of(key(genre), 1.0), Set.of());
        }

        static String key(String text) {
            return text == null ? "" : text.trim().toLowerCase(Locale.ROOT);
        }
    }