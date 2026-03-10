
package com.mrp;

import com.mrp.service.MediaService;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertNotNull;

public class MediaServiceTest {
    @Test
    public void searchWithFiltersReturnsList() throws Exception {
        Map<String, String> q = Map.of("title", "Star", "type", "MOVIE", "year", "2020", "ageMin", "12", "sort", "score");
        assertNotNull(new MediaService().search(q));
    }

    @Test
    public void searchWithMinScoreReturnsList() throws Exception {
        Map<String, String> q = Map.of("minScore", "3.5", "sort", "score");
        assertNotNull(new MediaService().search(q));
    }
}
