package com.filmdiary.backend.catalog;

import com.filmdiary.backend.catalog.dto.CatalogPageResponse;
import com.filmdiary.backend.catalog.dto.MovieDetailsResponse;
import com.filmdiary.backend.catalog.tmdb.TmdbClient;
import com.filmdiary.backend.catalog.tmdb.TmdbMapper;
import com.filmdiary.backend.catalog.tmdb.dto.TmdbMoviePageResponse;
import com.filmdiary.backend.catalog.tmdb.dto.TmdbMovieResponse;
import org.springframework.stereotype.Service;
import com.filmdiary.backend.catalog.dto.GenreResponse;
import com.filmdiary.backend.catalog.tmdb.dto.TmdbGenreListResponse;

import java.util.List;

import com.filmdiary.backend.catalog.dto.SeriesDetailsResponse;
import com.filmdiary.backend.catalog.tmdb.dto.TmdbSeriesResponse;
import com.filmdiary.backend.catalog.dto.SeriesPageResponse;
import com.filmdiary.backend.catalog.tmdb.dto.TmdbSeriesPageResponse;

@Service
public class CatalogService {

    private final TmdbClient tmdbClient;
    private final TmdbMapper tmdbMapper;
    private final SeriesPageEnricher seriesPageEnricher;

    public CatalogService(
            TmdbClient tmdbClient,
            TmdbMapper tmdbMapper,
            SeriesPageEnricher seriesPageEnricher
    ) {
        this.tmdbClient = tmdbClient;
        this.tmdbMapper = tmdbMapper;
        this.seriesPageEnricher = seriesPageEnricher;
    }

    public MovieDetailsResponse getMovieFromTmdb(int tmdbId) {
        TmdbMovieResponse movie = tmdbClient.getMovie(tmdbId);

        return tmdbMapper.toMovieDetailsResponse(movie);
    }

    public CatalogPageResponse getPopularMovies(int page) {
        TmdbMoviePageResponse response = tmdbClient.getPopularMovies(page);

        List<MovieDetailsResponse> items = response.results().stream()
                .map(tmdbMapper::toMovieDetailsResponse)
                .toList();

        return new CatalogPageResponse(
                response.page(),
                response.totalPages(),
                response.totalResults(),
                items
        );
    }

    public CatalogPageResponse searchMovies(String query, int page) {
        TmdbMoviePageResponse response =
                tmdbClient.searchMovies(query, page);

        List<MovieDetailsResponse> items = response.results().stream()
                .map(tmdbMapper::toMovieDetailsResponse)
                .toList();

        return new CatalogPageResponse(
                response.page(),
                response.totalPages(),
                response.totalResults(),
                items
        );
    }

    public SeriesDetailsResponse getSeriesFromTmdb(int tmdbId) {
        TmdbSeriesResponse series = tmdbClient.getSeries(tmdbId);

        return tmdbMapper.toSeriesDetailsResponse(series);
    }

    public SeriesPageResponse searchSeries(String query, int page) {
        TmdbSeriesPageResponse response =
                tmdbClient.searchSeries(query, page);

        List<SeriesDetailsResponse> items =
                seriesPageEnricher.enrich(response.results());

        return new SeriesPageResponse(
                response.page(),
                response.totalPages(),
                response.totalResults(),
                items
        );
    }

    public SeriesPageResponse getPopularSeries(int page) {
        TmdbSeriesPageResponse response =
                tmdbClient.getPopularSeries(page);

        List<SeriesDetailsResponse> items =
                seriesPageEnricher.enrich(response.results());

        return new SeriesPageResponse(
                response.page(),
                response.totalPages(),
                response.totalResults(),
                items
        );
    }

    public List<GenreResponse> getMovieGenres() {
        TmdbGenreListResponse response = tmdbClient.getMovieGenres();

        return response.genres().stream()
                .map(tmdbMapper::toGenreResponse)
                .toList();
    }

    public List<GenreResponse> getSeriesGenres() {
        TmdbGenreListResponse response = tmdbClient.getSeriesGenres();

        return response.genres().stream()
                .map(tmdbMapper::toGenreResponse)
                .toList();
    }

    public CatalogPageResponse discoverMovies(
            int page,
            List<Integer> genreIds,
            Integer yearFrom,
            Integer yearTo,
            CatalogSort sort,
            Double minRating,
            Double maxRating
    ) {
        TmdbMoviePageResponse response =
                tmdbClient.discoverMovies(
                        page,
                        genreIds,
                        yearFrom,
                        yearTo,
                        sort,
                        minRating,
                        maxRating
                );

        List<MovieDetailsResponse> items = response.results().stream()
                .map(tmdbMapper::toMovieDetailsResponse)
                .toList();

        return new CatalogPageResponse(
                response.page(),
                response.totalPages(),
                response.totalResults(),
                items
        );
    }

    public SeriesPageResponse discoverSeries(
            int page,
            List<Integer> genreIds,
            Integer yearFrom,
            Integer yearTo,
            CatalogSort sort,
            Double minRating,
            Double maxRating
    ) {
        TmdbSeriesPageResponse response =
                tmdbClient.discoverSeries(
                        page,
                        genreIds,
                        yearFrom,
                        yearTo,
                        sort,
                        minRating,
                        maxRating
                );

        List<SeriesDetailsResponse> items =
                seriesPageEnricher.enrich(response.results());

        return new SeriesPageResponse(
                response.page(),
                response.totalPages(),
                response.totalResults(),
                items
        );
    }
}