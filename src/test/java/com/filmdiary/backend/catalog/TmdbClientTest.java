package com.filmdiary.backend.catalog;

import com.filmdiary.backend.catalog.exception.CatalogItemNotFoundException;
import com.filmdiary.backend.catalog.exception.CatalogProviderResponseException;
import com.filmdiary.backend.catalog.exception.CatalogProviderUnavailableException;
import com.filmdiary.backend.catalog.tmdb.TmdbClient;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

    private static DiscoverRequest discoverRequest(int page, CatalogSort sort) {
        return new DiscoverRequest(page, List.of(), null, null, sort, null, null,
                new DiscoverOptions(null, null, null));
    }
}
