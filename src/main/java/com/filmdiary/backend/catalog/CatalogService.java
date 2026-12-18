package com.filmdiary.backend.catalog;

import com.filmdiary.backend.catalog.dto.CardCreditsResponse;
import com.filmdiary.backend.catalog.dto.CatalogPageResponse;
import com.filmdiary.backend.catalog.dto.GenreResponse;
import com.filmdiary.backend.catalog.dto.MovieCollectionResponse;
import com.filmdiary.backend.catalog.dto.MovieDetailsResponse;
import com.filmdiary.backend.catalog.dto.SeriesDetailsResponse;
import com.filmdiary.backend.catalog.dto.SeriesPageResponse;
import com.filmdiary.backend.catalog.dto.SeriesSeasonResponse;
import com.filmdiary.backend.catalog.dto.SimilarContentResponse;
import com.filmdiary.backend.catalog.exception.CatalogProviderResponseException;
import com.filmdiary.backend.catalog.tmdb.TmdbClient;
import com.filmdiary.backend.catalog.tmdb.TmdbMapper;
import com.filmdiary.backend.catalog.tmdb.dto.TmdbMoviePageResponse;
import com.filmdiary.backend.catalog.tmdb.dto.TmdbSeriesPageResponse;
import com.filmdiary.backend.catalog.tmdb.dto.TmdbSimilarContentResponse;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;

@Service
public class CatalogService {
    private static final int SIMILAR_CONTENT_LIMIT = 5;

    private final TmdbClient tmdbClient;
    private final TmdbMapper tmdbMapper;

    public CatalogService(TmdbClient tmdbClient, TmdbMapper tmdbMapper) {
        this.tmdbClient = tmdbClient;
        this.tmdbMapper = tmdbMapper;
    }

    public MovieDetailsResponse getMovieFromTmdb(int tmdbId) {
        return tmdbMapper.toMovieDetailsResponse(tmdbClient.getMovie(tmdbId));
    }

    @Cacheable(cacheNames = "tmdbSimilarMovies", sync = true)
    public List<SimilarContentResponse> getSimilarMovies(int tmdbId) {
        return similarPreview(tmdbClient.getSimilarMovies(tmdbId), tmdbId);
    }

    @Cacheable(cacheNames = "tmdbMovieCollections", sync = true)
    public MovieCollectionResponse getMovieCollection(int collectionId) {
        return tmdbMapper.toMovieCollectionResponse(tmdbClient.getMovieCollection(collectionId));
    }

    public CatalogPageResponse getPopularMovies(int page) {
        return mapMoviePage(tmdbClient.getPopularMovies(page));
    }

    public CatalogPageResponse searchMovies(String query, int page) {
        return mapMoviePage(tmdbClient.searchMovies(query, page));
    }

    public CatalogPageResponse discoverMovies(DiscoverRequest request) {
        return mapMoviePage(tmdbClient.discoverMovies(request));
    }

    public List<GenreResponse> getMovieGenres() {
        return requireResults(tmdbClient.getMovieGenres().genres()).stream()
                .filter(Objects::nonNull).map(tmdbMapper::toGenreResponse).toList();
    }

    @Cacheable(cacheNames = "tmdbMovieCardCredits", sync = true)
    public CardCreditsResponse getMovieCardCredits(int tmdbId) {
        return tmdbMapper.toCardCreditsResponse(tmdbClient.getMovieCardDetails(tmdbId), false);
    }

    public SeriesDetailsResponse getSeriesFromTmdb(int tmdbId) {
        return tmdbMapper.toSeriesDetailsResponse(tmdbClient.getSeries(tmdbId));
    }

    @Cacheable(cacheNames = "tmdbSimilarSeries", sync = true)
    public List<SimilarContentResponse> getSimilarSeries(int tmdbId) {
        return similarPreview(tmdbClient.getSimilarSeries(tmdbId), tmdbId);
    }

    @Cacheable(cacheNames = "tmdbSeriesSeasons", sync = true)
    public SeriesSeasonResponse getSeriesSeason(int tmdbId, int seasonNumber) {
        return tmdbMapper.toSeriesSeasonResponse(seasonNumber, tmdbClient.getSeriesSeason(tmdbId, seasonNumber));
    }

    public SeriesPageResponse getPopularSeries(int page) {
        return mapSeriesPage(tmdbClient.getPopularSeries(page));
    }

    public SeriesPageResponse searchSeries(String query, int page) {
        return mapSeriesPage(tmdbClient.searchSeries(query, page));
    }

    public SeriesPageResponse discoverSeries(DiscoverRequest request) {
        return mapSeriesPage(tmdbClient.discoverSeries(request));
    }

    public List<GenreResponse> getSeriesGenres() {
        return requireResults(tmdbClient.getSeriesGenres().genres()).stream()
                .filter(Objects::nonNull).map(tmdbMapper::toGenreResponse).toList();
    }

    @Cacheable(cacheNames = "tmdbSeriesCardCredits", sync = true)
    public CardCreditsResponse getSeriesCardCredits(int tmdbId) {
        return tmdbMapper.toCardCreditsResponse(tmdbClient.getSeriesCardDetails(tmdbId), true);
    }

    private CatalogPageResponse mapMoviePage(TmdbMoviePageResponse response) {
        var movies = requireResults(response.results());
        var genres = movies.isEmpty() ? List.<GenreResponse>of() : getMovieGenres();
        var items = movies.stream().filter(Objects::nonNull)
                .map(movie -> tmdbMapper.toMovieDetailsResponseWithGenres(movie, genres)).toList();
        return new CatalogPageResponse(response.page(), response.totalPages(), response.totalResults(), items);
    }

    private SeriesPageResponse mapSeriesPage(TmdbSeriesPageResponse response) {
        var series = requireResults(response.results());
        var genres = series.isEmpty() ? List.<GenreResponse>of() : getSeriesGenres();
        var items = series.stream().filter(Objects::nonNull)
                .map(item -> tmdbMapper.toSeriesDetailsResponse(item, genres)).toList();
        return new SeriesPageResponse(response.page(), response.totalPages(), response.totalResults(), items);
    }

    private List<SimilarContentResponse> similarPreview(
            TmdbSimilarContentResponse response, int currentId
    ) {
        var items = new LinkedHashMap<Integer, SimilarContentResponse>();
        for (var candidate : requireResults(response.results())) {
            if (candidate == null || candidate.id() == null || candidate.id() <= 0
                    || candidate.id() == currentId || Boolean.TRUE.equals(candidate.adult())
                    || candidate.title() == null || candidate.title().isBlank()) {
                continue;
            }
            items.computeIfAbsent(candidate.id(), id -> tmdbMapper.toSimilarContent(candidate));
            if (items.size() == SIMILAR_CONTENT_LIMIT) break;
        }
        return List.copyOf(items.values());
    }

    private static <T> List<T> requireResults(List<T> results) {
        if (results == null) {
            throw new CatalogProviderResponseException("Katalog sağlayıcısından geçersiz liste alındı.", null);
        }
        return results;
    }
}
