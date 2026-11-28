package com.demo.playlist_api.services;

import com.demo.playlist_api.exceptions.BadRequestException;
import com.demo.playlist_api.models.records.PlaylistRequest;
import com.demo.playlist_api.models.records.PlaylistResponse;
import com.demo.playlist_api.player.PlayerStatus;
import com.demo.playlist_api.quickStart.QuickStartRequest;
import com.demo.playlist_api.quickStart.QuickStartResponse;
import com.demo.playlist_api.recommendation.ScoredSong;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class QuickStartService {

    private final TransactionTemplate transactionTemplate;
    private final RecommendationService recommendationService;
    private final PlaylistService playlistService;
    private final PlaylistSongService playlistSongService;
    private final PlayerService playerService;

    public QuickStartResponse quickStart(QuickStartRequest req) {
        // Étapes 1 à 4 : tout ou rien. La transaction est validée au retour de execute().
        PlaylistResponse playlist = Objects.requireNonNull(
                transactionTemplate.execute(status -> createAndFill(req)));

        // Étape 5 : seulement une fois les données validées en base
        PlayerStatus player = playerService.play(playlist.id(), null);
        return new QuickStartResponse(playlist, player);
    }

    private PlaylistResponse createAndFill(QuickStartRequest req) {
        // Vérifier AVANT d'écrire : rien n'est créé si aucune suggestion n'existe
        List<ScoredSong> picks = recommendationService.forGenre(req.seedGenre(), req.sizeOrDefault());
        if (picks.isEmpty()) {
            throw new BadRequestException("Aucune chanson trouvée pour le genre : " + req.seedGenre());
        }

        PlaylistResponse created = playlistService.create(
                new PlaylistRequest(req.name(), req.description()));

        PlaylistResponse current = created;
        for (ScoredSong pick : picks) {
            current = playlistSongService.addSong(created.id(), pick.song().getId());
        }

        if (req.shuffleStrategy() != null && !req.shuffleStrategy().isBlank()) {
            current = playlistSongService.shuffle(created.id(), req.shuffleStrategy());
        }
        return current;
    }
}
