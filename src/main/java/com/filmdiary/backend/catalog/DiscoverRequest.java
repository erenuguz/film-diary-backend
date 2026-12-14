package com.filmdiary.backend.catalog;

import java.util.List;

public record DiscoverRequest(
        int page,
        List<Integer> genreIds,
        Integer yearFrom,
        Integer yearTo,
        CatalogSort sort,
        Double minRating,
        Double maxRating,
        DiscoverOptions options
) {
}
