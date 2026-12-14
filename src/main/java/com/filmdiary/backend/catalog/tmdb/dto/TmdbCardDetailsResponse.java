package com.filmdiary.backend.catalog.tmdb.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public record TmdbCardDetailsResponse(
        Integer runtime,
        @JsonProperty("created_by") List<Person> createdBy,
        Credits credits,
        @JsonProperty("watch/providers") WatchProviders watchProviders
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Credits(List<Person> cast, List<Person> crew) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Person(
            int id,
            String name,
            String character,
            String job,
            @JsonProperty("profile_path") String profilePath
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record WatchProviders(Map<String, CountryProviders> results) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CountryProviders(List<Provider> flatrate) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Provider(
            @JsonProperty("provider_id") int id,
            @JsonProperty("provider_name") String name,
            @JsonProperty("logo_path") String logoPath
    ) {
    }
}
