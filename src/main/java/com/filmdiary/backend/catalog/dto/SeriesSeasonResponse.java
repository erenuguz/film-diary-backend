package com.filmdiary.backend.catalog.dto;

import java.util.List;

public record SeriesSeasonResponse(int seasonNumber, List<Episode> episodes) {
    public record Episode(
            int id,
            int number,
            String title,
            String airDate,
            Integer runtime,
            String stillUrl
    ) {}
}
