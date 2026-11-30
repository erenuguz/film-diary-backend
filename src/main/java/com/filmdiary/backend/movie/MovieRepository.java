package com.filmdiary.backend.movie;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class MovieRepository {

    private final JdbcTemplate jdbcTemplate;

    public MovieRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<Movie> findById(int id) {
        String sql = "SELECT id, title FROM movies WHERE id = ?";

        List<Movie> movies = jdbcTemplate.query(
                sql,
                (row, rowNumber) -> new Movie(
                        row.getInt("id"),
                        row.getString("title")
                ),
                id
        );

        if (movies.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(movies.get(0));
    }
}
