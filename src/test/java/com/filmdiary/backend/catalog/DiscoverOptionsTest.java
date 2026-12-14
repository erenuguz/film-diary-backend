package com.filmdiary.backend.catalog;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DiscoverOptionsTest {
    @Test
    void defaultsKeepExistingDiscoverRequestsCompatible() {
        DiscoverOptions options = new DiscoverOptions(null, null, null);
        assertEquals("all", options.duration());
        assertEquals("", options.originalLanguage());
        assertEquals(List.of(), options.providerIds());
    }

    @Test
    void rejectsInvalidDurationLanguageAndProviderIds() {
        assertThrows(ResponseStatusException.class, () -> new DiscoverOptions("invalid", "", null));
        assertThrows(ResponseStatusException.class, () -> new DiscoverOptions("all", "tr-TR", null));
        assertThrows(ResponseStatusException.class, () -> new DiscoverOptions("all", "", List.of(0)));
        assertThrows(ResponseStatusException.class, () -> new DiscoverOptions("all", "", Arrays.asList(8, null)));
    }

    @Test
    void copiesProviderIdsSoTheRequestCannotChangeAfterValidation() {
        List<Integer> providers = new ArrayList<>(List.of(8, 119));
        DiscoverOptions options = new DiscoverOptions("medium", "tr", providers);
        providers.clear();
        assertEquals(List.of(8, 119), options.providerIds());
        assertThrows(UnsupportedOperationException.class, () -> options.providerIds().add(11));
    }
}
