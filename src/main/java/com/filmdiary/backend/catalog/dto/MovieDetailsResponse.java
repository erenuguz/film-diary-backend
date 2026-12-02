package com.filmdiary.backend.catalog.dto;

public record MovieDetailsResponse(
        int tmdbId,
        String title,
        String overview
) {
}