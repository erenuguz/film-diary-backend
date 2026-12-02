package com.filmdiary.backend.catalog.tmdb;

import com.filmdiary.backend.catalog.tmdb.dto.TmdbMovieResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import com.filmdiary.backend.catalog.exception.CatalogItemNotFoundException;
import com.filmdiary.backend.catalog.exception.CatalogProviderUnavailableException;
import org.springframework.web.client.ResourceAccessException;
import com.filmdiary.backend.catalog.tmdb.dto.TmdbMoviePageResponse;

@Component
public class TmdbClient {

    private final RestClient restClient;

    public TmdbClient(
            @Qualifier("tmdbRestClient") RestClient restClient
    ) {
        this.restClient = restClient;
    }

    public TmdbMovieResponse getMovie(int movieId) {
        try {
            TmdbMovieResponse movie = restClient.get()
                    .uri("/movie/{id}?language=tr-TR", movieId)
                    .retrieve()
                    .onStatus(status -> status.value() == 404,
                            (request, response) -> {
                                throw new CatalogItemNotFoundException(
                                        "TMDB kimliği " + movieId
                                                + " olan film bulunamadı."
                                );
                            })
                    .body(TmdbMovieResponse.class);

            if (movie == null) {
                throw new IllegalStateException("TMDB boş yanıt döndürdü.");
            }

            return movie;
        } catch (ResourceAccessException exception) {
            throw new CatalogProviderUnavailableException(
                    "Film bilgisi sağlayıcısına şu anda ulaşılamıyor.",
                    exception
            );
        }
    }

    public TmdbMoviePageResponse getPopularMovies(int page) {
        try {
            TmdbMoviePageResponse movies = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/movie/popular")
                            .queryParam("language", "tr-TR")
                            .queryParam("page", page)
                            .build())
                    .retrieve()
                    .body(TmdbMoviePageResponse.class);

            if (movies == null) {
                throw new IllegalStateException("TMDB boş yanıt döndürdü.");
            }

            return movies;
        } catch (ResourceAccessException exception) {
            throw new CatalogProviderUnavailableException(
                    "Film bilgisi sağlayıcısına şu anda ulaşılamıyor.",
                    exception
            );
        }
    }
}