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

import static org.junit.jupiter.api.Assertions.assertThrows;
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
}
