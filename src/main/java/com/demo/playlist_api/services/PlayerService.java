package com.demo.playlist_api.services;

import com.demo.playlist_api.exceptions.BadRequestException;
import com.demo.playlist_api.models.records.PlaylistResponse;
import com.demo.playlist_api.player.GlobalPlayer;
import com.demo.playlist_api.player.PlayerStatus;
import com.demo.playlist_api.player.PlayerTrack;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
public class PlayerService {

    private final GlobalPlayer player;
    private final PlaylistService playlistService;

    public PlayerStatus play(Long playlistId, Long startSongId) {
        PlaylistResponse playlist = playlistService.findById(playlistId);   // 404 si inconnue
        List<PlayerTrack> tracks = playlist.songs().stream()
                .map(i -> new PlayerTrack(i.song().id(), i.song().title(),
                        i.song().artist(), i.song().durationSecond()))
                .toList();

        int start = 0;
        if (startSongId != null) {
            start = IntStream.range(0, tracks.size())
                    .filter(i -> tracks.get(i).songId().equals(startSongId))
                    .findFirst()
                    .orElseThrow(() -> new BadRequestException("Cette chanson n'est pas dans la playlist"));
        }
        return player.play(playlistId, tracks, start);
    }

    public PlayerStatus pause()    { return player.pause(); }
    public PlayerStatus resume()   { return player.resume(); }
    public PlayerStatus next()     { return player.next(); }
    public PlayerStatus previous() { return player.previous(); }
    public PlayerStatus stop()     { return player.stop(); }
    public PlayerStatus status()   { return player.status(); }
}
