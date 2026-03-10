
package com.mrp;

import com.mrp.service.RecommendationService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

public class RecommendationServiceClassTest {
    @Test
    public void instantiates() {
        assertNotNull(new RecommendationService());
    }
}
