package com.filmdiary.backend.catalog;

import com.filmdiary.backend.catalog.dto.SeriesDetailsResponse;
import com.filmdiary.backend.catalog.exception.CatalogItemNotFoundException;
import com.filmdiary.backend.catalog.exception.CatalogProviderUnavailableException;
import com.filmdiary.backend.catalog.tmdb.TmdbClient;
import com.filmdiary.backend.catalog.tmdb.TmdbMapper;
import com.filmdiary.backend.catalog.tmdb.dto.TmdbSeriesResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class SeriesCatalogEnricher {

    private static final Logger log =
            LoggerFactory.getLogger(SeriesCatalogEnricher.class);

    private final TmdbClient tmdbClient;
    private final TmdbMapper tmdbMapper;

    public SeriesCatalogEnricher(
            TmdbClient tmdbClient,
            TmdbMapper tmdbMapper
    ) {
        this.tmdbClient = tmdbClient;
        this.tmdbMapper = tmdbMapper;
    }

    public SeriesDetailsResponse enrich(TmdbSeriesResponse summary) {
        try {
            TmdbSeriesResponse details =
                    tmdbClient.getSeries(summary.id());

            return tmdbMapper.toSeriesDetailsResponse(details);
        } catch (
                CatalogItemNotFoundException |
                CatalogProviderUnavailableException exception
        ) {
            log.warn(
                    "Dizi ayrıntıları tamamlanamadı. Temel bilgiler kullanılacak. tmdbId={}",
                    summary.id()
            );

            return tmdbMapper.toSeriesDetailsResponse(summary);
        }
    }
}