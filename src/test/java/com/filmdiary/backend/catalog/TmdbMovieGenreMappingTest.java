package com.filmdiary.backend.catalog;

import com.filmdiary.backend.catalog.dto.GenreResponse;
import com.filmdiary.backend.catalog.tmdb.TmdbMapper;
import com.filmdiary.backend.catalog.tmdb.dto.TmdbMovieResponse;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TmdbMovieGenreMappingTest {
    @Test
    void resolvesListGenreIdsWithoutRequestingEveryMovieDetail() {
        TmdbMovieResponse movie = new TmdbMovieResponse(
                11, "Film", "", null, "Film", "2020-01-01", null,
                null, 8.0, 100, null, List.of(35), null, false
        );
        var mapped = new TmdbMapper().toMovieDetailsResponseWithGenres(movie, List.of(
                new GenreResponse(18, "Dram"), new GenreResponse(35, "Komedi")
        ));
        assertEquals(List.of("Komedi"), mapped.genres());
        assertEquals(11, mapped.tmdbId());
    }
}
