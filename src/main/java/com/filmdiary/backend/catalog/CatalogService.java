package com.filmdiary.backend.catalog;

import com.filmdiary.backend.catalog.dto.MovieDetailsResponse;
import com.filmdiary.backend.catalog.tmdb.TmdbClient;
import com.filmdiary.backend.catalog.tmdb.dto.TmdbMovieResponse;
import org.springframework.stereotype.Service;

@Service
public class CatalogService {

    private final TmdbClient tmdbClient;

    public CatalogService(TmdbClient tmdbClient) {
        this.tmdbClient = tmdbClient;
    }

    public MovieDetailsResponse getMovieFromTmdb(int tmdbId) {
        TmdbMovieResponse movie = tmdbClient.getMovie(tmdbId);

        return new MovieDetailsResponse(
                movie.id(),
                movie.title(),
                movie.overview()
        );
    }
}