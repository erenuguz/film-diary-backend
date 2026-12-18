package com.filmdiary.backend.catalog.tmdb.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record TmdbMovieResponse(
        int id,
        String title,
        String overview,

        @JsonProperty("poster_path")
        String posterPath,

        @JsonProperty("original_title")
        String originalTitle,

        @JsonProperty("release_date")
        String releaseDate,

        Integer runtime,

        List<TmdbGenreResponse> genres,

        @JsonProperty("vote_average")
        Double voteAverage,

        @JsonProperty("vote_count")
        Integer voteCount,

        @JsonProperty("backdrop_path")
        String backdropPath,

        @JsonProperty("genre_ids")
        List<Integer> genreIds,

        @JsonProperty("belongs_to_collection")
        CollectionReference collection,
        boolean adult
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CollectionReference(int id) {}
}
