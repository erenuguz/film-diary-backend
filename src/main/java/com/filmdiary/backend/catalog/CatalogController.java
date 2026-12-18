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

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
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
        validateId(tmdbId);
        return catalogService.getMovieFromTmdb(tmdbId);
    }

    @GetMapping("/tmdb/movies/{tmdbId}/similar")
    public List<SimilarContentResponse> getSimilarMovies(@PathVariable("tmdbId") int tmdbId) {
        validateId(tmdbId);
        return catalogService.getSimilarMovies(tmdbId);
    }

    @GetMapping("/tmdb/movies/collections/{collectionId}")
    public MovieCollectionResponse getMovieCollection(@PathVariable("collectionId") int collectionId) {
        validateId(collectionId);
        return catalogService.getMovieCollection(collectionId);
    }

    @GetMapping("/tmdb/movies/popular")
    public CatalogPageResponse getPopularMovies(
            @RequestParam(name = "page", defaultValue = "1") int page
    ) {
        validatePage(page);

        return catalogService.getPopularMovies(page);
    }

    @GetMapping("/tmdb/movies/search")
    public CatalogPageResponse searchMovies(
            @RequestParam String query,
            @RequestParam(defaultValue = "1") int page
    ) {
        validatePage(page);
        return catalogService.searchMovies(validateQuery(query), page);
    }

    @GetMapping("/tmdb/series/{tmdbId}")
    public SeriesDetailsResponse getSeriesFromTmdb(
            @PathVariable int tmdbId
    ) {
        validateId(tmdbId);
        return catalogService.getSeriesFromTmdb(tmdbId);
    }

    @GetMapping("/tmdb/series/{tmdbId}/similar")
    public List<SimilarContentResponse> getSimilarSeries(@PathVariable("tmdbId") int tmdbId) {
        validateId(tmdbId);
        return catalogService.getSimilarSeries(tmdbId);
    }

    @GetMapping("/tmdb/series/{tmdbId}/seasons/{seasonNumber}")
    public SeriesSeasonResponse getSeriesSeason(
            @PathVariable("tmdbId") int tmdbId,
            @PathVariable("seasonNumber") int seasonNumber
    ) {
        validateId(tmdbId);
        if (seasonNumber < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Geçersiz dizi veya sezon numarası.");
        }
        return catalogService.getSeriesSeason(tmdbId, seasonNumber);
    }

    @GetMapping("/tmdb/series/search")
    public SeriesPageResponse searchSeries(
            @RequestParam String query,
            @RequestParam(defaultValue = "1") int page
    ) {
        validatePage(page);
        return catalogService.searchSeries(validateQuery(query), page);
    }

    @GetMapping("/tmdb/series/popular")
    public SeriesPageResponse getPopularSeries(
            @RequestParam(defaultValue = "1") int page
    ) {
        validatePage(page);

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
        return catalogService.discoverMovies(discoverRequest(
                page, genreIds, yearFrom, yearTo, sort, minRating, maxRating,
                duration, originalLanguage, providerIds
        ));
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
        return catalogService.discoverSeries(discoverRequest(
                page, genreIds, yearFrom, yearTo, sort, minRating, maxRating,
                duration, originalLanguage, providerIds
        ));
    }

    @GetMapping("/tmdb/movies/{tmdbId}/credits")
    public CardCreditsResponse getMovieCardCredits(@PathVariable int tmdbId) {
        validateId(tmdbId);
        return catalogService.getMovieCardCredits(tmdbId);
    }

    @GetMapping("/tmdb/series/{tmdbId}/credits")
    public CardCreditsResponse getSeriesCardCredits(@PathVariable int tmdbId) {
        validateId(tmdbId);
        return catalogService.getSeriesCardCredits(tmdbId);
    }

    private static DiscoverRequest discoverRequest(
            int page, List<Integer> genreIds, Integer yearFrom, Integer yearTo,
            String sort, Double minRating, Double maxRating,
            String duration, String originalLanguage, List<Integer> providerIds
    ) {
        validatePage(page);
        validateYearRange(yearFrom, yearTo);
        validateRatingRange(minRating, maxRating);

        List<Integer> genres = genreIds == null ? List.of() : genreIds;
        if (genres.size() > 20 || genres.stream().anyMatch(id -> id == null || id <= 0)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Geçersiz tür kimlikleri.");
        }

        CatalogSort selectedSort = parseSort(sort);
        var options = new DiscoverOptions(duration, originalLanguage, providerIds);
        if (selectedSort == CatalogSort.POPULAR_WEEK && (page != 1 || !genres.isEmpty()
                || yearFrom != null || yearTo != null || minRating != null || maxRating != null
                || !options.duration().equals("all") || !options.originalLanguage().isEmpty()
                || !options.providerIds().isEmpty())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Haftalık trendler yalnızca filtresiz ilk sayfada kullanılabilir.");
        }

        return new DiscoverRequest(page, List.copyOf(genres), yearFrom, yearTo, selectedSort,
                minRating, maxRating, options);
    }

    private static void validateId(int id) {
        if (id <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "İçerik kimliği pozitif olmalıdır.");
        }
    }

    private static void validatePage(int page) {
        if (page < 1 || page > 500) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Sayfa 1 ile 500 arasında olmalıdır.");
        }
    }

    private static String validateQuery(String query) {
        String value = query.trim();
        if (value.isEmpty() || value.length() > 150) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Arama metni 1 ile 150 karakter arasında olmalıdır.");
        }
        return value;
    }

    private static void validateYearRange(Integer yearFrom, Integer yearTo) {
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

    private static CatalogSort parseSort(String sort) {
        return switch (sort) {
            case "popular" -> CatalogSort.POPULAR;
            case "popular-week" -> CatalogSort.POPULAR_WEEK;
            case "rating" -> CatalogSort.RATING;
            case "rating-asc" -> CatalogSort.LOWEST_RATING;
            case "newest" -> CatalogSort.NEWEST;
            case "oldest" -> CatalogSort.OLDEST;
            case "votes" -> CatalogSort.MOST_VOTED;
            default -> throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Geçersiz sıralama seçeneği."
            );
        };
    }

    private static void validateRatingRange(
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

}
