package com.mrp.http;

import com.mrp.AppContext;
import com.mrp.http.handlers.*;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

/** Wires HTTP contexts to handlers using services from the composition root. */
public class Router {
    private final HttpServer server;

    public Router(int port, AppContext ctx) throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.setExecutor(Executors.newFixedThreadPool(16));

        server.createContext("/api/users/register", new UsersHandler.Register(ctx.userService));
        server.createContext("/api/users/login", new UsersHandler.Login(ctx.authService));
        server.createContext("/api/users", new UsersHandler.ProfileOrFavorites(ctx.userService, ctx.authService));
        RatingsHandler ratingsHandler = new RatingsHandler(ctx.authService, ctx.ratingService);
        server.createContext("/api/media", new MediaHandler.Index(ctx.mediaService, ctx.authService, ratingsHandler));
        server.createContext("/api/ratings", new RatingsHandler.Index(ctx.authService, ctx.ratingService));
        server.createContext("/api/leaderboard", new LeaderboardHandler.Index(ctx.userService));
        server.createContext("/api/recommendations", new RecommendationHandler.Index(ctx.authService, ctx.recommendationService));
    }

    public void start() { server.start(); }
}