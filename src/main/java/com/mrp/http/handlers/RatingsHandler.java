package com.mrp.http.handlers;

import com.mrp.service.AuthService;
import com.mrp.service.RatingService;
import com.mrp.util.JSON;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.net.URI;
import java.util.Map;

/** HTTP layer: rating CRUD, like, and media ratings sub-resource. */
public class RatingsHandler {
    private final AuthService authService;
    private final RatingService ratingService;

    public RatingsHandler(AuthService authService, RatingService ratingService) {
        this.authService = authService;
        this.ratingService = ratingService;
    }

    /** Handles GET/POST /api/media/:id/ratings (called by MediaHandler). */
    public void handleMediaRatings(HttpExchange ex, int mediaId) {
        try {
            if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
                String user = authService.requireAuthUser(ex); if (user == null) return;
                var node = JSON.MAPPER.readTree(ex.getRequestBody());
                int id = ratingService.create(user, mediaId, node);
                Responses.json(ex, 201, Map.of("id", id));
            } else if ("GET".equalsIgnoreCase(ex.getRequestMethod())) {
                String viewer = authService.optionalAuthUser(ex);
                Responses.json(ex, 200, ratingService.listForMedia(mediaId, viewer));
            } else {
                ex.sendResponseHeaders(405, -1);
            }
        } catch (Exception e) { Responses.error(ex); }
    }

    public static class Index implements HttpHandler {
        private final AuthService authService;
        private final RatingService ratingService;

        public Index(AuthService authService, RatingService ratingService) {
            this.authService = authService;
            this.ratingService = ratingService;
        }

        @Override public void handle(HttpExchange ex) {
            try {
                URI uri = ex.getRequestURI();
                String[] parts = uri.getPath().split("/");
                if (parts.length < 4) { ex.sendResponseHeaders(404, -1); return; }
                int ratingId = Integer.parseInt(parts[3]);
                String action = parts.length >=5 ? parts[4] : "";

                String user = authService.requireAuthUser(ex); if (user == null) return;

                if ("PUT".equalsIgnoreCase(ex.getRequestMethod())) {
                    ratingService.update(user, ratingId, JSON.MAPPER.readTree(ex.getRequestBody()));
                    Responses.json(ex, 200, Map.of("message", "updated"));
                } else if ("DELETE".equalsIgnoreCase(ex.getRequestMethod())) {
                    ratingService.delete(user, ratingId);
                    Responses.json(ex, 200, Map.of("message", "deleted"));
                } else if ("POST".equalsIgnoreCase(ex.getRequestMethod()) && "like".equals(action)) {
                    ratingService.like(user, ratingId);
                    Responses.json(ex, 200, Map.of("message", "liked"));
                } else {
                    ex.sendResponseHeaders(405, -1);
                }
            } catch (RatingService.BadRequest e) { Responses.json(ex, 400, Map.of("error", e.getMessage())); }
              catch (Exception e) { Responses.error(ex); }
        }
    }
}
