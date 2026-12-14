package com.filmdiary.backend.catalog.dto;

import java.util.List;

public record SeriesDetailsResponse(
        int tmdbId,
        String title,
        String overview,
        String posterUrl,
        String originalTitle,
        String firstAirDate,
        Integer numberOfSeasons,
        Integer numberOfEpisodes,
        List<String> genres,
        Double tmdbRating,
        Integer tmdbVoteCount,
        String status,
        String lastAirDate,
        String backdropUrl,
        List<Season> seasons
) {
    public record Season(int number, String title) {}
}
