package com.filmdiary.backend.catalog.tmdb.dto;

public record TmdbMovieResponse(
        int id,
        String title,
        String overview
) {
}