package com.filmdiary.backend.catalog;

import com.filmdiary.backend.catalog.dto.*;
import com.filmdiary.backend.catalog.tmdb.TmdbClient;
import com.filmdiary.backend.catalog.tmdb.TmdbMapper;
import com.filmdiary.backend.catalog.tmdb.dto.TmdbMoviePageResponse;
import com.filmdiary.backend.catalog.tmdb.dto.TmdbMovieResponse;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import com.filmdiary.backend.catalog.tmdb.dto.TmdbGenreListResponse;

import java.util.List;

import com.filmdiary.backend.catalog.tmdb.dto.TmdbSeriesResponse;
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

    @Cacheable(cacheNames = "tmdbMovieCollections", sync = true)
    public MovieCollectionResponse getMovieCollection(int collectionId) {
        return tmdbMapper.toMovieCollectionResponse(tmdbClient.getMovieCollection(collectionId));
    }

    public CatalogPageResponse getPopularMovies(int page) {
        TmdbMoviePageResponse response = tmdbClient.getPopularMovies(page);

        List<MovieDetailsResponse> items = mapMoviePage(response);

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

        List<MovieDetailsResponse> items = mapMoviePage(response);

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

    @Cacheable(cacheNames = "tmdbSeriesSeasons", sync = true)
    public SeriesSeasonResponse getSeriesSeason(int tmdbId, int seasonNumber) {
        return tmdbMapper.toSeriesSeasonResponse(
                seasonNumber, tmdbClient.getSeriesSeason(tmdbId, seasonNumber)
        );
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
            Double maxRating,
            DiscoverOptions options
    ) {
        TmdbMoviePageResponse response =
                tmdbClient.discoverMovies(
                        page,
                        genreIds,
                        yearFrom,
                        yearTo,
                        sort,
                        minRating,
                        maxRating,
                        options
                );

        List<MovieDetailsResponse> items = mapMoviePage(response);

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
            Double maxRating,
            DiscoverOptions options
    ) {
        TmdbSeriesPageResponse response =
                tmdbClient.discoverSeries(
                        page,
                        genreIds,
                        yearFrom,
                        yearTo,
                        sort,
                        minRating,
                        maxRating,
                        options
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

    private List<MovieDetailsResponse> mapMoviePage(TmdbMoviePageResponse response) {
        if (response.results().isEmpty()) return List.of();
        TmdbGenreListResponse genres = tmdbClient.getMovieGenres();
        return response.results().stream()
                .map(movie -> tmdbMapper.toMovieDetailsResponse(movie, genres.genres()))
                .toList();
    }

    @Cacheable(cacheNames = "tmdbMovieCardCredits", sync = true)
    public CardCreditsResponse getMovieCardCredits(int tmdbId) {
        return tmdbMapper.toCardCreditsResponse(tmdbClient.getMovieCardDetails(tmdbId), false);
    }

    @Cacheable(cacheNames = "tmdbSeriesCardCredits", sync = true)
    public CardCreditsResponse getSeriesCardCredits(int tmdbId) {
        return tmdbMapper.toCardCreditsResponse(tmdbClient.getSeriesCardDetails(tmdbId), true);
    }

}
