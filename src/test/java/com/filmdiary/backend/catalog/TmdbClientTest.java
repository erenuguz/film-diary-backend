package com.filmdiary.backend.catalog;

import com.filmdiary.backend.catalog.exception.CatalogItemNotFoundException;
import com.filmdiary.backend.catalog.exception.CatalogProviderResponseException;
import com.filmdiary.backend.catalog.exception.CatalogProviderUnavailableException;
import com.filmdiary.backend.catalog.tmdb.TmdbClient;
import com.filmdiary.backend.catalog.tmdb.TmdbMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.queryParam;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class TmdbClientTest {
    private static final String URL = "https://example.test/3/movie/11?language=tr-TR";
    private MockRestServiceServer server;
    private TmdbClient client;

    @BeforeEach
    void setUp() {
        var builder = RestClient.builder().baseUrl("https://example.test/3");
        server = MockRestServiceServer.bindTo(builder).build();
        client = new TmdbClient(builder.build());
    }

    @Test
    void mapsMissingContent() {
        server.expect(requestTo(URL)).andRespond(withStatus(HttpStatus.NOT_FOUND));
        assertThrows(CatalogItemNotFoundException.class, () -> client.getMovie(11));
        server.verify();
    }

    @Test
    void mapsProviderRateLimit() {
        server.expect(requestTo(URL)).andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS));
        assertThrows(CatalogProviderUnavailableException.class, () -> client.getMovie(11));
        server.verify();
    }

    @Test
    void rejectsAnEmptySuccessBody() {
        server.expect(requestTo(URL)).andRespond(withSuccess("", MediaType.APPLICATION_JSON));
        assertThrows(CatalogProviderResponseException.class, () -> client.getMovie(11));
        server.verify();
    }

    @Test
    void sortsMoviesByOldestReleaseDateBeforePagination() {
        server.expect(queryParam("sort_by", "primary_release_date.asc"))
                .andExpect(queryParam("page", "2"))
                .andRespond(withSuccess("{\"page\":2,\"total_pages\":2,\"total_results\":0,\"results\":[]}", MediaType.APPLICATION_JSON));
        client.discoverMovies(discoverRequest(2, CatalogSort.OLDEST));
        server.verify();
    }

    @Test
    void sortsSeriesByLowestRating() {
        server.expect(queryParam("sort_by", "vote_average.asc"))
                .andRespond(withSuccess("{\"page\":1,\"total_pages\":2,\"total_results\":0,\"results\":[]}", MediaType.APPLICATION_JSON));
        client.discoverSeries(discoverRequest(1, CatalogSort.LOWEST_RATING));
        server.verify();
    }

    @Test
    void returnsOnePageOfWeeklyMovieTrendsWithoutAdultContent() {
        server.expect(requestTo("https://example.test/3/trending/movie/week?language=tr-TR"))
                .andRespond(withSuccess("""
                        {"page":1,"total_pages":12,"total_results":240,"results":[
                          {"id":10,"adult":true},{"id":5,"adult":false}]}
                        """, MediaType.APPLICATION_JSON));
        var response = client.discoverMovies(discoverRequest(1, CatalogSort.POPULAR_WEEK));
        assertEquals(1, response.totalPages());
        assertEquals(1, response.totalResults());
        assertEquals(5, response.results().get(0).id());
        server.verify();
    }

    @Test
    void returnsFiveUniqueSimilarMoviesInProviderOrder() {
        server.expect(requestTo("https://example.test/3/movie/11/similar?language=tr-TR&page=1"))
                .andRespond(withSuccess("""
                        {"page":1,"total_pages":1,"total_results":13,"results":[null,
                          {"id":11,"title":"Current movie"},
                          {"id":90,"title":"Adult title","adult":true},
                          {"id":0,"title":"Invalid ID"},
                          {"title":"Missing ID"},
                          {"id":91,"title":" "},
                          {"id":42,"title":"First","release_date":"2020-01-01",
                           "backdrop_path":"/scene.jpg","vote_average":8.3,"vote_count":20,"genre_ids":[12]},
                          {"id":42,"title":"Duplicate"},
                          {"id":5,"title":"Second"},{"id":7,"title":"Third"},
                          {"id":1,"title":"Fourth"},{"id":9,"title":"Fifth"},
                          {"id":13,"title":"Sixth"}]}
                        """, MediaType.APPLICATION_JSON));

        var service = new CatalogService(client, new TmdbMapper());
        var items = service.getSimilarMovies(11);

        assertEquals(List.of(42, 5, 7, 1, 9), items.stream().map(item -> item.id()).toList());
        assertEquals("2020-01-01", items.get(0).premiereDate());
        assertEquals("https://image.tmdb.org/t/p/w780/scene.jpg", items.get(0).backdropUrl());
        assertEquals(Double.valueOf(8.3), items.get(0).rating());
        server.verify();
    }

    @Test
    void mapsSimilarSeriesAndOmitsAnUnratedScore() {
        server.expect(requestTo("https://example.test/3/tv/11/similar?language=tr-TR&page=1"))
                .andRespond(withSuccess("""
                        {"results":[{"id":42,"name":"Similar series","first_air_date":"2021-02-03",
                                     "poster_path":"/poster.jpg","vote_average":0,"vote_count":0}]}
                        """, MediaType.APPLICATION_JSON));

        var service = new CatalogService(client, new TmdbMapper());
        var item = service.getSimilarSeries(11).get(0);

        assertEquals("Similar series", item.title());
        assertEquals("2021-02-03", item.premiereDate());
        assertEquals("https://image.tmdb.org/t/p/w342/poster.jpg", item.posterUrl());
        assertNull(item.rating());
        server.verify();
    }

    private static DiscoverRequest discoverRequest(int page, CatalogSort sort) {
        return new DiscoverRequest(page, List.of(), null, null, sort, null, null,
                new DiscoverOptions(null, null, null));
    }
}
