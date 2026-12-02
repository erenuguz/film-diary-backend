package com.filmdiary.backend.catalog;

import com.filmdiary.backend.catalog.dto.MovieDetailsResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.filmdiary.backend.catalog.dto.CatalogPageResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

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
}