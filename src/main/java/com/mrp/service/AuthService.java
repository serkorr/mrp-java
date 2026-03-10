package com.mrp.service;

import com.mrp.dao.UserDAO;
import com.mrp.util.Passwords;
import com.sun.net.httpserver.HttpExchange;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service layer: handles user authentication and token-based authorization.
 */
public class AuthService {
    private final Map<String, String> tokens = new ConcurrentHashMap<>();

    public static class AuthFailed extends Exception { public AuthFailed(String m){super(m);} }

    public String login(String username, String password) throws Exception {
        var opt = UserDAO.findByUsername(username);
        if (opt.isEmpty()) throw new AuthFailed("invalid credentials");
        var u = opt.get();
        if (!u.password.equals(Passwords.hash(password))) throw new AuthFailed("invalid credentials");
        String token = username + "-mrpToken";
        tokens.put(token, username);
        return token;
    }

    public String requireAuthUser(HttpExchange ex) {
        try {
            var h = ex.getRequestHeaders().getFirst("Authorization");
            if (h == null || !h.startsWith("Bearer ")) {
                ex.sendResponseHeaders(401, -1);
                return null;
            }
            String token = h.substring(7).trim();
            String user = tokens.get(token);
            if (user == null) {
                ex.sendResponseHeaders(401, -1);
                return null;
            }
            return user;
        } catch (Exception e) {
            try { ex.sendResponseHeaders(401, -1); } catch (Exception ignored) {}
            return null;
        }
    }

    /** Returns username if valid Bearer token present, else null (does not send 401). */
    public String optionalAuthUser(HttpExchange ex) {
        try {
            var h = ex.getRequestHeaders().getFirst("Authorization");
            if (h == null || !h.startsWith("Bearer ")) return null;
            return tokens.get(h.substring(7).trim());
        } catch (Exception e) { return null; }
    }
}
