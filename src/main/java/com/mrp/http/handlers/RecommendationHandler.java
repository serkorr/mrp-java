package com.mrp.http.handlers;

import com.mrp.service.AuthService;
import com.mrp.service.RecommendationService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

/** HTTP layer: personalized media recommendations. */
public class RecommendationHandler {
    public static class Index implements HttpHandler {
        private final AuthService authService;
        private final RecommendationService recommendationService;

        public Index(AuthService authService, RecommendationService recommendationService) {
            this.authService = authService;
            this.recommendationService = recommendationService;
        }

        @Override public void handle(HttpExchange ex) {
            try {
                String user = authService.requireAuthUser(ex); if (user == null) return;
                if (!"GET".equalsIgnoreCase(ex.getRequestMethod())) { ex.sendResponseHeaders(405, -1); return; }
                Responses.json(ex, 200, recommendationService.recommendFor(user));
            } catch (Exception e) { Responses.error(ex); }
        }
    }
}
