package com.filmdiary.backend.catalog;

import com.filmdiary.backend.catalog.dto.SeriesDetailsResponse;
import com.filmdiary.backend.catalog.tmdb.TmdbMapper;
import com.filmdiary.backend.catalog.tmdb.dto.TmdbSeriesResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;

@Service
public class SeriesPageEnricher {

    private static final Logger log =
            LoggerFactory.getLogger(SeriesPageEnricher.class);

    private final SeriesCatalogEnricher seriesCatalogEnricher;
    private final TmdbMapper tmdbMapper;
    private final Executor executor;

    public SeriesPageEnricher(
            SeriesCatalogEnricher seriesCatalogEnricher,
            TmdbMapper tmdbMapper,
            @Qualifier("catalogEnrichmentExecutor") Executor executor
    ) {
        this.seriesCatalogEnricher = seriesCatalogEnricher;
        this.tmdbMapper = tmdbMapper;
        this.executor = executor;
    }

    public List<SeriesDetailsResponse> enrich(
            List<TmdbSeriesResponse> summaries
    ) {
        List<CompletableFuture<SeriesDetailsResponse>> tasks =
                summaries.stream()
                        .map(this::submit)
                        .toList();

        return tasks.stream()
                .map(CompletableFuture::join)
                .toList();
    }

    private CompletableFuture<SeriesDetailsResponse> submit(
            TmdbSeriesResponse summary
    ) {
        try {
            return CompletableFuture.supplyAsync(
                    () -> seriesCatalogEnricher.enrich(summary),
                    executor
            ).exceptionally(exception -> {
                log.warn(
                        "Dizi ayrıntısı alınamadı. Temel bilgiler kullanılacak. tmdbId={}",
                        summary.id()
                );

                return tmdbMapper.toSeriesDetailsResponse(summary);
            });
        } catch (RejectedExecutionException exception) {
            log.warn(
                    "Ayrıntı havuzu dolu. Temel bilgiler kullanılacak. tmdbId={}",
                    summary.id()
            );

            return CompletableFuture.completedFuture(
                    tmdbMapper.toSeriesDetailsResponse(summary)
            );
        }
    }
}