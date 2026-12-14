package com.filmdiary.backend.catalog.tmdb;

import com.filmdiary.backend.catalog.tmdb.dto.*;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import com.filmdiary.backend.catalog.exception.CatalogItemNotFoundException;
import com.filmdiary.backend.catalog.exception.CatalogProviderUnavailableException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.cache.annotation.Cacheable;
import com.filmdiary.backend.catalog.CatalogSort;
import com.filmdiary.backend.catalog.DiscoverOptions;
import org.springframework.web.util.UriBuilder;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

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

    public TmdbCollectionResponse getMovieCollection(int collectionId) {
        try {
            TmdbCollectionResponse collection = restClient.get()
                    .uri("/collection/{id}?language=tr-TR", collectionId)
                    .retrieve()
                    .onStatus(status -> status.value() == 404, (request, response) -> {
                        throw new CatalogItemNotFoundException("Film serisi bulunamadı.");
                    })
                    .body(TmdbCollectionResponse.class);

            if (collection == null) {
                throw new IllegalStateException("TMDB boş koleksiyon yanıtı döndürdü.");
            }

            return collection;
        } catch (ResourceAccessException exception) {
            throw new CatalogProviderUnavailableException(
                    "Film serisi bilgileri şu anda alınamıyor.", exception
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

    public TmdbMoviePageResponse searchMovies(String query, int page) {
        try {
            TmdbMoviePageResponse response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/search/movie")
                            .queryParam("query", query)
                            .queryParam("language", "tr-TR")
                            .queryParam("page", page)
                            .build())
                    .retrieve()
                    .body(TmdbMoviePageResponse.class);

            if (response == null) {
                throw new IllegalStateException("TMDB boş yanıt döndürdü.");
            }

            return response;
        } catch (ResourceAccessException exception) {
            throw new CatalogProviderUnavailableException(
                    "Film bilgisi sağlayıcısına şu anda ulaşılamıyor.",
                    exception
            );
        }
    }

    @Cacheable(
            cacheNames = "tmdbSeriesDetails",
            key = "#p0",
            sync = true
    )
    public TmdbSeriesResponse getSeries(int seriesId) {
        try {
            TmdbSeriesResponse series = restClient.get()
                    .uri("/tv/{id}?language=tr-TR", seriesId)
                    .retrieve()
                    .onStatus(status -> status.value() == 404,
                            (request, response) -> {
                                throw new CatalogItemNotFoundException(
                                        "TMDB kimliği " + seriesId
                                                + " olan dizi bulunamadı."
                                );
                            })
                    .body(TmdbSeriesResponse.class);

            if (series == null) {
                throw new IllegalStateException("TMDB boş yanıt döndürdü.");
            }

            return series;
        } catch (ResourceAccessException exception) {
            throw new CatalogProviderUnavailableException(
                    "Dizi bilgisi sağlayıcısına şu anda ulaşılamıyor.",
                    exception
            );
        }
    }

    public TmdbSeasonResponse getSeriesSeason(int seriesId, int seasonNumber) {
        try {
            TmdbSeasonResponse season = restClient.get()
                    .uri("/tv/{id}/season/{seasonNumber}?language=tr-TR", seriesId, seasonNumber)
                    .retrieve()
                    .onStatus(status -> status.value() == 404, (request, response) -> {
                        throw new CatalogItemNotFoundException("Dizi sezonu bulunamadı.");
                    })
                    .body(TmdbSeasonResponse.class);

            if (season == null) {
                throw new IllegalStateException("TMDB boş sezon yanıtı döndürdü.");
            }

            return season;
        } catch (ResourceAccessException exception) {
            throw new CatalogProviderUnavailableException(
                    "Sezon bilgileri şu anda alınamıyor.", exception
            );
        }
    }

    public TmdbSeriesPageResponse searchSeries(String query, int page) {
        try {
            TmdbSeriesPageResponse response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/search/tv")
                            .queryParam("query", query)
                            .queryParam("language", "tr-TR")
                            .queryParam("page", page)
                            .build())
                    .retrieve()
                    .body(TmdbSeriesPageResponse.class);

            if (response == null) {
                throw new IllegalStateException("TMDB boş yanıt döndürdü.");
            }

            return response;
        } catch (ResourceAccessException exception) {
            throw new CatalogProviderUnavailableException(
                    "Dizi bilgisi sağlayıcısına şu anda ulaşılamıyor.",
                    exception
            );
        }
    }

    public TmdbSeriesPageResponse getPopularSeries(int page) {
        try {
            TmdbSeriesPageResponse response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/tv/popular")
                            .queryParam("language", "tr-TR")
                            .queryParam("page", page)
                            .build())
                    .retrieve()
                    .body(TmdbSeriesPageResponse.class);

            if (response == null) {
                throw new IllegalStateException("TMDB boş yanıt döndürdü.");
            }

            return response;
        } catch (ResourceAccessException exception) {
            throw new CatalogProviderUnavailableException(
                    "Dizi bilgisi sağlayıcısına şu anda ulaşılamıyor.",
                    exception
            );
        }
    }

    @Cacheable(cacheNames = "tmdbMovieGenres", sync = true)
    public TmdbGenreListResponse getMovieGenres() {
        return getGenres("/genre/movie/list");
    }

    public TmdbGenreListResponse getSeriesGenres() {
        return getGenres("/genre/tv/list");
    }

    private TmdbGenreListResponse getGenres(String path) {
        try {
            TmdbGenreListResponse response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path(path)
                            .queryParam("language", "tr-TR")
                            .build())
                    .retrieve()
                    .body(TmdbGenreListResponse.class);

            if (response == null) {
                throw new IllegalStateException(
                        "TMDB boş tür yanıtı döndürdü."
                );
            }

            return response;
        } catch (ResourceAccessException exception) {
            throw new CatalogProviderUnavailableException(
                    "Tür bilgileri şu anda alınamıyor.",
                    exception
            );
        }
    }

    private String toTmdbSort(
            CatalogSort sort,
            String newestSort
    ) {
        return switch (sort) {
            case POPULAR -> "popularity.desc";
            case RATING -> "vote_average.desc";
            case NEWEST -> newestSort;
            case MOST_VOTED -> "vote_count.desc";
        };
    }

    public TmdbMoviePageResponse discoverMovies(
            int page,
            List<Integer> genreIds,
            Integer yearFrom,
            Integer yearTo,
            CatalogSort sort,
            Double minRating,
            Double maxRating,
            DiscoverOptions options
    ) {
        String genres = genreIds.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));

        try {
            TmdbMoviePageResponse response = restClient.get()
                    .uri(builder -> {
                        builder.path("/discover/movie")
                                .queryParam("language", "tr-TR")
                                .queryParam("page", page)
                                .queryParam(
                                        "sort_by",
                                        toTmdbSort(sort, "primary_release_date.desc")
                                )
                                .queryParam("include_adult", false);

                        if (!genres.isEmpty()) {
                            builder.queryParam("with_genres", genres);
                        }

                        if (yearFrom != null) {
                            builder.queryParam(
                                    "primary_release_date.gte",
                                    LocalDate.of(yearFrom, 1, 1).toString()
                            );
                        }

                        if (yearTo != null) {
                            builder.queryParam(
                                    "primary_release_date.lte",
                                    LocalDate.of(yearTo, 12, 31).toString()
                            );
                        }

                        if (minRating != null) {
                            builder.queryParam("vote_average.gte", minRating);
                        }

                        if (maxRating != null) {
                            builder.queryParam("vote_average.lte", maxRating);
                        }

                        applyDiscoverOptions(builder, options);
                        return builder.build();
                    })
                    .retrieve()
                    .body(TmdbMoviePageResponse.class);

            if (response == null) {
                throw new IllegalStateException(
                        "TMDB boş film listesi döndürdü."
                );
            }

            return response;
        } catch (ResourceAccessException exception) {
            throw new CatalogProviderUnavailableException(
                    "Film bilgisi sağlayıcısına şu anda ulaşılamıyor.",
                    exception
            );
        }
    }

    public TmdbSeriesPageResponse discoverSeries(
            int page,
            List<Integer> genreIds,
            Integer yearFrom,
            Integer yearTo,
            CatalogSort sort,
            Double minRating,
            Double maxRating,
            DiscoverOptions options
    ) {
        String genres = genreIds.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(","));

        try {
            TmdbSeriesPageResponse response = restClient.get()
                    .uri(builder -> {
                        builder.path("/discover/tv")
                                .queryParam("language", "tr-TR")
                                .queryParam("page", page)
                                .queryParam(
                                        "sort_by",
                                        toTmdbSort(sort, "first_air_date.desc")
                                )
                                .queryParam("include_adult", false);

                        if (!genres.isEmpty()) {
                            builder.queryParam("with_genres", genres);
                        }

                        if (yearFrom != null) {
                            builder.queryParam(
                                    "first_air_date.gte",
                                    LocalDate.of(yearFrom, 1, 1).toString()
                            );
                        }

                        if (yearTo != null) {
                            builder.queryParam(
                                    "first_air_date.lte",
                                    LocalDate.of(yearTo, 12, 31).toString()
                            );
                        }

                        if (minRating != null) {
                            builder.queryParam("vote_average.gte", minRating);
                        }

                        if (maxRating != null) {
                            builder.queryParam("vote_average.lte", maxRating);
                        }

                        applyDiscoverOptions(builder, options);
                        return builder.build();
                    })
                    .retrieve()
                    .body(TmdbSeriesPageResponse.class);

            if (response == null) {
                throw new IllegalStateException(
                        "TMDB boş dizi listesi döndürdü."
                );
            }

            return response;
        } catch (ResourceAccessException exception) {
            throw new CatalogProviderUnavailableException(
                    "Dizi bilgisi sağlayıcısına şu anda ulaşılamıyor.",
                    exception
            );
        }
    }

    private void applyDiscoverOptions(UriBuilder builder, DiscoverOptions options) {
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
            String providers = options.providerIds().stream()
                    .map(String::valueOf).collect(Collectors.joining("|"));
            builder.queryParam("watch_region", "TR")
                    .queryParam("with_watch_providers", providers)
                    .queryParam("with_watch_monetization_types", "flatrate");
        }
    }

    public TmdbCardDetailsResponse getMovieCardDetails(int tmdbId) {
        return getCardDetails("/movie/{id}", tmdbId);
    }

    public TmdbCardDetailsResponse getSeriesCardDetails(int tmdbId) {
        return getCardDetails("/tv/{id}", tmdbId);
    }

    private TmdbCardDetailsResponse getCardDetails(String path, int tmdbId) {
        try {
            TmdbCardDetailsResponse details = restClient.get()
                    .uri(path + "?language=tr-TR&append_to_response=credits,watch/providers", tmdbId)
                    .retrieve()
                    .onStatus(status -> status.value() == 404, (request, response) -> {
                        throw new CatalogItemNotFoundException("İçerik bulunamadı.");
                    })
                    .body(TmdbCardDetailsResponse.class);

            if (details == null) {
                throw new IllegalStateException("TMDB boş kart detayı döndürdü.");
            }

            return details;
        } catch (ResourceAccessException exception) {
            throw new CatalogProviderUnavailableException(
                    "Oyuncu bilgileri şu anda alınamıyor.",
                    exception
            );
        }
    }

}
