package com.filmdiary.backend.catalog;

import com.filmdiary.backend.catalog.dto.MovieDetailsResponse;
import com.filmdiary.backend.catalog.tmdb.TmdbClient;
import com.filmdiary.backend.catalog.tmdb.dto.TmdbMovieResponse;
import org.springframework.stereotype.Service;
import com.filmdiary.backend.catalog.dto.CatalogPageResponse;
import com.filmdiary.backend.catalog.tmdb.dto.TmdbMoviePageResponse;

import java.util.List;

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

    public CatalogPageResponse getPopularMovies(int page) {
        TmdbMoviePageResponse response = tmdbClient.getPopularMovies(page);

        List<MovieDetailsResponse> items = response.results().stream()
                .map(movie -> new MovieDetailsResponse(
                        movie.id(),
                        movie.title(),
                        movie.overview()
                ))
                .toList();

        return new CatalogPageResponse(
                response.page(),
                response.totalPages(),
                response.totalResults(),
                items
        );
    }
}