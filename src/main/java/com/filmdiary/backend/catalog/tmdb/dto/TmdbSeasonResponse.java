package com.filmdiary.backend.catalog.tmdb.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record TmdbSeasonResponse(List<Episode> episodes) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Episode(
            int id,
            @JsonProperty("episode_number") int number,
            String name,
            @JsonProperty("air_date") String airDate,
            Integer runtime,
            @JsonProperty("still_path") String stillPath
    ) {}
}
