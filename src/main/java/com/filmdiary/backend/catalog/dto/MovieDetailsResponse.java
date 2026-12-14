package com.filmdiary.backend.catalog.dto;

import java.util.List;

public record MovieDetailsResponse(
        int tmdbId,
        String title,
        String overview,
        String posterUrl,
        String originalTitle,
        String releaseDate,
        Integer runtime,
        List<String> genres,
        Double tmdbRating,
        Integer tmdbVoteCount,
        String backdropUrl,
        Integer collectionId
) {
}
