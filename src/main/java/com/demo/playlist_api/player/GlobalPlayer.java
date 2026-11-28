package com.demo.playlist_api.player;

import com.demo.playlist_api.exceptions.BadRequestException;
import com.demo.playlist_api.exceptions.ConflictException;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

@Component
public class GlobalPlayer {
    private final ReentrantLock lock = new ReentrantLock();

    private PlaybackStatus status = PlaybackStatus.STOPPED;
    private Long playlistId;
    private List<PlayerTrack> queue = List.of();
    private int index = -1;

    public PlayerStatus play(Long playlistId, List<PlayerTrack> tracks, int startIndex) {
        if (tracks.isEmpty()) {
            throw new BadRequestException("La playlist est vide : rien à lire");
        }
        if (startIndex < 0 || startIndex >= tracks.size()) {
            throw new BadRequestException("Position de départ invalide");
        }
        return locked(() -> {
            this.playlistId = playlistId;
            this.queue = List.copyOf(tracks);   // copie immuable
            this.index = startIndex;
            this.status = PlaybackStatus.PLAYING;
            return snapshot();
        });
    }

    public PlayerStatus pause() {
        return locked(() -> {
            requireLoaded();
            if (status == PlaybackStatus.PLAYING) {
                status = PlaybackStatus.PAUSED;
            }
            return snapshot();
        });
    }

    public PlayerStatus resume() {
        return locked(() -> {
            requireLoaded();
            status = PlaybackStatus.PLAYING;
            return snapshot();
        });
    }

    public PlayerStatus next() {
        return locked(() -> {
            requireLoaded();
            if (index >= queue.size() - 1) {
                reset();                         // fin de la file : le player s'arrête
            } else {
                index++;
                status = PlaybackStatus.PLAYING;
            }
            return snapshot();
        });
    }

    public PlayerStatus previous() {
        return locked(() -> {
            requireLoaded();
            if (index > 0) {
                index--;
            }                                    // au premier titre : on le relance
            status = PlaybackStatus.PLAYING;
            return snapshot();
        });
    }

    public PlayerStatus stop() {
        return locked(() -> {
            reset();
            return snapshot();
        });
    }

    public PlayerStatus status() {
        return locked(this::snapshot);
    }

    // ---- méthodes internes : toujours appelées verrou pris ----

    private PlayerStatus locked(Supplier<PlayerStatus> action) {
        lock.lock();
        try {
            return action.get();
        } finally {
            lock.unlock();                       // libéré même en cas d'exception
        }
    }

    private void requireLoaded() {
        if (queue.isEmpty()) {
            throw new ConflictException("Aucune lecture en cours");
        }
    }

    private void reset() {
        status = PlaybackStatus.STOPPED;
        playlistId = null;
        queue = List.of();
        index = -1;
    }

    private PlayerStatus snapshot() {
        PlayerTrack current = index >= 0 ? queue.get(index) : null;
        return new PlayerStatus(status, playlistId, index, queue.size(), current, queue);
    }
}