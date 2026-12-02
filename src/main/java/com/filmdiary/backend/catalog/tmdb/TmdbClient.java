package com.filmdiary.backend.catalog.tmdb;

import com.filmdiary.backend.catalog.tmdb.dto.TmdbMovieResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class TmdbClient {

    private final RestClient restClient;

    public TmdbClient(
            @Qualifier("tmdbRestClient") RestClient restClient
    ) {
        this.restClient = restClient;
    }

    public TmdbMovieResponse getMovie(int movieId) {
        TmdbMovieResponse movie = restClient.get()
                .uri("/movie/{id}?language=tr-TR", movieId)
                .retrieve()
                .body(TmdbMovieResponse.class);

        if (movie == null) {
            throw new IllegalStateException("TMDB boş yanıt döndürdü.");
        }

        return movie;
    }
}