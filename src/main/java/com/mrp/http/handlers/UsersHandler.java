package com.mrp.http.handlers;

import com.mrp.model.User;
import com.mrp.service.AuthService;
import com.mrp.service.UserService;
import com.mrp.util.JSON;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.InputStream;
import java.net.URI;
import java.util.Map;

/** HTTP layer: user registration, login, profile, and favorites. */
public class UsersHandler {
    public static class Register implements HttpHandler {
        private final UserService userService;

        public Register(UserService userService) { this.userService = userService; }

        @Override public void handle(HttpExchange ex) {
            try {
                if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) { ex.sendResponseHeaders(405, -1); return; }
                try (InputStream is = ex.getRequestBody()) {
                    User payload = JSON.MAPPER.readValue(is, User.class);
                    userService.register(payload);
                    Responses.json(ex, 201, Map.of("message", "registered"));
                }
            } catch (UserService.BadRequest e) { Responses.json(ex, 400, Map.of("error", e.getMessage())); }
              catch (Exception e) { Responses.error(ex); }
        }
    }

    public static class Login implements HttpHandler {
        private final AuthService authService;

        public Login(AuthService authService) { this.authService = authService; }

        @Override public void handle(HttpExchange ex) {
            try {
                if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) { ex.sendResponseHeaders(405, -1); return; }
                try (InputStream is = ex.getRequestBody()) {
                    Map<?,?> m = JSON.MAPPER.readValue(is, Map.class);
                    String username = (String) m.get("Username");
                    String password = (String) m.get("Password");
                    String token = authService.login(username, password);
                    Responses.json(ex, 200, Map.of("token", token));
                }
            } catch (AuthService.AuthFailed e) { Responses.json(ex, 401, Map.of("error", e.getMessage())); }
              catch (Exception e) { Responses.error(ex); }
        }
    }

    public static class ProfileOrFavorites implements HttpHandler {
        private final UserService userService;
        private final AuthService authService;

        public ProfileOrFavorites(UserService userService, AuthService authService) {
            this.userService = userService;
            this.authService = authService;
        }

        @Override public void handle(HttpExchange ex) {
            try {
                URI uri = ex.getRequestURI();
                String path = uri.getPath();
                String[] parts = path.split("/");
                if (parts.length < 4) { ex.sendResponseHeaders(404, -1); return; }
                String username = parts[3];
                String action = parts.length >= 5 ? parts[4] : "";

                String authUser = authService.requireAuthUser(ex);
                if (authUser == null) return;
                if (!authUser.equals(username)) { Responses.json(ex, 403, Map.of("error", "forbidden")); return; }

                if ("profile".equals(action)) {
                    if (!"GET".equalsIgnoreCase(ex.getRequestMethod())) { ex.sendResponseHeaders(405, -1); return; }
                    Responses.json(ex, 200, userService.profile(username));
                } else if ("favorites".equals(action)) {
                    if ("GET".equalsIgnoreCase(ex.getRequestMethod())) {
                        Responses.json(ex, 200, userService.favorites(username));
                    } else if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
                        Map<?,?> m = JSON.MAPPER.readValue(ex.getRequestBody(), Map.class);
                        int mediaId = (Integer) m.get("mediaId");
                        userService.addFavorite(username, mediaId);
                        Responses.json(ex, 200, Map.of("message", "favorited"));
                    } else if ("DELETE".equalsIgnoreCase(ex.getRequestMethod())) {
                        Map<?,?> m = JSON.MAPPER.readValue(ex.getRequestBody(), Map.class);
                        int mediaId = (Integer) m.get("mediaId");
                        userService.removeFavorite(username, mediaId);
                        Responses.json(ex, 200, Map.of("message", "unfavorited"));
                    } else ex.sendResponseHeaders(405, -1);
                } else {
                    ex.sendResponseHeaders(404, -1);
                }
            } catch (Exception e) { Responses.error(ex); }
        }
    }
}