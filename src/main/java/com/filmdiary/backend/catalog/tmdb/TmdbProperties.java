package com.filmdiary.backend.catalog.tmdb;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "film-diary.tmdb")
public record TmdbProperties(
        String baseUrl,
        String token
) {
}