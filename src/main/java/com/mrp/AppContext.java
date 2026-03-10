package com.mrp;

import com.mrp.service.*;

/**
 * Composition root: constructs and holds single instances of application services.
 * Used by {@link com.mrp.http.Router} to wire handlers with their dependencies.
 */
public class AppContext {
    public final AuthService authService;
    public final UserService userService;
    public final MediaService mediaService;
    public final RatingService ratingService;
    public final RecommendationService recommendationService;

    public AppContext() {
        this.authService = new AuthService();
        this.userService = new UserService();
        this.mediaService = new MediaService();
        this.ratingService = new RatingService();
        this.recommendationService = new RecommendationService();
    }
}
