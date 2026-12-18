package com.filmdiary.backend.catalog.tmdb.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record TmdbSeriesResponse(
        int id,
        String name,
        String overview,

        @JsonProperty("poster_path")
        String posterPath,

        @JsonProperty("original_name")
        String originalName,

        @JsonProperty("first_air_date")
        String firstAirDate,

        @JsonProperty("number_of_seasons")
        Integer numberOfSeasons,

        @JsonProperty("number_of_episodes")
        Integer numberOfEpisodes,

        List<TmdbGenreResponse> genres,

        @JsonProperty("genre_ids")
        List<Integer> genreIds,

        @JsonProperty("vote_average")
        Double voteAverage,

        @JsonProperty("vote_count")
        Integer voteCount,

        String status,

        @JsonProperty("last_air_date")
        String lastAirDate,

        @JsonProperty("backdrop_path")
        String backdropPath,

        List<Season> seasons,
        boolean adult
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Season(
            @JsonProperty("season_number") Integer number,
            String name
    ) {}
}
