package com.mrp.http.handlers;

import com.mrp.service.UserService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

/** HTTP layer: public leaderboard of most active users. */
public class LeaderboardHandler {
    public static class Index implements HttpHandler {
        private final UserService userService;

        public Index(UserService userService) { this.userService = userService; }

        @Override public void handle(HttpExchange ex) {
            try {
                if (!"GET".equalsIgnoreCase(ex.getRequestMethod())) { ex.sendResponseHeaders(405, -1); return; }
                Responses.json(ex, 200, userService.leaderboard());
            } catch (Exception e) { Responses.error(ex); }
        }
    }
}
