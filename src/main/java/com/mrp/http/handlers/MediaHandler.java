package com.mrp.http.handlers;

import com.mrp.model.Media;
import com.mrp.service.AuthService;
import com.mrp.service.MediaService;
import com.mrp.util.JSON;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.InputStream;
import java.net.URI;
import java.util.List;
import java.util.Map;

/** HTTP layer: media CRUD and search; delegates media ratings to RatingsHandler. */
public class MediaHandler {
    public static class Index implements HttpHandler {
        private final MediaService mediaService;
        private final AuthService authService;
        private final RatingsHandler ratingsHandler;

        public Index(MediaService mediaService, AuthService authService, RatingsHandler ratingsHandler) {
            this.mediaService = mediaService;
            this.authService = authService;
            this.ratingsHandler = ratingsHandler;
        }

        @Override public void handle(HttpExchange ex) {
            try {
                URI uri = ex.getRequestURI();
                String path = uri.getPath();
                String[] parts = path.split("/");

                if (parts.length == 3) {
                    if ("GET".equalsIgnoreCase(ex.getRequestMethod())) {
                        Map<String, String> q = Queries.parse(uri.getRawQuery());
                        List<Media> result = mediaService.search(q);
                        Responses.json(ex, 200, result);
                    } else if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
                        String user = authService.requireAuthUser(ex); if (user == null) return;
                        try (InputStream is = ex.getRequestBody()) {
                            Media m = JSON.MAPPER.readValue(is, Media.class);
                            int id = mediaService.create(user, m);
                            Responses.json(ex, 201, Map.of("id", id));
                        }
                    } else {
                        ex.sendResponseHeaders(405, -1);
                    }
                } else if (parts.length >= 4) {
                    int id = Integer.parseInt(parts[3]);
                    if (parts.length == 4) {
                        if ("GET".equalsIgnoreCase(ex.getRequestMethod())) {
                            Responses.json(ex, 200, mediaService.get(id));
                        } else if ("PUT".equalsIgnoreCase(ex.getRequestMethod())) {
                            String user = authService.requireAuthUser(ex); if (user == null) return;
                            Media m = JSON.MAPPER.readValue(ex.getRequestBody(), Media.class);
                            mediaService.update(user, id, m);
                            Responses.json(ex, 200, Map.of("message", "updated"));
                        } else if ("DELETE".equalsIgnoreCase(ex.getRequestMethod())) {
                            String user = authService.requireAuthUser(ex); if (user == null) return;
                            mediaService.delete(user, id);
                            Responses.json(ex, 200, Map.of("message", "deleted"));
                        } else ex.sendResponseHeaders(405, -1);
                    } else if (parts.length == 5 && "ratings".equals(parts[4])) {
                        ratingsHandler.handleMediaRatings(ex, id);
                    } else {
                        ex.sendResponseHeaders(404, -1);
                    }
                } else {
                    ex.sendResponseHeaders(404, -1);
                }
            } catch (MediaService.BadRequest e) { Responses.json(ex, 400, Map.of("error", e.getMessage())); }
              catch (MediaService.Forbidden e) { Responses.json(ex, 403, Map.of("error", e.getMessage())); }
              catch (Exception e) { Responses.error(ex); }
        }
    }
}