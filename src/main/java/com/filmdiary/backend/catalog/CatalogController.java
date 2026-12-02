package com.filmdiary.backend.catalog;

import com.filmdiary.backend.catalog.dto.MovieDetailsResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}