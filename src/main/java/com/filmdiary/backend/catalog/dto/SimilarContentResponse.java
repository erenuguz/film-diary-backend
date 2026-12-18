package com.filmdiary.backend.catalog.dto;

public record SimilarContentResponse(
        int id,
        String title,
        String premiereDate,
        String backdropUrl,
        String posterUrl,
        Double rating
) {
}
