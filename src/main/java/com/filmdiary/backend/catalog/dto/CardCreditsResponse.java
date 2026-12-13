package com.filmdiary.backend.catalog.dto;

import java.util.List;

public record CardCreditsResponse(
        Integer runtime,
        List<String> leadNames,
        List<Actor> cast,
        public record Provider(int id, String name, String logoUrl) {
}
){

public record Actor(int id, String name, String character, String profileUrl) {
}

public record Provider(int id, String name, String logoUrl) {
}
}