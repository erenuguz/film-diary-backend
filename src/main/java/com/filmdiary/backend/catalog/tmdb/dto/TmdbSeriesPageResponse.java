package com.filmdiary.backend.catalog.tmdb.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record TmdbSeriesPageResponse(
        int page,
        List<TmdbSeriesResponse> results,

        @JsonProperty("total_pages")
        int totalPages,

        @JsonProperty("total_results")
        int totalResults
) {
}