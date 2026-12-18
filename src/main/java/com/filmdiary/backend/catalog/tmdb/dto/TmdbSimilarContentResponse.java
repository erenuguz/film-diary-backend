package com.filmdiary.backend.catalog.tmdb.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record TmdbSimilarContentResponse(List<Item> results) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Item(
            Integer id,
            @JsonAlias("name") String title,
            @JsonProperty("release_date") @JsonAlias("first_air_date") String premiereDate,
            @JsonProperty("backdrop_path") String backdropPath,
            @JsonProperty("poster_path") String posterPath,
            @JsonProperty("vote_average") Double voteAverage,
            @JsonProperty("vote_count") Integer voteCount,
            Boolean adult
    ) {
    }
}
