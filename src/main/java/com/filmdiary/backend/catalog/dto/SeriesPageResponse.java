package com.filmdiary.backend.catalog.dto;

import java.util.List;

public record SeriesPageResponse(
        int page,
        int totalPages,
        int totalResults,
        List<SeriesDetailsResponse> items
) {
}