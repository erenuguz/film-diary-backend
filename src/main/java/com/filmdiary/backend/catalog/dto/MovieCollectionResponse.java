package com.filmdiary.backend.catalog.dto;

import java.util.List;

public record MovieCollectionResponse(String title, List<Movie> movies) {
    public record Movie(int id, String title, String releaseDate, String posterUrl) {}
}
