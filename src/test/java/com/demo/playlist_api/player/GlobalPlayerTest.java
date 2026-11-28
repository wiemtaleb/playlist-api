package com.demo.playlist_api.player;

import com.demo.playlist_api.exceptions.BadRequestException;
import com.demo.playlist_api.exceptions.ConflictException;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

class GlobalPlayerTest {

    private static List<PlayerTrack> tracks(int n) {
        return IntStream.rangeClosed(1, n)
                .mapToObj(i -> new PlayerTrack((long) i, "Titre " + i, "Artiste", 180))
                .toList();
    }

    @Test
    void startsStopped() {
        PlayerStatus s = new GlobalPlayer().status();
        assertThat(s.status()).isEqualTo(PlaybackStatus.STOPPED);
        assertThat(s.current()).isNull();
    }

    @Test
    void playStartsAtTheFirstTrack() {
        GlobalPlayer player = new GlobalPlayer();
        PlayerStatus s = player.play(1L, tracks(3), 0);
        assertThat(s.status()).isEqualTo(PlaybackStatus.PLAYING);
        assertThat(s.current().songId()).isEqualTo(1L);
        assertThat(s.queueSize()).isEqualTo(3);
    }

    @Test
    void playingAnEmptyPlaylistIsRejected() {
        assertThatThrownBy(() -> new GlobalPlayer().play(1L, List.of(), 0))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void pauseThenResume() {
        GlobalPlayer player = new GlobalPlayer();
        player.play(1L, tracks(3), 0);
        assertThat(player.pause().status()).isEqualTo(PlaybackStatus.PAUSED);
        assertThat(player.resume().status()).isEqualTo(PlaybackStatus.PLAYING);
    }

    @Test
    void controlsAreRejectedWhenNothingIsLoaded() {
        GlobalPlayer player = new GlobalPlayer();
        assertThatThrownBy(player::pause).isInstanceOf(ConflictException.class);
        assertThatThrownBy(player::next).isInstanceOf(ConflictException.class);
        assertThatThrownBy(player::previous).isInstanceOf(ConflictException.class);
    }

    @Test
    void nextAdvancesAndPlaysEvenWhenPaused() {
        GlobalPlayer player = new GlobalPlayer();
        player.play(1L, tracks(3), 0);
        player.pause();
        PlayerStatus s = player.next();
        assertThat(s.index()).isEqualTo(1);
        assertThat(s.status()).isEqualTo(PlaybackStatus.PLAYING);
    }

    @Test
    void nextOnTheLastTrackStopsThePlayer() {
        GlobalPlayer player = new GlobalPlayer();
        player.play(1L, tracks(2), 1);
        PlayerStatus s = player.next();
        assertThat(s.status()).isEqualTo(PlaybackStatus.STOPPED);
        assertThat(s.queueSize()).isZero();
    }

    @Test
    void previousGoesBackButStaysOnTheFirstTrack() {
        GlobalPlayer player = new GlobalPlayer();
        player.play(1L, tracks(3), 2);
        assertThat(player.previous().index()).isEqualTo(1);
        assertThat(player.previous().index()).isEqualTo(0);
        assertThat(player.previous().index()).isEqualTo(0);
    }

    @Test
    void concurrentNextCallsNeverLoseAnUpdate() throws Exception {
        GlobalPlayer player = new GlobalPlayer();
        player.play(1L, tracks(500), 0);

        int threads = 100;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch go = new CountDownLatch(1);

        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < threads; i++) {
            futures.add(pool.submit(() -> {
                ready.countDown();
                go.await();            // tous les threads partent en même temps
                player.next();
                return null;
            }));
        }
        ready.await();
        go.countDown();
        for (Future<?> f : futures) {
            f.get(5, TimeUnit.SECONDS);
        }
        pool.shutdown();

        assertThat(player.status().index()).isEqualTo(100);
    }
}