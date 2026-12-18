package com.filmdiary.backend.catalog.tmdb;

import com.filmdiary.backend.catalog.CatalogSort;
import com.filmdiary.backend.catalog.DiscoverOptions;
import com.filmdiary.backend.catalog.DiscoverRequest;
import com.filmdiary.backend.catalog.exception.CatalogItemNotFoundException;
import com.filmdiary.backend.catalog.exception.CatalogProviderResponseException;
import com.filmdiary.backend.catalog.exception.CatalogProviderUnavailableException;
import com.filmdiary.backend.catalog.tmdb.dto.TmdbCardDetailsResponse;
import com.filmdiary.backend.catalog.tmdb.dto.TmdbCollectionResponse;
import com.filmdiary.backend.catalog.tmdb.dto.TmdbGenreListResponse;
import com.filmdiary.backend.catalog.tmdb.dto.TmdbMoviePageResponse;
import com.filmdiary.backend.catalog.tmdb.dto.TmdbMovieResponse;
import com.filmdiary.backend.catalog.tmdb.dto.TmdbSeasonResponse;
import com.filmdiary.backend.catalog.tmdb.dto.TmdbSeriesPageResponse;
import com.filmdiary.backend.catalog.tmdb.dto.TmdbSeriesResponse;
import com.filmdiary.backend.catalog.tmdb.dto.TmdbSimilarContentResponse;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.util.UriBuilder;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Component
public class TmdbClient {
    private static final String LANGUAGE = "tr-TR";
    private static final String UNAVAILABLE = "Katalog sağlayıcısına şu anda ulaşılamıyor.";
    private static final String INVALID_RESPONSE = "Katalog sağlayıcısından geçersiz yanıt alındı.";

    private final RestClient restClient;

    public TmdbClient(@Qualifier("tmdbRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public TmdbMovieResponse getMovie(int movieId) {
        return get(builder -> localized(builder, "/movie/{id}").build(movieId),
                TmdbMovieResponse.class, "Film bulunamadı.");
    }

    public TmdbSimilarContentResponse getSimilarMovies(int movieId) {
        return get(builder -> page(builder, "/movie/{id}/similar", 1).build(movieId),
                TmdbSimilarContentResponse.class, "Film bulunamadı.");
    }

    public TmdbCollectionResponse getMovieCollection(int collectionId) {
        return get(builder -> localized(builder, "/collection/{id}").build(collectionId),
                TmdbCollectionResponse.class, "Film serisi bulunamadı.");
    }

    public TmdbMoviePageResponse getPopularMovies(int page) {
        return get(builder -> page(builder, "/movie/popular", page).build(), TmdbMoviePageResponse.class);
    }

    public TmdbMoviePageResponse searchMovies(String query, int page) {
        return get(builder -> search(builder, "/search/movie", query, page), TmdbMoviePageResponse.class);
    }

    @Cacheable(cacheNames = "tmdbSeriesDetails", sync = true)
    public TmdbSeriesResponse getSeries(int seriesId) {
        return get(builder -> localized(builder, "/tv/{id}").build(seriesId),
                TmdbSeriesResponse.class, "Dizi bulunamadı.");
    }

    public TmdbSimilarContentResponse getSimilarSeries(int seriesId) {
        return get(builder -> page(builder, "/tv/{id}/similar", 1).build(seriesId),
                TmdbSimilarContentResponse.class, "Dizi bulunamadı.");
    }

    public TmdbSeasonResponse getSeriesSeason(int seriesId, int seasonNumber) {
        return get(builder -> localized(builder, "/tv/{id}/season/{season}").build(seriesId, seasonNumber),
                TmdbSeasonResponse.class, "Dizi sezonu bulunamadı.");
    }

    public TmdbSeriesPageResponse searchSeries(String query, int page) {
        return get(builder -> search(builder, "/search/tv", query, page), TmdbSeriesPageResponse.class);
    }

    public TmdbSeriesPageResponse getPopularSeries(int page) {
        return get(builder -> page(builder, "/tv/popular", page).build(), TmdbSeriesPageResponse.class);
    }

    @Cacheable(cacheNames = "tmdbMovieGenres", sync = true)
    public TmdbGenreListResponse getMovieGenres() {
        return get(builder -> localized(builder, "/genre/movie/list").build(), TmdbGenreListResponse.class);
    }

    @Cacheable(cacheNames = "tmdbSeriesGenres", sync = true)
    public TmdbGenreListResponse getSeriesGenres() {
        return get(builder -> localized(builder, "/genre/tv/list").build(), TmdbGenreListResponse.class);
    }

    public TmdbMoviePageResponse discoverMovies(DiscoverRequest request) {
        if (request.sort() == CatalogSort.POPULAR_WEEK) {
            var response = get(builder -> localized(builder, "/trending/movie/week").build(),
                    TmdbMoviePageResponse.class);
            var results = weeklyResults(response.results(), TmdbMovieResponse::adult);
            return new TmdbMoviePageResponse(1, results, 1, results.size());
        }
        return get(builder -> discover(builder, "/discover/movie", "primary_release_date", request),
                TmdbMoviePageResponse.class);
    }

    public TmdbSeriesPageResponse discoverSeries(DiscoverRequest request) {
        if (request.sort() == CatalogSort.POPULAR_WEEK) {
            var response = get(builder -> localized(builder, "/trending/tv/week").build(),
                    TmdbSeriesPageResponse.class);
            var results = weeklyResults(response.results(), TmdbSeriesResponse::adult);
            return new TmdbSeriesPageResponse(1, results, 1, results.size());
        }
        return get(builder -> discover(builder, "/discover/tv", "first_air_date", request),
                TmdbSeriesPageResponse.class);
    }

    private static <T> List<T> weeklyResults(List<T> results, Predicate<T> isAdult) {
        if (results == null) throw new CatalogProviderResponseException(INVALID_RESPONSE, null);
        return results.stream().filter(Objects::nonNull).filter(isAdult.negate()).toList();
    }

    public TmdbCardDetailsResponse getMovieCardDetails(int tmdbId) {
        return getCardDetails("/movie/{id}", tmdbId);
    }

    public TmdbCardDetailsResponse getSeriesCardDetails(int tmdbId) {
        return getCardDetails("/tv/{id}", tmdbId);
    }

    private TmdbCardDetailsResponse getCardDetails(String path, int tmdbId) {
        return get(builder -> localized(builder, path)
                        .queryParam("append_to_response", "credits,watch/providers")
                        .build(tmdbId),
                TmdbCardDetailsResponse.class, "İçerik bulunamadı.");
    }

    private <T> T get(Function<UriBuilder, URI> uri, Class<T> type) {
        return get(uri, type, null);
    }

    private <T> T get(Function<UriBuilder, URI> uri, Class<T> type, String notFound) {
        try {
            T response = restClient.get().uri(uri).retrieve().body(type);
            if (response == null) throw new CatalogProviderResponseException(INVALID_RESPONSE, null);
            return response;
        } catch (RestClientResponseException exception) {
            int status = exception.getStatusCode().value();
            if (status == 404 && notFound != null) throw new CatalogItemNotFoundException(notFound);
            if (status == 429 || status >= 500) throw new CatalogProviderUnavailableException(UNAVAILABLE, exception);
            throw new CatalogProviderResponseException(INVALID_RESPONSE, exception);
        } catch (ResourceAccessException exception) {
            throw new CatalogProviderUnavailableException(UNAVAILABLE, exception);
        } catch (RestClientException exception) {
            throw new CatalogProviderResponseException(INVALID_RESPONSE, exception);
        }
    }

    private static UriBuilder localized(UriBuilder builder, String path) {
        return builder.path(path).queryParam("language", LANGUAGE);
    }

    private static UriBuilder page(UriBuilder builder, String path, int page) {
        return localized(builder, path).queryParam("page", page);
    }

    private static URI search(UriBuilder builder, String path, String query, int page) {
        return page(builder, path, page)
                .queryParam("include_adult", false)
                .queryParam("query", "{query}")
                .build(query);
    }

    private static URI discover(UriBuilder builder, String path, String dateField, DiscoverRequest request) {
        page(builder, path, request.page())
                .queryParam("sort_by", toTmdbSort(request.sort(), dateField))
                .queryParam("include_adult", false);

        if (!request.genreIds().isEmpty()) builder.queryParam("with_genres", join(request.genreIds(), ","));
        if (request.yearFrom() != null) builder.queryParam(dateField + ".gte", LocalDate.of(request.yearFrom(), 1, 1));
        if (request.yearTo() != null) builder.queryParam(dateField + ".lte", LocalDate.of(request.yearTo(), 12, 31));
        if (request.minRating() != null) builder.queryParam("vote_average.gte", request.minRating());
        if (request.maxRating() != null) builder.queryParam("vote_average.lte", request.maxRating());

        applyDiscoverOptions(builder, request.options());
        return builder.build();
    }

    private static String toTmdbSort(CatalogSort sort, String dateField) {
        return switch (sort) {
            case POPULAR -> "popularity.desc";
            case RATING -> "vote_average.desc";
            case LOWEST_RATING -> "vote_average.asc";
            case NEWEST -> dateField + ".desc";
            case OLDEST -> dateField + ".asc";
            case MOST_VOTED -> "vote_count.desc";
            case POPULAR_WEEK -> throw new IllegalArgumentException("Haftalık trendler keşfet sıralaması değildir.");
        };
    }

    private static void applyDiscoverOptions(UriBuilder builder, DiscoverOptions options) {
        switch (options.duration()) {
            case "under60" -> builder.queryParam("with_runtime.gte", 1).queryParam("with_runtime.lte", 60);
            case "short" -> builder.queryParam("with_runtime.gte", 61).queryParam("with_runtime.lte", 90);
            case "medium" -> builder.queryParam("with_runtime.gte", 91).queryParam("with_runtime.lte", 120);
            case "long" -> builder.queryParam("with_runtime.gte", 121);
            default -> {
            }
        }
        if (!options.originalLanguage().isEmpty()) {
            builder.queryParam("with_original_language", options.originalLanguage());
        }
        if (!options.providerIds().isEmpty()) {
            builder.queryParam("watch_region", "TR")
                    .queryParam("with_watch_providers", join(options.providerIds(), "|"))
                    .queryParam("with_watch_monetization_types", "flatrate");
        }
    }

    private static String join(List<Integer> ids, String delimiter) {
        return ids.stream().map(String::valueOf).collect(Collectors.joining(delimiter));
    }
}
