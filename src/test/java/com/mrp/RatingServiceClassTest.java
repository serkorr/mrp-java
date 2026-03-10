
package com.mrp;

import com.mrp.service.RatingService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

public class RatingServiceClassTest {
    @Test
    public void instantiates() {
        assertNotNull(new RatingService());
    }
}
