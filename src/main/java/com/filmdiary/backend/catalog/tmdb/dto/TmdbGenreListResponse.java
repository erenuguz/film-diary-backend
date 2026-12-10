package com.filmdiary.backend.catalog.tmdb.dto;

import java.util.List;

public record TmdbGenreListResponse(
        List<TmdbGenreResponse> genres
) {
}