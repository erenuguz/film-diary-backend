package com.filmdiary.backend.catalog;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;

public record DiscoverOptions(String duration, String originalLanguage, List<Integer> providerIds) {
    private static final Set<String> DURATIONS = Set.of("all", "under60", "short", "medium", "long");

    public DiscoverOptions {
        duration = duration == null ? "all" : duration;
        originalLanguage = originalLanguage == null ? "" : originalLanguage;
        providerIds = providerIds == null ? List.of() : providerIds;

        if (!DURATIONS.contains(duration)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Geçersiz süre seçeneği.");
        }
        if (!originalLanguage.isEmpty() && !originalLanguage.matches("[a-z]{2}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Dil kodu iki küçük harf olmalıdır.");
        }
        if (providerIds.size() > 20 || providerIds.stream().anyMatch(id -> id == null || id <= 0)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Geçersiz platform kimlikleri.");
        }
        providerIds = List.copyOf(providerIds);
    }
}

