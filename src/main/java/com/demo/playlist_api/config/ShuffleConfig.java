package com.demo.playlist_api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Random;

@Configuration
public class ShuffleConfig {

    @Bean
    public Random random() {
        return new Random();
    }
}