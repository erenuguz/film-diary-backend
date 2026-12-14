package com.filmdiary.backend.catalog.tmdb;

import com.filmdiary.backend.catalog.dto.MovieCollectionResponse;
import com.filmdiary.backend.catalog.dto.MovieDetailsResponse;
import com.filmdiary.backend.catalog.tmdb.dto.TmdbCollectionResponse;
import com.filmdiary.backend.catalog.tmdb.dto.TmdbMovieResponse;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import com.filmdiary.backend.catalog.dto.CardCreditsResponse;
import com.filmdiary.backend.catalog.tmdb.dto.TmdbCardDetailsResponse;
import com.filmdiary.backend.catalog.dto.GenreResponse;
import com.filmdiary.backend.catalog.tmdb.dto.TmdbGenreResponse;
import com.filmdiary.backend.catalog.dto.SeriesDetailsResponse;
import com.filmdiary.backend.catalog.dto.SeriesSeasonResponse;
import com.filmdiary.backend.catalog.tmdb.dto.TmdbSeasonResponse;
import com.filmdiary.backend.catalog.tmdb.dto.TmdbSeriesResponse;


@Component
public class TmdbMapper {

    public MovieDetailsResponse toMovieDetailsResponse(
            TmdbMovieResponse movie
    ) {
        String posterUrl = null;

        if (movie.posterPath() != null && !movie.posterPath().isBlank()) {
            posterUrl = "https://image.tmdb.org/t/p/w500"
                    + movie.posterPath();
        }

        List<String> genres = movie.genres() == null
                ? List.of()
                : movie.genres().stream()
                .map(genre -> genre.name())
                .toList();

        String backdropUrl =
                movie.backdropPath() == null || movie.backdropPath().isBlank()
                        ? null
                        : "https://image.tmdb.org/t/p/original"
                        + movie.backdropPath();

        Integer collectionId = movie.collection() == null || movie.collection().id() <= 0
                ? null
                : movie.collection().id();

        return new MovieDetailsResponse(
                movie.id(),
                movie.title(),
                movie.overview(),
                posterUrl,
                movie.originalTitle(),
                movie.releaseDate(),
                movie.runtime(),
                genres,
                movie.voteAverage(),
                movie.voteCount(),
                backdropUrl,
                collectionId
        );
    }

    public MovieDetailsResponse toMovieDetailsResponse(
            TmdbMovieResponse movie,
            List<TmdbGenreResponse> genreCatalog
    ) {
        if (movie.genres() != null || movie.genreIds() == null) {
            return toMovieDetailsResponse(movie);
        }
        List<TmdbGenreResponse> genres = genreCatalog.stream()
                .filter(genre -> movie.genreIds().contains(genre.id()))
                .toList();
        TmdbMovieResponse enriched = new TmdbMovieResponse(
                movie.id(), movie.title(), movie.overview(), movie.posterPath(),
                movie.originalTitle(), movie.releaseDate(), movie.runtime(), genres,
                movie.voteAverage(), movie.voteCount(), movie.backdropPath(), movie.genreIds(), movie.collection()
        );
        return toMovieDetailsResponse(enriched);
    }

    public MovieCollectionResponse toMovieCollectionResponse(TmdbCollectionResponse collection) {
        List<MovieCollectionResponse.Movie> movies = collection.parts() == null
                ? List.of()
                : collection.parts().stream()
                        .filter(Objects::nonNull)
                        .filter(movie -> movie.id() > 0 && movie.title() != null && !movie.title().isBlank())
                        .map(this::toCollectionMovie)
                        .sorted(Comparator.comparing(MovieCollectionResponse.Movie::releaseDate,
                                        Comparator.nullsLast(Comparator.naturalOrder()))
                                .thenComparingInt(MovieCollectionResponse.Movie::id))
                        .toList();
        return new MovieCollectionResponse(collection.name(), movies);
    }

    private MovieCollectionResponse.Movie toCollectionMovie(TmdbCollectionResponse.Movie movie) {
        String releaseDate = movie.releaseDate() == null || movie.releaseDate().isBlank()
                ? null
                : movie.releaseDate();
        String posterUrl = movie.posterPath() == null || movie.posterPath().isBlank()
                ? null
                : "https://image.tmdb.org/t/p/w342" + movie.posterPath();
        return new MovieCollectionResponse.Movie(movie.id(), movie.title(), releaseDate, posterUrl);
    }

    public SeriesDetailsResponse toSeriesDetailsResponse(
            TmdbSeriesResponse series
    ) {
        String posterUrl = null;

        if (series.posterPath() != null && !series.posterPath().isBlank()) {
            posterUrl = "https://image.tmdb.org/t/p/w500"
                    + series.posterPath();
        }

        List<String> genres = series.genres() == null
                ? List.of()
                : series.genres().stream()
                .map(genre -> genre.name())
                .toList();

        String backdropUrl =
                series.backdropPath() == null || series.backdropPath().isBlank()
                        ? null
                        : "https://image.tmdb.org/t/p/original" + series.backdropPath();

        return new SeriesDetailsResponse(
                series.id(),
                series.name(),
                series.overview(),
                posterUrl,
                series.originalName(),
                series.firstAirDate(),
                series.numberOfSeasons(),
                series.numberOfEpisodes(),
                genres,
                series.voteAverage(),
                series.voteCount(),
                series.status(),
                series.lastAirDate(),
                backdropUrl,
                toSeriesSeasons(series.seasons())
        );
    }

    private List<SeriesDetailsResponse.Season> toSeriesSeasons(List<TmdbSeriesResponse.Season> seasons) {
        if (seasons == null) return List.of();

        return seasons.stream()
                .filter(Objects::nonNull)
                .filter(season -> season.number() != null && season.number() >= 0)
                .sorted(Comparator.comparing(TmdbSeriesResponse.Season::number))
                .map(season -> new SeriesDetailsResponse.Season(season.number(), season.name()))
                .toList();
    }

    public SeriesSeasonResponse toSeriesSeasonResponse(int seasonNumber, TmdbSeasonResponse season) {
        List<SeriesSeasonResponse.Episode> episodes = season.episodes() == null
                ? List.of()
                : season.episodes().stream()
                        .filter(Objects::nonNull)
                        .sorted(Comparator.comparingInt(TmdbSeasonResponse.Episode::number))
                        .map(this::toSeriesEpisode)
                        .toList();
        return new SeriesSeasonResponse(seasonNumber, episodes);
    }

    private SeriesSeasonResponse.Episode toSeriesEpisode(TmdbSeasonResponse.Episode episode) {
        String stillUrl = episode.stillPath() == null || episode.stillPath().isBlank()
                ? null
                : "https://image.tmdb.org/t/p/w300" + episode.stillPath();
        return new SeriesSeasonResponse.Episode(
                episode.id(), episode.number(), episode.name(), episode.airDate(), episode.runtime(), stillUrl
        );
    }

    public GenreResponse toGenreResponse(TmdbGenreResponse genre) {
        return new GenreResponse(
                genre.id(),
                genre.name()
        );
    }

    public CardCreditsResponse toCardCreditsResponse(
            TmdbCardDetailsResponse details, boolean series
    ) {
        var credits = details.credits();
        List<TmdbCardDetailsResponse.Person> leads = series
                ? details.createdBy()
                : credits == null ? null : credits.crew();

        List<String> leadNames = leads == null ? List.of() : leads.stream()
                .filter(person -> series || "Director".equals(person.job()))
                .map(TmdbCardDetailsResponse.Person::name)
                .filter(name -> name != null && !name.isBlank())
                .distinct()
                .toList();

        List<CardCreditsResponse.Actor> cast =
                credits == null || credits.cast() == null ? List.of() : credits.cast().stream()
                        .filter(person -> person.name() != null && !person.name().isBlank())
                        .limit(10)
                        .map(person -> new CardCreditsResponse.Actor(
                                person.id(),
                                person.name(),
                                person.character(),
                                person.profilePath() == null || person.profilePath().isBlank()
                                        ? null
                                        : "https://image.tmdb.org/t/p/w185" + person.profilePath()
                        ))
                        .toList();

        return new CardCreditsResponse(
                series ? null : details.runtime(),
                leadNames,
                cast,
                toTurkeySubscriptionProviders(details.watchProviders())
        );
    }

    private List<CardCreditsResponse.Provider> toTurkeySubscriptionProviders(
            TmdbCardDetailsResponse.WatchProviders watchProviders
    ) {
        if (watchProviders == null || watchProviders.results() == null) {
            return List.of();
        }

        var turkey = watchProviders.results().get("TR");
        if (turkey == null || turkey.flatrate() == null) {
            return List.of();
        }

        return turkey.flatrate().stream()
                .filter(provider -> provider.name() != null && !provider.name().isBlank())
                .map(provider -> new CardCreditsResponse.Provider(
                        provider.id(),
                        provider.name(),
                        provider.logoPath() == null || provider.logoPath().isBlank()
                                ? null
                                : "https://image.tmdb.org/t/p/w92" + provider.logoPath()
                ))
                .toList();
    }
}
