package com.demo.playlist_api.shuffle;

import com.demo.playlist_api.repository.entities.SongEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

@Component("RANDOM")
@RequiredArgsConstructor
public class RandomShuffle implements ShuffleStrategy {

    private final Random random;

    @Override
    public List<SongEntity> shuffle(List<SongEntity> songs) {
        List<SongEntity> copy = new ArrayList<>(songs);
        Collections.shuffle(copy, random);
        return copy;
    }
}
