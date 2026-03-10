package com.mrp;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

/** Verifies the composition root creates all service instances. */
public class AppContextTest {
    @Test
    public void createsAllServices() {
        AppContext ctx = new AppContext();
        assertNotNull(ctx.authService);
        assertNotNull(ctx.userService);
        assertNotNull(ctx.mediaService);
        assertNotNull(ctx.ratingService);
        assertNotNull(ctx.recommendationService);
    }
}
