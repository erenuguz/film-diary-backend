package com.filmdiary.backend.catalog;

import com.filmdiary.backend.catalog.dto.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/catalog")
public class CatalogController {

    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/tmdb/movies/{tmdbId}")
    public MovieDetailsResponse getMovieFromTmdb(
            @PathVariable("tmdbId") int tmdbId
    ) {
        return catalogService.getMovieFromTmdb(tmdbId);
    }

    @GetMapping("/tmdb/movies/collections/{collectionId}")
    public MovieCollectionResponse getMovieCollection(@PathVariable("collectionId") int collectionId) {
        if (collectionId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Geçersiz koleksiyon numarası.");
        }
        return catalogService.getMovieCollection(collectionId);
    }

    @GetMapping("/tmdb/movies/popular")
    public CatalogPageResponse getPopularMovies(
            @RequestParam(name = "page", defaultValue = "1") int page
    ) {
        if (page < 1 || page > 500) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Sayfa numarası 1 ile 500 arasında olmalıdır."
            );
        }

        return catalogService.getPopularMovies(page);
    }

    @GetMapping("/tmdb/movies/search")
    public CatalogPageResponse searchMovies(
            @RequestParam String query,
            @RequestParam(defaultValue = "1") int page
    ) {
        if (query.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Arama metni boş olamaz."
            );
        }

        if (page < 1 || page > 500) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Sayfa numarası 1 ile 500 arasında olmalı."
            );
        }

        return catalogService.searchMovies(query.trim(), page);
    }

    @GetMapping("/tmdb/series/{tmdbId}")
    public SeriesDetailsResponse getSeriesFromTmdb(
            @PathVariable int tmdbId
    ) {
        return catalogService.getSeriesFromTmdb(tmdbId);
    }

    @GetMapping("/tmdb/series/{tmdbId}/seasons/{seasonNumber}")
    public SeriesSeasonResponse getSeriesSeason(
            @PathVariable("tmdbId") int tmdbId,
            @PathVariable("seasonNumber") int seasonNumber
    ) {
        if (tmdbId <= 0 || seasonNumber < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Geçersiz dizi veya sezon numarası.");
        }
        return catalogService.getSeriesSeason(tmdbId, seasonNumber);
    }

    @GetMapping("/tmdb/series/search")
    public SeriesPageResponse searchSeries(
            @RequestParam String query,
            @RequestParam(defaultValue = "1") int page
    ) {
        if (query.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Arama metni boş olamaz."
            );
        }

        if (page < 1 || page > 500) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Sayfa numarası 1 ile 500 arasında olmalı."
            );
        }

        return catalogService.searchSeries(query.trim(), page);
    }

    @GetMapping("/tmdb/series/popular")
    public SeriesPageResponse getPopularSeries(
            @RequestParam(defaultValue = "1") int page
    ) {
        if (page < 1 || page > 500) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Sayfa numarası 1 ile 500 arasında olmalı."
            );
        }

        return catalogService.getPopularSeries(page);
    }

    @GetMapping("/tmdb/movies/genres")
    public List<GenreResponse> getMovieGenres() {
        return catalogService.getMovieGenres();
    }

    @GetMapping("/tmdb/series/genres")
    public List<GenreResponse> getSeriesGenres() {
        return catalogService.getSeriesGenres();
    }

    private void validateYearRange(Integer yearFrom, Integer yearTo) {
        if ((yearFrom != null && (yearFrom < 1 || yearFrom > 9999))
                || (yearTo != null && (yearTo < 1 || yearTo > 9999))) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Yıl 1 ile 9999 arasında olmalıdır."
            );
        }

        if (yearFrom != null && yearTo != null && yearFrom > yearTo) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Başlangıç yılı bitiş yılından büyük olamaz."
            );
        }
    }

    private CatalogSort parseSort(String sort) {
        return switch (sort) {
            case "popular" -> CatalogSort.POPULAR;
            case "rating" -> CatalogSort.RATING;
            case "newest" -> CatalogSort.NEWEST;
            case "votes" -> CatalogSort.MOST_VOTED;
            default -> throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Geçersiz sıralama seçeneği."
            );
        };
    }

    private void validateRatingRange(
            Double minRating,
            Double maxRating
    ) {
        if ((minRating != null
                && (!Double.isFinite(minRating)
                || minRating < 0 || minRating > 10))
                || (maxRating != null
                && (!Double.isFinite(maxRating)
                || maxRating < 0 || maxRating > 10))) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Puan 0 ile 10 arasında olmalıdır."
            );
        }

        if (minRating != null
                && maxRating != null
                && minRating > maxRating) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "En düşük puan en yüksek puandan büyük olamaz."
            );
        }
    }

    @GetMapping("/tmdb/movies/discover")
    public CatalogPageResponse discoverMovies(
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "genreIds", required = false)
            List<Integer> genreIds,
            @RequestParam(name = "yearFrom", required = false)
            Integer yearFrom,
            @RequestParam(name = "yearTo", required = false)
            Integer yearTo,
            @RequestParam(name = "sort", defaultValue = "popular")
            String sort,
            @RequestParam(name = "minRating", required = false)
            Double minRating,
            @RequestParam(name = "maxRating", required = false)
            Double maxRating,
            @RequestParam(name = "duration", defaultValue = "all") String duration,
            @RequestParam(name = "originalLanguage", defaultValue = "") String originalLanguage,
            @RequestParam(name = "providerIds", required = false) List<Integer> providerIds
    ) {
        if (page < 1 || page > 500) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Sayfa 1 ile 500 arasında olmalıdır."
            );
        }

        List<Integer> selectedGenres =
                genreIds == null ? List.of() : genreIds;

        if (selectedGenres.stream().anyMatch(id -> id <= 0)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Tür kimlikleri pozitif olmalıdır."
            );
        }

        validateYearRange(yearFrom, yearTo);
        validateRatingRange(minRating, maxRating);

        return catalogService.discoverMovies(
                page,
                selectedGenres,
                yearFrom,
                yearTo,
                parseSort(sort),
                minRating,
                maxRating,
                new DiscoverOptions(duration, originalLanguage, providerIds)
        );
    }

    @GetMapping("/tmdb/series/discover")
    public SeriesPageResponse discoverSeries(
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "genreIds", required = false)
            List<Integer> genreIds,
            @RequestParam(name = "yearFrom", required = false)
            Integer yearFrom,
            @RequestParam(name = "yearTo", required = false)
            Integer yearTo,
            @RequestParam(name = "sort", defaultValue = "popular")
            String sort,
            @RequestParam(name = "minRating", required = false)
            Double minRating,
            @RequestParam(name = "maxRating", required = false)
            Double maxRating,
            @RequestParam(name = "duration", defaultValue = "all") String duration,
            @RequestParam(name = "originalLanguage", defaultValue = "") String originalLanguage,
            @RequestParam(name = "providerIds", required = false) List<Integer> providerIds
    ) {
        if (page < 1 || page > 500) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Sayfa 1 ile 500 arasında olmalıdır."
            );
        }

        List<Integer> selectedGenres =
                genreIds == null ? List.of() : genreIds;

        if (selectedGenres.stream().anyMatch(id -> id <= 0)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Tür kimlikleri pozitif olmalıdır."
            );
        }

        validateYearRange(yearFrom, yearTo);
        validateRatingRange(minRating, maxRating);

        return catalogService.discoverSeries(
                page,
                selectedGenres,
                yearFrom,
                yearTo,
                parseSort(sort),
                minRating,
                maxRating,
                new DiscoverOptions(duration, originalLanguage, providerIds)
        );
    }

    @GetMapping("/tmdb/movies/{tmdbId}/credits")
    public CardCreditsResponse getMovieCardCredits(@PathVariable int tmdbId) {
        return catalogService.getMovieCardCredits(tmdbId);
    }

    @GetMapping("/tmdb/series/{tmdbId}/credits")
    public CardCreditsResponse getSeriesCardCredits(@PathVariable int tmdbId) {
        return catalogService.getSeriesCardCredits(tmdbId);
    }
}
